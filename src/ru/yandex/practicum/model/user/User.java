package ru.yandex.practicum.model.user;

import ru.yandex.practicum.model.location.Location;
import ru.yandex.practicum.model.role.Role;

import java.util.List;

/**
 * Конкретная реализация пользователя системы.
 * Представляет персонажей Волшебной школы.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class User extends AbstractUser {

    /**
     * Создает нового пользователя.
     */
    public User(String login, String name, String icon, String password, Role role,
                Location currentLocation, List<String> childrenNames) {
        super(login, name, icon, password, role, currentLocation, childrenNames);
    }

    /**
     * Фабричный метод для создания пользователя с детьми.
     */
    public static User createUser(String login, String name, String icon, String password, Role role,
                                  Location currentLocation, List<String> childrenNames) {
        return new User(login, name, icon, password, role, currentLocation, childrenNames);
    }

    /**
     * Фабричный метод для создания пользователя без детей.
     */
    public static User createUser(String login, String name, String icon, String password, Role role,
                                  Location currentLocation) {
        return new User(login, name, icon, password, role, currentLocation, null);
    }
}