package ru.yandex.practicum.model.location;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.role.*;
import ru.yandex.practicum.model.user.User;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для кабинета директора.
 */
class DirectorCabinTest {

    @Test
    void chiefShouldEnterCabin() {
        DirectorCabin cabin = new DirectorCabin();
        User chief = User.createUser("owl", "Сова", "", "pass", new Chief(), null);
        assertTrue(cabin.canUserEnter(chief));
    }

    @Test
    void teacherShouldEnterCabin() {
        DirectorCabin cabin = new DirectorCabin();
        User teacher = User.createUser("t", "Учитель", "", "pass", new Teacher(), null);
        assertTrue(cabin.canUserEnter(teacher));
    }

    @Test
    void adminShouldEnterCabin() {
        DirectorCabin cabin = new DirectorCabin();
        User admin = User.createUser("a", "Админ", "", "pass", new Admin(), null);
        assertTrue(cabin.canUserEnter(admin));
    }

    @Test
    void studentShouldNotEnterCabin() {
        DirectorCabin cabin = new DirectorCabin();
        User student = User.createUser("s", "Ученик", "", "pass", new Student(), null);
        assertFalse(cabin.canUserEnter(student));
    }

    @Test
    void parentShouldNotEnterCabin() {
        DirectorCabin cabin = new DirectorCabin();
        User parent = User.createUser("p", "Родитель", "", "pass", new Parent(), null, List.of());
        assertFalse(cabin.canUserEnter(parent));
    }

    @Test
    void guardShouldNotEnterCabin() {
        DirectorCabin cabin = new DirectorCabin();
        User guard = User.createUser("g", "Охранник", "", "pass", new Guard(), null);
        assertFalse(cabin.canUserEnter(guard));
    }

    @Test
    void shouldCheckDirectorPresence() {
        DirectorCabin cabin = new DirectorCabin();
        User chief = User.createUser("owl", "Сова", "", "pass", new Chief(), null);

        assertFalse(cabin.isDirectorPresent());
        cabin.userEnters(chief);
        assertTrue(cabin.isDirectorPresent());
        cabin.userLeaves(chief);
        assertFalse(cabin.isDirectorPresent());
    }
}