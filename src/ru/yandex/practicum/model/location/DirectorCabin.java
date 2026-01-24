package ru.yandex.practicum.model.location;

import ru.yandex.practicum.model.role.Roles;
import ru.yandex.practicum.model.user.UserInterface;

/**
 * Класс, представляющий кабинет директора.
 * Имеет строгие ограничения доступа.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class DirectorCabin extends AbstractLocation {

    /**
     * Создает кабинет директора.
     */
    public DirectorCabin() {
        super(Locations.CABIN);
    }

    @Override
    public boolean canUserEnter(UserInterface user) {
        Roles role = user.getRole().getRole();
        return Roles.CHIEF.equals(role) || Roles.ADMIN.equals(role) ||
                Roles.TEACHER.equals(role);
    }
}