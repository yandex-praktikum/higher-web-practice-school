package ru.yandex.practicum.model.location;

import ru.yandex.practicum.model.role.Roles;
import ru.yandex.practicum.model.user.UserInterface;

/**
 * Класс, представляющий учительскую.
 * Доступ имеют только учителя, директор и администратор.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class TeachersRoom extends AbstractLocation {

    /**
     * Создает учительскую.
     */
    public TeachersRoom() {
        super(Locations.ROOM);
    }

    @Override
    public boolean canUserEnter(UserInterface user) {
        Roles role = user.getRole().getRole();
        return Roles.TEACHER.equals(role) || Roles.CHIEF.equals(role) ||
                Roles.ADMIN.equals(role);
    }
}