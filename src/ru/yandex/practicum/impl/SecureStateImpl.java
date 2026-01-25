package ru.yandex.practicum.impl;

import ru.yandex.practicum.SecureDatabase;
import ru.yandex.practicum.SecureState;
import ru.yandex.practicum.model.ActionRecord;
import ru.yandex.practicum.model.Area;
import ru.yandex.practicum.model.Role;
import ru.yandex.practicum.model.User;
import ru.yandex.practicum.security.AccessPolicy;
import ru.yandex.practicum.security.Permission;
import ru.yandex.practicum.security.PermissionParser;
import ru.yandex.practicum.security.PermissionSet;

import java.util.*;

/**
 * Minimal (but functional) implementation for the SecureSchool project.
 *
 * Design goals:
 * - Keep it simple and deterministic
 * - Use SecureDatabase as a single data source
 * - Enforce permissions from ROLE_ACTIONS including conditional ("?")
 * permissions
 * - Maintain user session, locations, and action history
 */
public class SecureStateImpl implements SecureState {

    private final Map<String, String> passwordByLogin = new HashMap<>();
    private final Map<String, User> userByLogin = new HashMap<>();
    private final Map<Role, PermissionSet> permissionsByRole = new EnumMap<>(Role.class);

    private final AccessPolicy accessPolicy = new AccessPolicy();
    private final Map<String, Area> locationByUser = new HashMap<>();
    private final Map<String, String> childOfParent = new HashMap<>();
    private final Map<String, Area> classOfStudent = new HashMap<>();

    private final List<ActionRecord> history = new ArrayList<>();

    private User currentUser;

    public SecureStateImpl() {
        loadUsers();
        loadPermissions();
        wireConditionalPolicies();
        initWorldState();
    }

    // ------------------------------------------------------------
    // SecureState API
    // ------------------------------------------------------------

    @Override
    public List<Object> getAreaList() {
        // Group users by area
        Map<Area, List<User>> grouped = new EnumMap<>(Area.class);
        for (Area a : Area.values()) {
            grouped.put(a, new ArrayList<>());
        }

        for (User u : userByLogin.values()) {
            Area area = locationByUser.getOrDefault(u.getLogin(), Area.OUTSIDE);
            grouped.get(area).add(u);
        }

        for (List<User> users : grouped.values()) {
            users.sort(Comparator.comparing(User::getLogin));
        }

        List<Object> lines = new ArrayList<>();
        lines.add(formatAreaLine("OUTSIDE", grouped.get(Area.OUTSIDE)));
        lines.add(formatAreaLine("SCHOOL", grouped.get(Area.SCHOOL)));
        lines.add(formatAreaLine("OWL CABIN", grouped.get(Area.OWL_CABIN)));
        lines.add(formatAreaLine("TEACHERS ROOM", grouped.get(Area.TEACHERS_ROOM)));
        lines.add(formatAreaLine("CLASS A", grouped.get(Area.CLASS_A)));
        lines.add(formatAreaLine("CLASS B", grouped.get(Area.CLASS_B)));
        lines.add(formatAreaLine("CLASS C", grouped.get(Area.CLASS_C)));
        lines.add(formatAreaLine("CLASS D", grouped.get(Area.CLASS_D)));

        return lines;
    }

    @Override
    public List<Object> getActionHistory() {
        return new ArrayList<>(history);
    }

    @Override
    public String doAction(String action, String... arguments) {
        String a = normalize(action);

        try {
            switch (a) {
                case "login":
                    return handleLogin(arguments);
                case "logout":
                    return handleLogout();
                case "enter":
                    return handleEnter(arguments);
                case "leave":
                    return handleLeave(arguments);
                case "watch":
                    return handleWatch(arguments);
                case "edit":
                    return handleEdit(arguments);
                case "admin":
                    return handleAdmin(arguments);
                default:
                    return "ERR: Unknown action: " + action;
            }
        } catch (Exception ex) {
            record(false, "error", new String[] { a }, ex.getMessage());
            return "ERR: " + ex.getMessage();
        }
    }

