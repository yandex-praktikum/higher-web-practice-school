package ru.yandex.practicum.model.user;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.location.School;
import ru.yandex.practicum.model.role.Admin;
import ru.yandex.practicum.model.role.Parent;
import ru.yandex.practicum.model.role.Student;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для пользователей.
 */
class UserTest {

    @Test
    void shouldCreateValidUser() {
        User user = User.createUser("test", "Тест", "🐱", "pass123", new Admin(), new School());

        assertEquals("test", user.getLogin());
        assertEquals("Тест", user.getName());
        assertEquals("🐱", user.getIcon());
        assertTrue(user.checkPassword("pass123"));  // Проверяем через checkPassword
        assertFalse(user.checkPassword("wrong"));
        assertInstanceOf(Admin.class, user.getRole());
    }

    @Test
    void shouldCreateParentWithChildren() {
        User parent = User.createUser("kanga", "Кенга", "🦘", "pass", new Parent(), new School(),
                List.of("Крошка Ру"));

        assertEquals(1, parent.getChildrenNames().size());
        assertEquals("Крошка Ру", parent.getChildrenNames().getFirst());
    }

    @Test
    void shouldNotAllowParentRoleWithoutChildrenValidation() {
        assertDoesNotThrow(() ->
                User.createUser("parent", "Родитель", "", "pass", new Parent(), new School(), List.of()));
    }

    @Test
    void shouldThrowExceptionWhenParentIsChildOfHimself() {
        assertThrows(IllegalArgumentException.class, () ->
                User.createUser("kanga", "Кенга", "", "pass", new Parent(), new School(),
                        List.of("Кенга")));
    }

    @Test
    void shouldThrowExceptionWhenStudentHasChildren() {
        assertThrows(IllegalArgumentException.class, () ->
                User.createUser("roo", "Крошка Ру", "", "pass", new Student(), new School(),
                        List.of("ребенок")));
    }

    @Test
    void shouldUpdateCurrentLocation() {
        User user = User.createUser("test", "Тест", "", "pass", new Admin(), null);
        School school = new School();

        assertNull(user.getCurrentLocation());
        user.setCurrentLocation(school);
        assertEquals(school, user.getCurrentLocation());
    }

    @Test
    void usersWithSameLoginShouldBeEqual() {
        User user1 = User.createUser("test", "Тест1", "", "pass", new Admin(), null);
        User user2 = User.createUser("test", "Тест2", "", "pass2", new Admin(), null);

        assertEquals(user1, user2);
        assertEquals(user1.hashCode(), user2.hashCode());
    }

    @Test
    void usersWithDifferentLoginsShouldNotBeEqual() {
        User user1 = User.createUser("test1", "Тест", "", "pass", new Admin(), null);
        User user2 = User.createUser("test2", "Тест", "", "pass", new Admin(), null);

        assertNotEquals(user1, user2);
    }

    @Test
    void shouldReturnCorrectToString() {
        User user = User.createUser("test", "Тест", "", "pass", new Admin(), null);
        String toString = user.toString();

        assertTrue(toString.contains("test"));
        assertTrue(toString.contains("Тест"));
        assertTrue(toString.contains("ADMIN"));
    }

    @Test
    void shouldHandleNullChildrenList() {
        User parent = User.createUser("parent", "Родитель", "", "pass", new Parent(), new School(), null);
        assertNotNull(parent.getChildrenNames());
        assertTrue(parent.getChildrenNames().isEmpty());
    }

    @Test
    void shouldValidateEmptyLogin() {
        assertThrows(IllegalArgumentException.class, () ->
                User.createUser("", "Имя", "", "pass", new Admin(), new School()));
    }

    @Test
    void shouldValidateEmptyName() {
        assertThrows(IllegalArgumentException.class, () ->
                User.createUser("login", "", "", "pass", new Admin(), new School()));
    }

    @Test
    void shouldValidateNullPassword() {
        assertThrows(IllegalArgumentException.class, () ->
                User.createUser("login", "Имя", "", null, new Admin(), new School()));
    }
}