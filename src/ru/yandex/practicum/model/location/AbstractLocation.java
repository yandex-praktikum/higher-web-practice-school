package ru.yandex.practicum.model.location;

import ru.yandex.practicum.model.role.Roles;
import ru.yandex.practicum.model.user.UserInterface;

import java.util.HashSet;
import java.util.Set;

/**
 * Абстрактный базовый класс для всех локаций.
 * Реализует общую логику отслеживания посетителей и проверки присутствия.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public abstract class AbstractLocation implements Location {
    protected final Locations location;
    protected Set<UserInterface> currentUsers;

    /**
     * Создает новую локацию указанного типа.
     *
     * @param location тип локации
     */
    public AbstractLocation(Locations location) {
        this.location = location;
        this.currentUsers = new HashSet<>();
    }

    @Override
    public Locations getLocation() {
        return location;
    }

    @Override
    public Set<UserInterface> getCurrentUsers() {
        return currentUsers;
    }

    @Override
    public boolean canUserEnter(UserInterface user) {
        return false;
    }

    @Override
    public void userEnters(UserInterface user) {
        currentUsers.add(user);
    }

    @Override
    public void userLeaves(UserInterface user) {
        currentUsers.remove(user);
    }

    @Override
    public boolean isTeacherPresent() {
        for (UserInterface user : currentUsers) {
            if (Roles.TEACHER.equals(user.getRole().getRole())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isDirectorPresent() {
        for (UserInterface user : currentUsers) {
            if (Roles.CHIEF.equals(user.getRole().getRole())) {
                return true;
            }
        }
        return false;
    }
}