    // ------------------------------------------------------------
    // Actions
    // ------------------------------------------------------------

    private String handleLogin(String[] args) {
        if (args == null || args.length < 2) {
            record(false, "login", args, "Too few arguments");
            return null;
        }
        String login = normalize(args[0]);
        String password = args[1] == null ? "" : args[1];

        String expected = passwordByLogin.get(login);
        if (expected == null || !expected.equals(password)) {
            record(false, "login", new String[] { login }, "Invalid credentials");
            return null;
        }

        currentUser = userByLogin.get(login);
        record(true, "login", new String[] { login }, "OK");
        return currentUser.getLogin();
    }

    private String handleLogout() {
        if (currentUser == null) {
            record(false, "logout", new String[0], "Not logged in");
            return "ERR: You are not logged in.";
        }
        String who = currentUser.getLogin();
        currentUser = null;
        record(true, "logout", new String[] { who }, "OK");
        return "OK: You have logged out.";
    }

    private String handleEnter(String[] args) {
        requireLoggedIn();

        if (args == null || args.length < 1) {
            record(false, "enter", args, "Too few arguments");
            return "ERR: Too few arguments";
        }

        String resource = normalize(args[0]);
        Area target = parseEnterTarget(resource, args);

        // Permissions check uses resource tag from Area (school/room/cabin/class)
        String permissionResource = target.getPermissionResource();

        boolean allowed = checkAccess("enter", permissionResource, args, buildAttributesForEnter(target));
        if (!allowed) {
            record(false, "enter", args, "Access denied");
            return "DENY: Access denied.";
        }

        locationByUser.put(currentUser.getLogin(), target);
        record(true, "enter", args, "Entered " + target);
        return "OK: You entered: " + prettyArea(target);
    }

    private String handleLeave(String[] args) {
        requireLoggedIn();

        // Interpret "leave" as: leave current area.
        // - from CLASS/ROOM/CABIN -> go back to SCHOOL
        // - from SCHOOL -> go OUTSIDE
        // - from OUTSIDE -> no-op
        Area from = locationByUser.getOrDefault(currentUser.getLogin(), Area.OUTSIDE);

        if (from == Area.OUTSIDE) {
            record(true, "leave", new String[0], "Already outside");
            return "OK: You are already outside.";
        }

        Area to = (from == Area.SCHOOL) ? Area.OUTSIDE : Area.SCHOOL;

        // Permission resource for "leave" is current area resource tag
        String resource = from.getPermissionResource();

        boolean allowed = checkAccess("leave", resource, new String[] { "leave", resource }, buildAttributesBasic());
        if (!allowed) {
            record(false, "leave", new String[] { resource }, "Access denied");
            return "DENY: Access denied.";
        }

        locationByUser.put(currentUser.getLogin(), to);
        record(true, "leave", new String[] { resource }, "Left " + from + " -> " + to);

        if (to == Area.SCHOOL) {
            return "OK: You left: " + prettyArea(from) + " and returned to: " + prettyArea(to);
        }

        return "OK: You left: " + prettyArea(from);
    }

    private String handleWatch(String[] args) {
        requireLoggedIn();

        if (args == null || args.length < 1) {
            record(false, "watch", args, "Too few arguments");
            return "ERR: Too few arguments";
        }

        String resource = normalize(args[0]);
        if (!"journal".equals(resource)) {
            record(false, "watch", args, "Unknown resource");
            return "ERR: Unknown resource to watch: " + resource;
        }

        boolean allowed = checkAccess("watch", "journal", args, buildAttributesForWatchJournal());
        if (!allowed) {
            record(false, "watch", args, "Access denied");
            return "DENY: Access denied.";
        }

        return buildJournalView();
    }

