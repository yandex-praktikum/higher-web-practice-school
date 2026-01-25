package ru.yandex.practicum;

import ru.yandex.practicum.impl.SecureStateImpl;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Objects;
import java.util.Scanner;

/**
 * Console UI.
 *
 * Important for tests:
 * - dependencies are injectable (SecureState, Scanner, PrintStream)
 * - gracefully handles EOF (no next line) without throwing
 * NoSuchElementException
 */
public class SecureSchool {

    private final SecureState state;
    private final Scanner scanner;
    private final PrintStream out;

    private String currentUser;

    public SecureSchool(SecureState state, Scanner scanner, PrintStream out) {
        this.state = Objects.requireNonNull(state, "state");
        this.scanner = Objects.requireNonNull(scanner, "scanner");
        this.out = Objects.requireNonNull(out, "out");
    }

    public static void main(String[] args) {
        SecureState state = new SecureStateImpl();
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        PrintStream out = System.out;
        new SecureSchool(state, scanner, out).run();
    }

    public void run() {
        while (true) {
            showState();

            if (currentUser == null) {
                if (!showLogin()) {
                    // EOF -> exit gracefully
                    return;
                }
                continue;
            }

            String command = showMenu();
            if (command == null) {
                // invalid input -> try again
                continue;
            }
            if ("X".equals(command)) {
                showHistory();
                return;
            }

            dispatch(command);
        }
    }

    private void dispatch(String command) {
        String[] parts = command.trim().toUpperCase(Locale.ROOT).split("\s+");
        String res;
        switch (parts[0]) {
            case "!":
            case "ADMIN":
                handleAdminCommand(parts);
                return;
            case "H":
                showHistory();
                return;
            case "Q":
                res = state.doAction("logout");
                if (res != null && !res.isBlank())
                    out.println(res);
                currentUser = null;
                return;
            case "L":
                res = state.doAction("leave");
                if (res != null && !res.isBlank())
                    out.println(res);
                return;
            case "J":
                res = state.doAction("watch", "journal");
                if (res != null && !res.isBlank())
                    out.println(res);
                return;
            case "E":
                handleEnter(parts);
                return;
            default:
                out.println("Invalid command, please try again...");
        }
    }

    /**
     * Hidden "management" commands for manual testing.
     *
     * Supported formats (not shown in menu):
     * - ! help
     * - ! users
     * - ! move <login> <outside|school|cabin|room|A|B|C|D>
     * - ! rel <parentLogin> <childLogin>
     * - ! class <studentLogin> <A|B|C|D>
     * - ! reset
     *
     * Same, but with prefix ADMIN instead of '!'.
     */
    private void handleAdminCommand(String[] partsUpper) {

        if (partsUpper.length == 1) {
            String res = state.doAction("admin", "help");
            if (res != null && !res.isBlank())
                out.println(res);
            showState();
            return;
        }

        String[] args = new String[partsUpper.length - 1];
        System.arraycopy(partsUpper, 1, args, 0, args.length);
        String res = state.doAction("admin", args);
        if (res != null && !res.isBlank())
            out.println(res);
        showState();
    }

    private void handleEnter(String[] parts) {
        if (parts.length < 2) {
            out.println("Too few arguments");
            return;
        }
        String n = parts[1];
        String res;
        switch (n) {
            case "1":
                res = state.doAction("enter", "school");
                if (res != null && !res.isBlank())
                    out.println(res);
                break;
            case "2":
                res = state.doAction("enter", "cabin");
                if (res != null && !res.isBlank())
                    out.println(res);
                break;
            case "3":
                res = state.doAction("enter", "room");
                if (res != null && !res.isBlank())
                    out.println(res);
                break;
            case "4":
                if (parts.length != 3) {
                    out.println("Wrong class");
                    return;
                }
                String cls = parts[2];
                if (!"A".equals(cls) && !"B".equals(cls) && !"C".equals(cls) && !"D".equals(cls)) {
                    out.println("Invalid arguments");
                    return;
                }
                res = state.doAction("enter", "class", cls);
                if (res != null && !res.isBlank())
                    out.println(res);
                break;
            default:
                out.println("Wrong area");
        }
    }

