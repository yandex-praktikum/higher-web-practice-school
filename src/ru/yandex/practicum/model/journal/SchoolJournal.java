package ru.yandex.practicum.model.journal;

import ru.yandex.practicum.model.role.Roles;
import ru.yandex.practicum.model.user.UserInterface;

/**
 * Конкретная реализация журнала оценок для Волшебной школы.
 * Определяет политику доступа различных ролей к журналу оценок.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class SchoolJournal extends AbstractJournal {

    @Override
    public boolean canUserView(UserInterface user, UserInterface targetStudent) {
        Roles userRole = user.getRole().getRole();
        if (Roles.PARENT == userRole) {
            return user.getChildrenNames().contains(targetStudent.getName());
        }
        return Roles.TEACHER == userRole || Roles.CHIEF == userRole || Roles.ADMIN == userRole;
    }

    @Override
    public boolean canUserEdit(UserInterface user) {
        Roles userRole = user.getRole().getRole();
        return Roles.TEACHER == userRole || Roles.ADMIN == userRole;
    }
}