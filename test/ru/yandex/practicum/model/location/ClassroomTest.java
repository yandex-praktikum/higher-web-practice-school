package ru.yandex.practicum.model.location;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.role.*;
import ru.yandex.practicum.model.user.User;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для учебного класса.
 */
class ClassroomTest {

    @Test
    void teacherShouldEnterClassroom() {
        Classroom classroom = new Classroom(1);
        User teacher = User.createUser("t", "Учитель", "", "pass", new Teacher(), null);
        assertTrue(classroom.canUserEnter(teacher));
    }

    @Test
    void studentShouldEnterClassroom() {
        Classroom classroom = new Classroom(1);
        User student = User.createUser("s", "Ученик", "", "pass", new Student(), null);
        assertTrue(classroom.canUserEnter(student));
    }

    @Test
    void adminShouldEnterClassroom() {
        Classroom classroom = new Classroom(1);
        User admin = User.createUser("a", "Админ", "", "pass", new Admin(), null);
        assertTrue(classroom.canUserEnter(admin));
    }

    @Test
    void chiefShouldEnterClassroom() {
        Classroom classroom = new Classroom(1);
        User chief = User.createUser("c", "Директор", "", "pass", new Chief(), null);
        assertTrue(classroom.canUserEnter(chief));
    }

    @Test
    void parentShouldNotEnterClassroom() {
        Classroom classroom = new Classroom(1);
        User parent = User.createUser("p", "Родитель", "", "pass", new Parent(), null, List.of());
        assertFalse(classroom.canUserEnter(parent));
    }

    @Test
    void guardShouldNotEnterClassroom() {
        Classroom classroom = new Classroom(1);
        User guard = User.createUser("g", "Охранник", "", "pass", new Guard(), null);
        assertFalse(classroom.canUserEnter(guard));
    }

    @Test
    void shouldHaveCorrectClassNumber() {
        Classroom classroom = new Classroom(5);
        assertEquals(5, classroom.getClassNumber());
    }

    @Test
    void shouldTrackUsersEnteringAndLeaving() {
        Classroom classroom = new Classroom(1);
        User student = User.createUser("s", "Ученик", "", "pass", new Student(), null);

        assertEquals(0, classroom.getCurrentUsers().size());
        classroom.userEnters(student);
        assertEquals(1, classroom.getCurrentUsers().size());
        assertTrue(classroom.getCurrentUsers().contains(student));

        classroom.userLeaves(student);
        assertEquals(0, classroom.getCurrentUsers().size());
    }
}