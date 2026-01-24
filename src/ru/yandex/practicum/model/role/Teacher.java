package ru.yandex.practicum.model.role;

import ru.yandex.practicum.model.condition.DirectorAbsentCondition;
import ru.yandex.practicum.model.permission.*;

import java.util.List;
import java.util.Set;

/**
 * Роль учителя (Пятачок, Кролик, Тигра, Иа-Иа).
 * Может входить в классы, учительскую и кабинет директора (при его отсутствии).
 * Может просматривать и редактировать журнал.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class Teacher extends AbstractRole {
    private static final Set<Permission> TEACHER_PERMISSIONS = Set.of(
            new EnterSchool(List.of()),
            new EnterClass(List.of()),
            new EnterRoom(List.of()),
            new EnterCabin(List.of(new DirectorAbsentCondition())),
            new WatchJournal(List.of()),
            new EditJournal(List.of())
    );

    /**
     * Создает роль учителя.
     */
    public Teacher() {
        super(Roles.TEACHER, TEACHER_PERMISSIONS);
    }
}