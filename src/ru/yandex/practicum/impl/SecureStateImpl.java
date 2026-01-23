package ru.yandex.practicum.impl;
import ru.yandex.practicum.*;
import java.util.ArrayList;
import java.util.List;

public class SecureStateImpl implements SecureState {
    public User currentUser;
    String actionString;
    private final List<Object> actionHistory = new ArrayList<>();


    @Override
    public List<Object> getAreaList() {
        return List.of();
    }

    @Override
    public List<Object> getActionHistory() {
        return actionHistory;
    }

    @Override
    public String doAction(String action, String... arguments ) {

        if (action.equals("login")) {
            if (arguments.length != 2) {
                return null;
            } else {
                String login = arguments[0];
                String password = arguments[1];
                for (int i = 0; i < SecureDatabase.USERS.length; i++) {
                    if (SecureDatabase.USERS[i].equals(login)) {
                        if (SecureDatabase.PASSWORDS[i].equals(password)) {
                           Role role = new SchoolRoleImpl(Roles.valueOf(SecureDatabase.USER_ROLES[i][0]));
                            currentUser = new User(login, password, role);
                            actionHistory.add(login);
                            return login;
                        } else {
                            System.out.println("Неверный пароль");
                        }
                    }
                }
                System.out.println("Такого пользователя не существует");
            }
        }
        if(!action.equals("login") && currentUser == null){
            return "Сначала выполните вход";
        }

        switch (action.toUpperCase()) {
            case "E":
                if (arguments.length < 1) {
                    System.out.println("error");
                    break;
                }

                String command = arguments[0];
                switch (command) {
                    case "1":
                        actionString = "enter:school";
                        break;

                    case "2":
                        actionString = "enter:cabin?";
                        break;

                    case "3":
                        actionString = "enter:room";
                        break;

                    case "4":
                        actionString = "enter:class";
                        break;

                    default:
                        System.out.println("Неправильное место");
                        return null;
                }

                if (!currentUser.getRole().isAllowed(actionString)) {
                    System.out.println("Вам запрещено войти в " + actionString);
                    actionHistory.add(currentUser.getLogin() + " Вам запрещено войти " + actionString);
                } else if (extraConditions(actionString, currentUser.getRole())){
                    System.out.println("Вход возможен при дополнительных условиях " + actionString);
                    actionHistory.add(currentUser.getLogin() + " Вход возможен при дополнительных условиях " + actionString);
                } else {
                    actionHistory.add(currentUser.getLogin() + " Вам разрешено войти " + actionString);
                    System.out.println("Вам разрешено войти в " + actionString);
                }
                break;

            case "L":
                    if (currentUser.getRole().getName().equals("GUARD")){
                        actionString = "leave:school";
                    } else {
                        actionString = "leave";
                    }
                    if (currentUser.getRole().isAllowed(actionString)){
                        System.out.println("Вам разрешено выйти из этого места " + actionString);
                        actionHistory.add(currentUser.getLogin() + " Вам разрешено выйти из этого места " + actionString);
                    } else {
                        System.out.println("Вам запрещено выходить из этого места " + actionString);
                        actionHistory.add(currentUser.getLogin() + " Вам запрещено выходить из этого места " + actionString);
                    }
                    break;

            case "J":
                String watch = "watch:journal";
                String watchCond = "watch:journal?";
                String watchAdmin = "watch";

                if (currentUser.getRole().isAllowed(watch) || currentUser.getRole().isAllowed(watchAdmin)) {
                    System.out.println("Просмотр журнала разрешён");
                    actionHistory.add(currentUser.getLogin() + " Просмотр журнала разрешён");
                } else if (currentUser.getRole().isAllowed(watchCond)) {
                    System.out.println("Просмотр журнала возможен только при учителе");
                    actionHistory.add(currentUser.getLogin() + " Просмотр журнала при учителе");
                } else {
                    System.out.println("Просмотр журнала запрещён");
                    actionHistory.add(currentUser.getLogin() + " Просмотр журнала запрещён");
                }
                break;

            case "C" :
                String edit = "edit:journal";
                if (currentUser.getRole().isAllowed(edit)) {
                    System.out.println("Редактирование журнала разрешено");
                    actionHistory.add(currentUser.getLogin() + " Редактирование журнала разрешено");
                } else {
                    System.out.println("Редактирование журнала запрещено");
                    actionHistory.add(currentUser.getLogin() + " Редактирование журнала запрещено");
                }
                break;

            case "H":
                for (Object story : actionHistory){
                    System.out.println(story);
                }
                break;
            case "Q":
                currentUser = null;
                break;
        }
        return null;
    }

    private boolean extraConditions (String action, Role role) {
        if (!action.endsWith("?")) {
            return false;
        }
        return !role.getName().equals("CHIEF") && !role.getName().equals("ADMIN");
    }

}
