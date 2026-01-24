package ru.yandex.practicum.service.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.role.Admin;
import ru.yandex.practicum.model.role.Chief;
import ru.yandex.practicum.model.user.User;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для сервиса аутентификации.
 */
class AuthenticationServiceTest {
    private AuthenticationService authService;
    private Map<String, User> users;

    @BeforeEach
    void setUp() {
        users = new HashMap<>();
        // Используем пароли из SecureDatabase
        User owl = User.createUser("owl", "Сова", "🦉", "7&", new Chief(), null);
        User robin = User.createUser("robin", "Кристофер Робин", "🧑", "**", new Admin(), null);

        users.put(owl.getLogin(), owl);
        users.put(robin.getLogin(), robin);

        authService = new AuthenticationService(users);
    }

    @Test
    void shouldAuthenticateExistingUserWithCorrectPassword() {
        User user = authService.authenticate("owl", "7&");
        assertNotNull(user);
        assertEquals("owl", user.getLogin());
        assertEquals("Сова", user.getName());
    }

    @Test
    void shouldNotAuthenticateExistingUserWithWrongPassword() {
        User user = authService.authenticate("owl", "wrong_password");
        assertNull(user);
    }

    @Test
    void shouldNotAuthenticateNonExistingUser() {
        User user = authService.authenticate("unknown", "7&");
        assertNull(user);
    }

    @Test
    void shouldAuthenticateAdminUser() {
        User user = authService.authenticate("robin", "**");
        assertNotNull(user);
        assertEquals("robin", user.getLogin());
        assertEquals("Кристофер Робин", user.getName());
    }

    @Test
    void shouldHandleEmptyPassword() {
        User userWithEmptyPass = User.createUser("empty", "Пустой", "", "", new Admin(), null);
        users.put("empty", userWithEmptyPass);

        User authResult = authService.authenticate("empty", "");
        assertNotNull(authResult);
        assertEquals("empty", authResult.getLogin());
    }

    @Test
    void shouldBeCaseSensitiveForLogin() {
        User user = authService.authenticate("OWL", "7&"); // Верхний регистр
        assertNull(user, "Аутентификация должна быть чувствительна к регистру логина");
    }

    @Test
    void shouldBeCaseSensitiveForPassword() {
        User user = authService.authenticate("owl", "7&"); // Правильный пароль
        assertNotNull(user, "Должен аутентифицироваться с правильным паролем");

        // Используем другой пароль для проверки чувствительности
        user = authService.authenticate("owl", "7& "); // Пробел в конце
        assertNull(user, "Должен быть null при неправильном пароле");

        // Или создадим пользователя с буквенным паролем
        User testUser = User.createUser("test", "Тест", "", "PassWord123", new Admin(), null);
        users.put("test", testUser);
        authService = new AuthenticationService(users);

        assertNotNull(authService.authenticate("test", "PassWord123"));
        assertNull(authService.authenticate("test", "password123")); // другой регистр
    }

    @Test
    void shouldAuthenticateTeacherWithCorrectPassword() {
        // Добавляем учителя для теста
        User piglet = User.createUser("piglet", "Пятачок", "🐷", "2@", new ru.yandex.practicum.model.role.Teacher(), null);
        users.put("piglet", piglet);
        authService = new AuthenticationService(users);

        User user = authService.authenticate("piglet", "2@");
        assertNotNull(user);
        assertEquals("piglet", user.getLogin());
    }
}