    private String handleEdit(String[] args) {
        requireLoggedIn();

        if (args == null || args.length < 1) {
            record(false, "edit", args, "Too few arguments");
            return "ERR: Too few arguments";
        }

        String resource = normalize(args[0]);
        boolean allowed = checkAccess("edit", resource, args, buildAttributesBasic());
        if (!allowed) {
            record(false, "edit", args, "Access denied");
            return "DENY: Access denied.";
        }

        record(true, "edit", args, "OK");
        return "OK: Editing is allowed (this prototype does not implement the action itself).";
    }

    /**
     * Hidden maintenance interface ("admin menu" from the project recommendations).
     *
     * IMPORTANT:
     * - must not require login (it's assumed to be unavailable to normal users)
     * - must not affect existing user actions/tests
     *
     * Supported commands:
     * - admin help
     * - admin users
     * - admin move <login> <outside|school|cabin|room|A|B|C|D>
     * - admin rel <parentLogin> <childLogin>
     * - admin class <studentLogin> <A|B|C|D>
     * - admin reset
     */
    private String handleAdmin(String[] args) {
        String[] a = (args == null) ? new String[0] : args;

        if (a.length == 0) {
            return adminHelp();
        }

        String cmd = normalize(a[0]);
        switch (cmd) {
            case "help":
                return adminHelp();
            case "users":
                return adminUsers();
            case "move":
                if (a.length < 3) {
                    return "ERR: Usage: admin move <login> <outside|school|cabin|room|A|B|C|D>";
                }
                return adminMove(a[1], a[2]);
            case "rel":
                if (a.length < 3) {
                    return "ERR: Usage: admin rel <parentLogin> <childLogin>";
                }
                return adminRel(a[1], a[2]);
            case "class":
                if (a.length < 3) {
                    return "ERR: Usage: admin class <studentLogin> <A|B|C|D>";
                }
                return adminClass(a[1], a[2]);
            case "reset":
                return adminReset();
            default:
                return "ERR: Unknown admin command: " + a[0] + " (try: admin help)";
        }
    }

    private String adminHelp() {
        return "OK: ADMIN\n"
                + "  admin help\n"
                + "  admin users\n"
                + "  admin move <login> <outside|school|cabin|room|A|B|C|D>\n"
                + "  admin rel <parentLogin> <childLogin>\n"
                + "  admin class <studentLogin> <A|B|C|D>\n"
                + "  admin reset\n";
    }

    private String adminUsers() {
        List<User> users = new ArrayList<>(userByLogin.values());
        users.sort(Comparator.comparing(User::getLogin));
        StringBuilder sb = new StringBuilder();
        sb.append("OK: USERS\n");
        for (User u : users) {
            Area loc = locationByUser.getOrDefault(u.getLogin(), Area.OUTSIDE);
            sb.append(u.getLogin())
                    .append(" ")
                    .append(u.getRoles())
                    .append(" @ ")
                    .append(loc.name())
                    .append("\n");
        }
        return sb.toString();
    }

    private String adminMove(String loginRaw, String targetRaw) {
        String login = normalize(loginRaw);
        User u = userByLogin.get(login);
        if (u == null) {
            return "ERR: Unknown user: " + loginRaw;
        }

        Area target;
        String t = normalize(targetRaw);
        if ("outside".equals(t))
            target = Area.OUTSIDE;
        else if ("school".equals(t))
            target = Area.SCHOOL;
        else if ("cabin".equals(t))
            target = Area.OWL_CABIN;
        else if ("room".equals(t))
            target = Area.TEACHERS_ROOM;
        else if (t.length() == 1) {
            char c = Character.toUpperCase(t.charAt(0));
            if (c == 'A' || c == 'B' || c == 'C' || c == 'D') {
                target = Area.classroom(c);
            } else {
                return "ERR: Unknown area: " + targetRaw;
            }
        } else {
            return "ERR: Unknown area: " + targetRaw;
        }

        locationByUser.put(login, target);
        history.add(ActionRecord.now("-", "admin:move", new String[] { login, target.name() }, true, "OK"));
        return "OK: moved " + login + " -> " + target.name();
    }

