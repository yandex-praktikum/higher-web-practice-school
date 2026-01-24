package ru.yandex.practicum.model.user;

import ru.yandex.practicum.model.location.Location;
import ru.yandex.practicum.model.role.Role;
import ru.yandex.practicum.model.role.Roles;

import java.util.List;
import java.util.Objects;

/**
 * Абстрактный базовый класс для всех пользователей.
 * Реализует общую логику хранения данных пользователя и валидации.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public abstract class AbstractUser implements UserInterface {
    protected final String login;
    protected final String name;
    protected final String icon;
    protected final String password;
    protected Role role;
    protected Location currentLocation;
    protected final List<String> childrenNames;

    /**
     * Создает нового пользователя.
     *
     * @param login логин пользователя
     * @param name имя пользователя
     * @param icon иконка пользователя
     * @param password пароль пользователя
     * @param role роль пользователя
     * @param currentLocation текущая локация пользователя
     * @param childrenNames список имен детей (только для родителей)
     * @throws IllegalArgumentException если параметры невалидны
     */
    protected AbstractUser(String login, String name, String icon, String password,
                           Role role, Location currentLocation, List<String> childrenNames) {

        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException("Логин не может быть пустым");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя не может быть пустым");
        }
        if (password == null) {
            throw new IllegalArgumentException("Пароль не может быть null");
        }
        if (role == null) {
            throw new IllegalArgumentException("Роль не может быть null");
        }

        List<String> safeChildren = childrenNames != null ? childrenNames : List.of();
        if (!safeChildren.isEmpty() && role.getRole() != Roles.PARENT) {
            throw new IllegalArgumentException("Только пользователи с ролью PARENT могут иметь детей");
        }

        for (String child : safeChildren) {
            if (child == null) continue;

            if (child.equalsIgnoreCase(login) || child.equalsIgnoreCase(name)) {
                throw new IllegalArgumentException("Пользователь не может быть родителем самого себя");
            }
        }

        this.login = login;
        this.name = name;
        this.icon = icon;
        this.password = password;
        this.role = role;
        this.currentLocation = currentLocation;
        this.childrenNames = safeChildren;
    }

    @Override
    public String getLogin() {
        return login;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Role getRole() {
        return role;
    }

    @Override
    public String getIcon() {
        return icon;
    }

    @Override
    public Location getCurrentLocation() {
        return currentLocation;
    }

    @Override
    public List<String> getChildrenNames() {
        return childrenNames != null ? childrenNames : List.of();
    }

    @Override
    public void setCurrentLocation(Location currentLocation) {
        this.currentLocation = currentLocation;
    }

    @Override
    public boolean checkPassword(String enteredPassword) {
        return password.equals(enteredPassword);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserInterface that)) return false;
        return Objects.equals(getLogin(), that.getLogin());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getLogin());
    }

    @Override
    public String toString() {
        return "User{" +
                "login='" + login + '\'' +
                ", name='" + name + '\'' +
                ", role=" + role.getRole() +
                '}';
    }
}