    /**
     * @return menu command ("E 1", "E 4 A", "L", "J", "H", "Q", "X") or null when
     *         invalid.
     *         If EOF, returns "X" to exit gracefully.
     */
    private String showMenu() {
        out.println("== [ Menu ] ==");
        out.println("E) Enter area:   ");
        out.println("      1) School ");
        out.println("      2) Owl Cabin");
        out.println("      3) Teachers Room");
        out.println("      4) Class A, B, C, or D");
        out.println("L) Leave area");
        out.println("J) Watch journal");
        out.println("H) Show action history");
        out.println("Q) Logout");
        out.println();
        out.println("X) Exit program");

        if (!scanner.hasNextLine()) {
            return "X";
        }

        String command = scanner.nextLine();
        if (command == null || command.isBlank()) {
            out.println("Invalid command, please try again...");
            return null;
        }

        // Hidden management commands (not shown in the menu):
        // - "! <subcmd> ..." (e.g. "! users", "! move owl school")
        // - "ADMIN <subcmd> ..."
        String trimmed = command.trim();
        String upper = trimmed.toUpperCase(Locale.ROOT);
        if (upper.startsWith("!") || upper.startsWith("ADMIN")) {
            return trimmed;
        }

        String[] commandParts = command.toUpperCase(Locale.ROOT).trim().split("\s+");
        switch (commandParts[0]) {
            case "L":
            case "J":
            case "Q":
            case "H":
            case "X":
                if (commandParts.length > 1) {
                    out.println("Too many arguments");
                    return null;
                }
                return commandParts[0];
            case "E":
                if (commandParts.length < 2) {
                    out.println("Too few arguments");
                    return null;
                }
                try {
                    int area = Integer.parseInt(commandParts[1]);
                    if (area >= 1 && area <= 3) {
                        if (commandParts.length > 2) {
                            out.println("Too many arguments");
                            return null;
                        }
                        return "E " + area;
                    }
                    if (area == 4) {
                        if (commandParts.length != 3) {
                            out.println("Wrong class");
                            return null;
                        }
                        if (!"A".equals(commandParts[2]) && !"B".equals(commandParts[2])
                                && !"C".equals(commandParts[2]) && !"D".equals(commandParts[2])) {
                            out.println("Invalid arguments");
                            return null;
                        }
                        return "E 4 " + commandParts[2];
                    }
                    out.println("Wrong area");
                    return null;
                } catch (NumberFormatException e) {
                    out.println("Invalid area number");
                    return null;
                }
            default:
                out.println("Invalid command, please try again...");
                return null;

        }
    }

    /**
     * @return true if login prompt was completed (even if login failed), false if
     *         EOF.
     */
    private boolean showLogin() {
        out.println("Enter login:");
        if (!scanner.hasNextLine()) {
            return false;
        }
        String login = scanner.nextLine();

        // Hidden maintenance commands available even before login.
        // Example: "! users" or "ADMIN reset".
        if (login != null) {
            String t = login.trim();
            if (t.startsWith("!") || t.toUpperCase(Locale.ROOT).startsWith("ADMIN")) {
                String[] p = t.trim().split("\s+");
                if (p.length == 1 && t.startsWith("!")) {
                    String afterBang = t.substring(1).trim();
                    if (afterBang.isEmpty()) {
                        String res = state.doAction("admin", "help");
                        if (res != null && !res.isBlank())
                            out.println(res);
                    } else {
                        String[] aa = afterBang.split("\s+");
                        String res = state.doAction("admin", aa);
                        if (res != null && !res.isBlank())
                            out.println(res);
                    }
                } else {
                    int start = (p[0].startsWith("!")) ? 1 : 1;
                    if (p[0].startsWith("!") && p[0].length() > 1) {
                        String afterBang = p[0].substring(1);
                        String[] aa = new String[Math.max(1, p.length)];
                        aa[0] = afterBang;
                        if (p.length > 1) {
                            System.arraycopy(p, 1, aa, 1, p.length - 1);
                        }
                        String res = state.doAction("admin", aa);
                        if (res != null && !res.isBlank())
                            out.println(res);
                    } else {
                        if (p.length == start) {
                            String res = state.doAction("admin", "help");
                            if (res != null && !res.isBlank())
                                out.println(res);
                        } else {
                            String[] aa = new String[p.length - start];
                            System.arraycopy(p, start, aa, 0, aa.length);
                            String res = state.doAction("admin", aa);
                            if (res != null && !res.isBlank())
                                out.println(res);
                        }
                    }
                }
                showState();
                return true;
            }
        }

        out.println("Enter password:");
        if (!scanner.hasNextLine()) {
            return false;
        }
        String password = scanner.nextLine();

        currentUser = state.doAction("login", login, password);
        if (currentUser == null) {
            out.println("Invalid login or password.");
        }
        return true;
    }

    private void showState() {
        StringBuilder sb = new StringBuilder("--===[ MAGIC SCHOOL ]===--\n");
        for (Object area : state.getAreaList()) {
            sb.append(area).append("\n");
        }
        out.println(sb);
    }

    private void showHistory() {
        out.println("-- [ DAILY HISTORY ] --");
        for (Object action : state.getActionHistory()) {
            out.println(action);
        }
    }
}