    private String adminRel(String parentRaw, String childRaw) {
        String parent = normalize(parentRaw);
        String child = normalize(childRaw);
        if (!userByLogin.containsKey(parent)) {
            return "ERR: Unknown parent user: " + parentRaw;
        }
        if (!userByLogin.containsKey(child)) {
            return "ERR: Unknown child user: " + childRaw;
        }
        childOfParent.put(parent, child);
        history.add(ActionRecord.now("-", "admin:rel", new String[] { parent, child }, true, "OK"));
        return "OK: parent " + parent + " -> child " + child;
    }

    private String adminClass(String studentRaw, String letterRaw) {
        String student = normalize(studentRaw);
        if (!userByLogin.containsKey(student)) {
            return "ERR: Unknown student: " + studentRaw;
        }
        if (letterRaw == null || letterRaw.isBlank()) {
            return "ERR: Class letter required";
        }
        String l = letterRaw.trim().toUpperCase(Locale.ROOT);
        if (l.length() != 1) {
            return "ERR: Wrong class: " + letterRaw;
        }
        char c = l.charAt(0);
        if (c != 'A' && c != 'B' && c != 'C' && c != 'D') {
            return "ERR: Wrong class: " + letterRaw;
        }
        Area area = Area.classroom(c);
        classOfStudent.put(student, area);
        history.add(ActionRecord.now("-", "admin:class", new String[] { student, area.name() }, true, "OK"));
        return "OK: student " + student + " assigned to " + area.name();
    }

    private String adminReset() {
        initWorldState();
        history.add(ActionRecord.now("-", "admin:reset", new String[0], true, "OK"));
        return "OK: world state reset";
    }

    // ------------------------------------------------------------
    // Authorization
    // ------------------------------------------------------------

    private boolean checkAccess(String action, String resource, String[] args, Map<String, Object> attributes) {
        Role role = currentUser.getPrimaryRole();
        PermissionSet set = permissionsByRole.get(role);
        if (set == null) {
            return false;
        }

        // Unconditional
        if (set.hasUnconditional(action, resource)) {
            return true;
        }

        // Conditional
        Optional<Permission> pOpt = set.findConditional(action, resource);
        if (pOpt.isPresent()) {
            Permission p = pOpt.get();
            return accessPolicy.isAllowed(
                    currentUser.getLogin(),
                    role.name(),
                    p,
                    args,
                    attributes);
        }

        return false;
    }

    private void requireLoggedIn() {
        if (currentUser == null) {
            throw new IllegalStateException("Not logged in");
        }
    }

    // ------------------------------------------------------------
    // Policies / Context builders
    // ------------------------------------------------------------

    private Map<String, Object> buildAttributesBasic() {
        Map<String, Object> attrs = new HashMap<>();
        attrs.put("childOfParent", new HashMap<>(childOfParent));
        attrs.put("teacherPresent", isAnyTeacherPresentInSchool());
        attrs.put("chiefPresentInCabin", isChiefInCabin());
        return attrs;
    }

    private Map<String, Object> buildAttributesForEnter(Area target) {
        Map<String, Object> attrs = buildAttributesBasic();
        attrs.put("targetArea", target.name());
        // For student class restriction
        attrs.put("classOfStudent", new HashMap<>(classOfStudent));
        return attrs;
    }

    private Map<String, Object> buildAttributesForWatchJournal() {
        Map<String, Object> attrs = buildAttributesBasic();

        Role role = currentUser.getPrimaryRole();
        String requestedStudent;
        if (role == Role.PARENT) {
            requestedStudent = childOfParent.get(currentUser.getLogin());
        } else if (role == Role.STUDENT) {
            requestedStudent = currentUser.getLogin();
        } else {
            // teacher/admin/chief can see all (unconditional anyway)
            requestedStudent = null;
        }

        if (requestedStudent != null) {
            attrs.put("requestedStudent", requestedStudent);
        }
        return attrs;
    }

