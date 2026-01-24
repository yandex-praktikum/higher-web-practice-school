package ru.yandex.practicum.model.condition;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.location.Classroom;
import ru.yandex.practicum.model.role.Student;
import ru.yandex.practicum.model.role.Teacher;
import ru.yandex.practicum.model.user.User;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для условия присутствия учителя в классе.
 */
class TeacherPresentConditionTest {
    private TeacherPresentCondition condition;
    private Classroom classroom;

    @BeforeEach
    void setUp() {
        condition = new TeacherPresentCondition();
        classroom = new Classroom(1);
    }

    @Test
    void shouldReturnFalseWhenNoTeacherInClass() {
        User student = User.createUser("roo", "Крошка Ру", "", "pass", new Student(), null);
        assertFalse(condition.check(student, classroom));
    }

    @Test
    void shouldReturnTrueWhenTeacherPresent() {
        User teacher = User.createUser("piglet", "Пятачок", "", "pass", new Teacher(), null);
        classroom.userEnters(teacher);

        User student = User.createUser("roo", "Крошка Ру", "", "pass", new Student(), null);
        assertTrue(condition.check(student, classroom));
    }

    @Test
    void shouldHandleWrongContext() {
        User student = User.createUser("roo", "Крошка Ру", "", "pass", new Student(), null);
        assertFalse(condition.check(student, "не_локация"));
    }
}