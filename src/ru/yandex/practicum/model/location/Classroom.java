package ru.yandex.practicum.model.location;

import ru.yandex.practicum.model.role.Roles;
import ru.yandex.practicum.model.user.UserInterface;

/**
 * Класс, представляющий учебный класс в школе.
 * Определяет политику доступа для различных ролей.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class Classroom extends AbstractLocation {
    private final int classNumber;

    /**
     * Создает учебный класс с указанным номером.
     *
     * @param classNumber номер класса
     */
    public Classroom(int classNumber) {
        super(Locations.CLASS);
        this.classNumber = classNumber;
    }

    /**
     * Возвращает номер класса.
     *
     * @return номер класса
     */
    public int getClassNumber() {
        return classNumber;
    }

    @Override
    public boolean canUserEnter(UserInterface user) {
        Roles role = user.getRole().getRole();
        return role == Roles.TEACHER || role == Roles.STUDENT ||
                role == Roles.ADMIN || role == Roles.CHIEF;
    }
}