    private boolean isAnyTeacherPresentInSchool() {
        for (User u : userByLogin.values()) {
            if (u.hasRole(Role.TEACHER)) {
                Area area = locationByUser.getOrDefault(u.getLogin(), Area.OUTSIDE);
                if (area != Area.OUTSIDE) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isChiefInCabin() {
        for (User u : userByLogin.values()) {
            if (u.hasRole(Role.CHIEF)) {
                Area area = locationByUser.getOrDefault(u.getLogin(), Area.OUTSIDE);
                if (area == Area.OWL_CABIN) {
                    return true;
                }
            }
        }
        return false;
    }

    // ------------------------------------------------------------
    // Domain helpers
    // ------------------------------------------------------------

    private Area parseEnterTarget(String resource, String[] args) {
        if ("school".equals(resource))
            return Area.SCHOOL;
        if ("cabin".equals(resource))
            return Area.OWL_CABIN;
        if ("room".equals(resource))
            return Area.TEACHERS_ROOM;
        if ("class".equals(resource)) {
            if (args.length < 2) {
                throw new IllegalArgumentException("Class letter required (A/B/C/D)");
            }
            String letter = args[1].trim();
            if (letter.length() != 1)
                throw new IllegalArgumentException("Wrong class: " + letter);
            return Area.classroom(letter.charAt(0));
        }
        throw new IllegalArgumentException("Unknown enter target: " + resource);
    }

    private String buildJournalView() {
        Role role = currentUser.getPrimaryRole();
        StringBuilder sb = new StringBuilder();
        sb.append("OK: -- [ JOURNAL ] -- ");

        // Minimal hardcoded marks for demo.
        Map<String, String> marks = Map.of(
                "roo", "Math: 5, Magic: 4",
                "piglet", "Math: 4, Magic: 5",
                "robin", "Math: 5, Magic: 5");

        if (role == Role.ADMIN || role == Role.CHIEF || role == Role.TEACHER) {
            for (String student : marks.keySet().stream().sorted().toList()) {
                sb.append(student).append(" -> ").append(marks.get(student)).append("\n");
            }
            record(true, "watch", new String[] { "journal" }, "Viewed full journal");
            return sb.toString();
        }

        if (role == Role.STUDENT) {
            String me = currentUser.getLogin();
            sb.append(me).append(" -> ").append(marks.getOrDefault(me, "No data")).append("\n");
            record(true, "watch", new String[] { "journal" }, "Viewed own journal");
            return sb.toString();
        }

        if (role == Role.PARENT) {
            String child = childOfParent.get(currentUser.getLogin());
            sb.append(child).append(" -> ").append(marks.getOrDefault(child, "No data")).append("\n");
            record(true, "watch", new String[] { "journal" }, "Viewed child journal");
            return sb.toString();
        }

        record(false, "watch", new String[] { "journal" }, "Unexpected role");
        return "DENY: Access denied.";
    }

    private String prettyArea(Area a) {
        return switch (a) {
            case OUTSIDE -> "Outside";
            case SCHOOL -> "School";
            case OWL_CABIN -> "Owl Cabin";
            case TEACHERS_ROOM -> "Teachers Room";
            case CLASS_A -> "Class A";
            case CLASS_B -> "Class B";
            case CLASS_C -> "Class C";
            case CLASS_D -> "Class D";
        };
    }

    private String formatAreaLine(String title, List<User> users) {
        if (users == null || users.isEmpty()) {
            return String.format("%-14s : -", title);
        }
        String joined = users.stream()
                .map(u -> {
                    String icon = u.getIcon();
                    return (icon == null || icon.isBlank()) ? u.getLogin() : (icon + u.getLogin());
                })
                .reduce((a, b) -> a + ", " + b)
                .orElse("-");
        return String.format("%-14s : %s", title, joined);
    }

    // ------------------------------------------------------------
    // Initialization
    // ------------------------------------------------------------

    private void loadUsers() {
        // passwordByLogin
        for (int i = 0; i < SecureDatabase.USERS.length; i++) {
            passwordByLogin.put(SecureDatabase.USERS[i].toLowerCase(Locale.ROOT), SecureDatabase.PASSWORDS[i]);
        }

        // userByLogin
        for (int i = 0; i < SecureDatabase.USERS.length; i++) {
            String login = SecureDatabase.USERS[i].toLowerCase(Locale.ROOT);
            String icon = SecureDatabase.USER_ICONS.get(login);

            Set<Role> roles = new LinkedHashSet<>();
            for (String r : SecureDatabase.USER_ROLES[i]) {
                roles.add(Role.fromString(r));
            }

            userByLogin.put(login, new User(login, icon, roles));
        }
    }

    private void loadPermissions() {
        PermissionParser parser = new PermissionParser();

        for (String[] roleRow : SecureDatabase.ROLE_ACTIONS) {
            if (roleRow.length < 2)
                continue;
            String roleName = roleRow[0];
            Role role = Role.fromString(roleName);
            if (role == null)
                continue;

            PermissionSet set = new PermissionSet(roleName);

            for (int i = 1; i < roleRow.length; i++) {
                Permission p = parser.parse(roleRow[i]);
                set.add(p);
            }
            permissionsByRole.put(role, set);
        }
    }

    private void wireConditionalPolicies() {
        AccessPolicy.Condition chiefInCabin = ctx -> ctx.getBooleanAttr("chiefPresentInCabin");
        AccessPolicy.Condition onlyOwnClass = ctx -> {
            Object mapObj = ctx.getAttributes().get("classOfStudent");
            if (!(mapObj instanceof Map))
                return false;
            @SuppressWarnings("unchecked")
            Map<String, Area> map = (Map<String, Area>) mapObj;

            Object targetObj = ctx.getAttributes().get("targetArea");
            if (targetObj == null)
                return false;

            String student = ctx.getUser();
            Area expected = map.get(student);
            if (expected == null)
                return false;

            return expected.name().equalsIgnoreCase(String.valueOf(targetObj));
        };

        AccessPolicy.Condition onlyOwnJournal = ctx -> {
            String requested = ctx.getStringAttr("requestedStudent");
            return requested != null && requested.equalsIgnoreCase(ctx.getUser());
        };

        registerRule(Role.TEACHER, "enter", "cabin", chiefInCabin);
        registerRule(Role.PARENT, "enter", "cabin", chiefInCabin);
        registerRule(Role.STUDENT, "enter", "class", onlyOwnClass);
        registerRule(Role.STUDENT, "watch", "journal", onlyOwnJournal);
        registerRule(Role.PARENT, "watch", "journal", AccessPolicy.teacherPresent());
        registerRule(Role.PARENT, "watch", "journal", AccessPolicy.onlyOwnChild());
    }

    private void registerRule(Role role, String action, String resource, AccessPolicy.Condition condition) {
        Permission p = new Permission(action, resource, true);
        accessPolicy.register(role.name(), p, condition);
    }

    private void initWorldState() {
        locationByUser.clear();
        childOfParent.clear();
        classOfStudent.clear();

        for (String login : userByLogin.keySet()) {
            locationByUser.put(login, Area.OUTSIDE);
        }

        childOfParent.put("kanga", "roo");
        classOfStudent.put("roo", Area.CLASS_A);
    }

    // ------------------------------------------------------------
    // History
    // ------------------------------------------------------------

    private void record(boolean allowed, String action, String[] args, String message) {
        String user = (currentUser == null) ? "-" : currentUser.getLogin();
        history.add(ActionRecord.now(user, action, args, allowed, message));
    }

    private static String normalize(String s) {
        return s == null ? "" : s.trim().toLowerCase(Locale.ROOT);
    }
}
