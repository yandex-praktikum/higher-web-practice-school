package ru.yandex.practicum;

import ru.yandex.practicum.impl.SecureStateImpl;

import java.util.Scanner;

/**
 * Основной класс приложения "Волшебная школа".
 * Реализует консольный интерфейс для управления доступом в школу.
 *
 * @author YandexPracticum
 * @version 1.0.0 base version
 */
public class SecureSchool {

    private static String currentUser;
    private static final SecureState state = new SecureStateImpl();
    private static final Scanner scanner = new Scanner(System.in);

    /**
     * Точка входа в приложение.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        String command = " ";
        do {
            showState();
            if (currentUser == null) {
                showLogin();
            } else {
                command = showMenu();
                if (command != null) {
                    String[] parts = command.trim().split("\\s+");
                    String action = parts[0].toUpperCase();
                    String[] argsParts = parts.length > 1
                            ? java.util.Arrays.copyOfRange(parts, 1, parts.length)
                            : new String[0];

                    String result = state.doAction(action, argsParts);

                    if (result != null && !result.isBlank() && !"OK".equalsIgnoreCase(result)) {
                        System.out.println(result);
                    }

                    if ("H".equals(action)) {
                        showHistory();
                    }

                    if ("Q".equals(action)) {
                        currentUser = null;
                    }
                }
            }
        } while (!"X".equals(command));
        showHistory();
    }

    /**
     * Отображает меню действий для авторизованного пользователя.
     */
    private static String showMenu() {
        System.out.println("== [ Menu ] ==");
        System.out.println("E) Enter area:   \n     1) School ");
        System.out.println("     2) Owl Cabin");
        System.out.println("     3) Teachers Room");
        System.out.println("     4) Class A, B, C, or D");
        System.out.println("L) Leave area");
        System.out.println("J) Watch journal");
        System.out.println("H) Show action history");
        System.out.println("Q) Logout");
        System.out.println();
        System.out.println("X) Exit program");
        String command = scanner.nextLine();
        if (command.isBlank()) {
            command = null;
        }
        if (command != null) {
            String[] commandParts = command.toUpperCase().split(" ");
            switch (commandParts[0]) {
                case "L":
                case "J":
                case "Q":
                case "H":
                case "X":
                    if (commandParts.length > 1) {
                        System.out.println("Too many arguments");
                        command = null;
                    }
                    break;
                case "E":
                    if(commandParts.length < 2){
                        System.out.println("Too few arguments");
                        command = null;
                    } else {
                        try {
                            int area = Integer.parseInt(commandParts[1]);
                            if (area >= 1 && area <= 3) {
                                if (commandParts.length > 2) {
                                    System.out.println("Too many arguments");
                                    command = null;
                                }
                            } else if (area == 4){
                                if (commandParts.length == 3) {
                                    if(!"ABCD".contains(commandParts[2])){
                                        System.out.println("Invalid arguments");
                                        command = null;
                                    }
                                } else {
                                    System.out.println("Wrong class");
                                    command = null;
                                }
                            } else {
                                System.out.println("Wrong area");
                                command = null;
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid area number");
                            command = null;
                        }
                    }
                    break;
                default:
                    command = null;
            }
        } else {
            System.out.println("Некорректная команда, попробуйте снова...");
        }
        return command;
    }

    /**
     * Отображает форму входа в систему.
     */
    private static void showLogin() {
        System.out.println("Введите логин:");
        String login = scanner.nextLine();
        System.out.println("Введите пароль:");
        String password = scanner.nextLine();
        currentUser = state.doAction("login", login, password);
    }

    /**
     * Отображает текущее состояние школы.
     */
    private static void showState() {
        StringBuilder stateBuilder = new StringBuilder("--===[ MAGIC SCHOOL ]===--\n");
        for(Object area: state.getAreaList()){
            stateBuilder.append(area).append("\n");
        }
        System.out.println(stateBuilder);
    }

    /**
     * Отображает историю действий.
     */
    private static void showHistory() {
        System.out.println("-- [ DAILY HISTORY ] --");
        for(Object action:  state.getActionHistory()){
            System.out.println(action);
        }
    }
}