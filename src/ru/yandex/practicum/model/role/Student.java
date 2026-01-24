package ru.yandex.practicum.model.role;

import ru.yandex.practicum.model.condition.TeacherPresentCondition;
import ru.yandex.practicum.model.permission.*;

import java.util.List;
import java.util.Set;

/**
 * Роль ученика (Крошка Ру).
 * Может входить в школу и в классы только при наличии учителя.
 * Может просматривать журнал только при наличии учителя.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class Student extends AbstractRole {
    private static final Set<Permission> STUDENT_PERMISSIONS = Set.of(
            new EnterSchool(List.of()),
            new EnterClass(List.of(new TeacherPresentCondition())),
            new WatchJournal(List.of(new TeacherPresentCondition()))
    );

    /**
     * Создает роль ученика.
     */
    public Student() {
        super(Roles.STUDENT, STUDENT_PERMISSIONS);
    }
}