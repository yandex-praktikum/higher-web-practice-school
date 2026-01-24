package ru.yandex.practicum.model.location;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.role.*;
import ru.yandex.practicum.model.user.User;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для учительской.
 */
class TeachersRoomTest {

    @Test
    void teacherShouldEnterTeachersRoom() {
        TeachersRoom room = new TeachersRoom();
        User teacher = User.createUser("t", "Учитель", "", "pass", new Teacher(), null);
        assertTrue(room.canUserEnter(teacher));
    }

    @Test
    void chiefShouldEnterTeachersRoom() {
        TeachersRoom room = new TeachersRoom();
        User chief = User.createUser("owl", "Сова", "", "pass", new Chief(), null);
        assertTrue(room.canUserEnter(chief));
    }

    @Test
    void adminShouldEnterTeachersRoom() {
        TeachersRoom room = new TeachersRoom();
        User admin = User.createUser("a", "Админ", "", "pass", new Admin(), null);
        assertTrue(room.canUserEnter(admin));
    }

    @Test
    void studentShouldNotEnterTeachersRoom() {
        TeachersRoom room = new TeachersRoom();
        User student = User.createUser("s", "Ученик", "", "pass", new Student(), null);
        assertFalse(room.canUserEnter(student));
    }

    @Test
    void parentShouldNotEnterTeachersRoom() {
        TeachersRoom room = new TeachersRoom();
        User parent = User.createUser("p", "Родитель", "", "pass", new Parent(), null, null);
        assertFalse(room.canUserEnter(parent));
    }

    @Test
    void guardShouldNotEnterTeachersRoom() {
        TeachersRoom room = new TeachersRoom();
        User guard = User.createUser("g", "Охранник", "", "pass", new Guard(), null);
        assertFalse(room.canUserEnter(guard));
    }
}