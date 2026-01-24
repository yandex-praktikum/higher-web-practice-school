package ru.yandex.practicum.impl;

import ru.yandex.practicum.SecureDatabase;
import ru.yandex.practicum.model.condition.*;
import ru.yandex.practicum.model.journal.JournalInterface;
import ru.yandex.practicum.model.journal.SchoolJournal;
import ru.yandex.practicum.model.location.*;
import ru.yandex.practicum.model.permission.*;
import ru.yandex.practicum.model.role.*;
import ru.yandex.practicum.model.user.User;
import ru.yandex.practicum.model.user.UserInterface;
import ru.yandex.practicum.SecureState;
import ru.yandex.practicum.service.auth.AuthenticationService;
import ru.yandex.practicum.service.auth.AuthorizationService;
import ru.yandex.practicum.service.state.SchoolState;

import java.util.*;

/**
 * Основная реализация системы безопасности школы.
 * Управляет пользователями, авторизацией и состоянием системы.
 * Реализует AAA-систему (Authentication, Authorization, Accounting).
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class SecureStateImpl implements SecureState {
    private final Map<String, User> users = loadUsers();
    private final AuthenticationService authService = new AuthenticationService(users);
    private final AuthorizationService authzService = new AuthorizationService();
    private final SchoolState schoolState = new SchoolState();
    private UserInterface currentUser = null;

    private final List<String> actionHistory = new ArrayList<>();
    private final Map<String, Location> locations = initializeLocations();
    private final JournalInterface journal = initializeJournal();

    @Override
    public List<Object> getAreaList() {
        List<Object> result = new ArrayList<>();
        for (Map.Entry<String, Location> entry : locations.entrySet()) {
            String locationName = entry.getKey();
            Set<UserInterface> occupants = schoolState.getUsersInLocation(entry.getValue());
            result.add(locationName + ": " + occupants);
        }
        return result;
    }

    @Override
    public List<Object> getActionHistory() {
        return new ArrayList<>(actionHistory);
    }

    @Override
    public String doAction(String action, String... arguments) {
        return switch (action.toUpperCase()) {
            case "LOGIN" -> handleLogin(arguments);
            case "E" -> handleEnter(arguments);
            case "L" -> handleLeave();
            case "J" -> handleJournal();
            case "Q" -> handleLogout();
            case "H" -> handleHistory();
            case "X" -> handleExit();
            default -> {
                logAction("Неизвестная команда: " + action);
                yield "Ошибка";
            }
        };
    }

    private String handleLogin(String[] args) {
        if (args.length < 2) {
            logAction("Ошибка входа: не указаны учетные данные");
            return null;
        }
        String login = args[0];
        String password = args[1];

        User user = authService.authenticate(login, password);
        if (user != null) {
            currentUser = user;
            schoolState.setCurrentUser(user);
            logAction("Успешный вход: " + user.getName());
            return user.getName();
        } else {
            logAction("Ошибка входа: неверные учетные данные для " + login);
            return null;
        }
    }

    private String handleEnter(String[] args) {
        if (currentUser == null) {
            logAction("Ошибка входа: пользователь не авторизован");
            return "Ошибка";
        }
        if (args.length < 1) {
            logAction("Ошибка входа: не указана зона");
            return "Ошибка";
        }

        String areaCode = args[0];
        String subArg = args.length > 1 ? args[1] : null;

        Location location = getLocationByCode(areaCode, subArg);
        if (location == null) {
            logAction("Ошибка входа: неверный код зоны");
            return "Ошибка";
        }

        if (!location.canUserEnter(currentUser)) {
            logAction(currentUser.getName() + " отказано в доступе к " + location.getLocation());
            return "Доступ запрещен";
        }

        Permission permission = createEnterPermission(currentUser, location);

        if (authzService.authorize(currentUser, permission, location, schoolState)) {
            Location prev = currentUser.getCurrentLocation();
            if (prev != null) {
                prev.userLeaves(currentUser);
                schoolState.removeUserFromLocation(currentUser, prev);
            }
            location.userEnters(currentUser);
            schoolState.addUserToLocation(currentUser, location);
            currentUser.setCurrentLocation(location);
            schoolState.setCurrentLocation(location);
            logAction(currentUser.getName() + " вошел в " + location.getLocation());
            return "OK";
        } else {
            logAction(currentUser.getName() + " отказано в доступе к " + location.getLocation());
            return "Доступ запрещен";
        }
    }

    private String handleLeave() {
        if (currentUser == null) {
            logAction("Ошибка выхода: пользователь не авторизован");
            return "Ошибка";
        }
        Location currentLoc = currentUser.getCurrentLocation();
        if (currentLoc != null) {
            currentLoc.userLeaves(currentUser);
            schoolState.removeUserFromLocation(currentUser, currentLoc);
            logAction(currentUser.getName() + " покинул " + currentLoc.getLocation());
            currentUser.setCurrentLocation(null);
            schoolState.setCurrentLocation(null);
        }
        return "OK";
    }

    private String handleJournal() {
        if (currentUser == null) {
            logAction("Ошибка просмотра журнала: пользователь не авторизован");
            return "Ошибка";
        }
        Roles role = currentUser.getRole().getRole();

        switch (role) {
            case GUARD -> {
                logAction(currentUser.getName() + " отказано в доступе к журналу (охранник)");
                return "Доступ запрещен";
            }
            case PARENT -> {
                String childName = currentUser.getChildrenNames().isEmpty() ? null :
                        currentUser.getChildrenNames().getFirst();
                if (childName == null) {
                    logAction(currentUser.getName() + " не имеет привязанного ребенка к родительскому аккаунту");
                    return "Нет привязанного ребенка у этого родителя";
                }
                UserInterface child = users.values().stream()
                        .filter(u -> u.getName().equals(childName))
                        .findFirst()
                        .orElse(null);
                if (child == null) {
                    logAction("Ребенок не найден в базе данных: " + childName);
                    return "Ребенок не найден";
                }

                Permission p = new WatchJournal(List.of(new OwnChildOnlyCondition()));
                if (authzService.authorize(currentUser, p, child, schoolState)) {
                    logAction(currentUser.getName() + " просмотрел журнал " + child.getName());
                    return journal.getGrades(child).toString();
                }
                logAction(currentUser.getName() + " отказано в доступе к журналу ребенка");
                return "Доступ запрещен";
            }
            case STUDENT -> {
                Location loc = currentUser.getCurrentLocation();
                Permission p = new WatchJournal(List.of(new TeacherPresentCondition()));
                if (loc != null && authzService.authorize(currentUser, p, loc, schoolState)) {
                    logAction(currentUser.getName() + " просмотрел журнал (учитель присутствует)");
                    return journal.toString();
                }
                logAction(currentUser.getName() + " отказано в доступе к журналу (учитель отсутствует)");
                return "Доступ запрещен";
            }
            default -> {
                Permission p = new WatchJournal(List.of());
                if (authzService.authorize(currentUser, p, journal, schoolState)) {
                    logAction(currentUser.getName() + " просмотрел журнал");
                    return journal.toString();
                }
                logAction(currentUser.getName() + " отказано в доступе к журналу");
                return "Доступ запрещен";
            }
        }
    }

    private String handleLogout() {
        if (currentUser != null) {
            logAction("Выход: " + currentUser.getName());
            currentUser = null;
            schoolState.setCurrentUser(null);
        }
        return "OK";
    }

    private String handleHistory() {
        logAction("История запрошена " + (currentUser != null ? currentUser.getName() : "анонимом"));
        return "OK";
    }

    private String handleExit() {
        logAction("Выход из программы");
        return "OK";
    }

    private void logAction(String message) {
        actionHistory.add(message);
    }

    private Map<String, User> loadUsers() {
        Map<String, User> map = new HashMap<>();

        for (int i = 0; i < SecureDatabase.USERS.length; i++) {
            String login = SecureDatabase.USERS[i];
            String password = SecureDatabase.PASSWORDS[i];
            String name = convertLoginToName(login);
            String icon = SecureDatabase.USER_ICONS.get(login);
            String[] roleData = SecureDatabase.USER_ROLES[i];
            String roleName = roleData[0];

            ru.yandex.practicum.model.role.Role role = createRoleFromName(roleName);
            User user;

            if ("PARENT".equals(roleName) && "kanga".equals(login)) {
                user = User.createUser(login, name, icon, password, role, null,
                        java.util.List.of("Крошка Ру"));
            } else {
                user = User.createUser(login, name, icon, password, role, null);
            }

            map.put(login, user);
        }

        return map;
    }

    private String convertLoginToName(String login) {
        return switch (login) { // Enhanced switch
            case "owl" -> "Сова";
            case "piglet" -> "Пятачок";
            case "rabbit" -> "Кролик";
            case "tigger" -> "Тигра";
            case "eeyore" -> "Иа-Иа";
            case "pooh" -> "Винни Пух";
            case "robin" -> "Кристофер Робин";
            case "roo" -> "Крошка Ру";
            case "kanga" -> "Кенга";
            default -> login;
        };
    }

    private ru.yandex.practicum.model.role.Role createRoleFromName(String roleName) {
        return switch (roleName) { // Enhanced switch
            case "ADMIN" -> new Admin();
            case "CHIEF" -> new Chief();
            case "TEACHER" -> new Teacher();
            case "GUARD" -> new Guard();
            case "STUDENT" -> new Student();
            case "PARENT" -> new Parent();
            default -> throw new IllegalArgumentException("Unknown role: " + roleName);
        };
    }

    private Map<String, Location> initializeLocations() {
        Location school = new School();
        Location cabin = new DirectorCabin();
        Location room = new TeachersRoom();
        Location classA = new Classroom(1);
        Location classB = new Classroom(2);
        Location classC = new Classroom(3);
        Location classD = new Classroom(4);

        // LinkedHashMap для сохранения порядка или TreeMap для автоматической сортировки
        Map<String, Location> map = new LinkedHashMap<>();
        map.put("school", school);
        map.put("cabin", cabin);
        map.put("room", room);
        map.put("classA", classA);
        map.put("classB", classB);
        map.put("classC", classC);
        map.put("classD", classD);
        return map;
    }

    private JournalInterface initializeJournal() {
        SchoolJournal j = new SchoolJournal();
        UserInterface teacher = users.get("piglet");
        UserInterface roo = users.get("roo");
        if (teacher != null && roo != null) {
            j.addGrade(teacher, roo, 5);
            j.addGrade(teacher, roo, 4);
        }
        return j;
    }

    private Location getLocationByCode(String areaCode, String subArg) {
        switch (areaCode) {
            case "1": return locations.get("school");
            case "2": return locations.get("cabin");
            case "3": return locations.get("room");
            case "4":
                if (subArg != null) {
                    return locations.get("class" + subArg);
                }
            default:
                return null;
        }
    }

    private Permission createEnterPermission(UserInterface user, Location location) {
        return switch (location.getLocation()) { // Enhanced switch
            case SCHOOL -> new EnterSchool(List.of());
            case CABIN -> {
                if (user.getRole().getRole() == Roles.TEACHER) {
                    yield new EnterCabin(List.of(new DirectorAbsentCondition()));
                }
                yield new EnterCabin(List.of());
            }
            case ROOM -> new EnterRoom(List.of());
            case CLASS -> {
                if (user.getRole().getRole() == Roles.STUDENT) {
                    yield new EnterClass(List.of(new TeacherPresentCondition()));
                }
                yield new EnterClass(List.of());
            }
            default -> new EnterSchool(List.of());
        };
    }
}