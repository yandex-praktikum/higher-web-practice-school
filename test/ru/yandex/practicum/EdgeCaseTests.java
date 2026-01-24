package ru.yandex.practicum;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.impl.SecureStateImpl;
import ru.yandex.practicum.model.role.Teacher;
import ru.yandex.practicum.model.user.User;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты граничных случаев и особых ситуаций.
 * Проверяет обработку некорректных данных и исключительных ситуаций.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
class EdgeCaseTests {

    @Test
    void shouldHandleSpecialCharactersInPasswords() {
        SecureStateImpl state = new SecureStateImpl();

        // Берем данные из SecureDatabase
        String[] users = SecureDatabase.USERS;
        String[] passwords = SecureDatabase.PASSWORDS;

        // Проверяем всех пользователей с их реальными паролями
        for (int i = 0; i < users.length; i++) {
            String user = users[i];
            String password = passwords[i];

            String result = state.doAction("login", user, password);
            assertNotNull(result,
                    "Должен войти пользователь " + user + " с паролем из SecureDatabase: " + password);
            state.doAction("Q");
        }
    }

    @Test
    void shouldHandleUserCreationValidation() {
        // Проверка валидации при создании пользователя

        // Нормальный пользователь
        assertDoesNotThrow(() ->
                User.createUser("valid", "Валидный", "👤", "password123", new Teacher(), null)
        );

        // Пустой логин
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                User.createUser("", "Имя", "👤", "pass", new Teacher(), null)
        );
        assertEquals("Логин не может быть пустым", exception.getMessage());

        // Пустое имя
        exception = assertThrows(IllegalArgumentException.class, () ->
                User.createUser("login", "", "👤", "pass", new Teacher(), null)
        );
        assertEquals("Имя не может быть пустым", exception.getMessage());

        // Null пароль
        exception = assertThrows(IllegalArgumentException.class, () ->
                User.createUser("login", "Имя", "👤", null, new Teacher(), null)
        );
        assertEquals("Пароль не может быть null", exception.getMessage());

        // Null роль
        exception = assertThrows(IllegalArgumentException.class, () ->
                User.createUser("login", "Имя", "👤", "pass", null, null)
        );
        assertEquals("Роль не может быть null", exception.getMessage());
    }

    @Test
    void shouldHandleParentWithMultipleChildren() {
        // Родитель с несколькими детьми
        assertDoesNotThrow(() ->
                User.createUser("parent", "Родитель", "👨‍👩‍👧‍👦", "pass",
                        new ru.yandex.practicum.model.role.Parent(), null,
                        java.util.List.of("Ребенок1", "Ребенок2", "Ребенок3"))
        );
    }

    @Test
    void shouldPreventStudentFromHavingChildren() {
        // Ученик не может иметь детей
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                User.createUser("student", "Ученик", "👨‍🎓", "pass",
                        new ru.yandex.practicum.model.role.Student(), null,
                        java.util.List.of("Ребенок"))
        );
        assertTrue(exception.getMessage().contains("Только пользователи с ролью PARENT могут иметь детей"));
    }

    @Test
    void shouldHandleSelfParentingPrevention() {
        // Пользователь не может быть родителем самого себя
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                User.createUser("kanga", "Кенга", "🦘", "pass",
                        new ru.yandex.practicum.model.role.Parent(), null,
                        java.util.List.of("Кенга"))
        );
        assertTrue(exception.getMessage().contains("Пользователь не может быть родителем самого себя"));

        // По логину
        exception = assertThrows(IllegalArgumentException.class, () ->
                User.createUser("parent", "Родитель", "👪", "pass",
                        new ru.yandex.practicum.model.role.Parent(), null,
                        java.util.List.of("parent"))
        );
        assertTrue(exception.getMessage().contains("Пользователь не может быть родителем самого себя"));
    }

    @Test
    void shouldHandleNullAndEmptyChildrenList() {
        // Null список детей
        User parentWithNullChildren = User.createUser("parent1", "Родитель1", "👨", "pass",
                new ru.yandex.practicum.model.role.Parent(), null, null);
        assertNotNull(parentWithNullChildren.getChildrenNames());
        assertTrue(parentWithNullChildren.getChildrenNames().isEmpty());

        // Пустой список детей
        User parentWithEmptyChildren = User.createUser("parent2", "Родитель2", "👩", "pass",
                new ru.yandex.practicum.model.role.Parent(), null, java.util.List.of());
        assertNotNull(parentWithEmptyChildren.getChildrenNames());
        assertTrue(parentWithEmptyChildren.getChildrenNames().isEmpty());
    }

    @Test
    void shouldHandleCaseSensitiveLogins() {
        SecureStateImpl state = new SecureStateImpl();

        // Берем реального пользователя из SecureDatabase
        String realUser = SecureDatabase.USERS[7]; // "owl"
        String realPassword = SecureDatabase.PASSWORDS[7]; // "7&"

        // Правильный логин (нижний регистр)
        String result1 = state.doAction("login", realUser, realPassword);
        assertNotNull(result1);
        state.doAction("Q");

        // Тот же логин в верхнем регистре
        String result2 = state.doAction("login", realUser.toUpperCase(), realPassword);
        assertNull(result2, "Логин должен быть чувствителен к регистру");

        // Смешанный регистр
        String mixedCase = realUser.substring(0, 1).toUpperCase() + realUser.substring(1);
        String result3 = state.doAction("login", mixedCase, realPassword);
        assertNull(result3, "Логин должен быть чувствителен к регистру");
    }

    @Test
    void shouldHandleWhitespaceInCredentials() {
        SecureStateImpl state = new SecureStateImpl();

        // Берем реального пользователя из SecureDatabase
        String realUser = SecureDatabase.USERS[7]; // "owl"
        String realPassword = SecureDatabase.PASSWORDS[7]; // "7&"

        // Логин с пробелами
        String result1 = state.doAction("login", " " + realUser + " ", realPassword);
        assertNull(result1, "Логин с пробелами не должен работать");

        // Пароль с пробелами
        String result2 = state.doAction("login", realUser, " " + realPassword + " ");
        assertNull(result2, "Пароль с пробелами не должен работать");

        // Табуляция в логине
        String result3 = state.doAction("login", "\t" + realUser + "\t", realPassword);
        assertNull(result3, "Логин с табуляцией не должен работать");
    }

    @Test
    void shouldHandleVeryLongInput() {
        SecureStateImpl state = new SecureStateImpl();

        // Берем реального пользователя для сравнения
        String realUser = SecureDatabase.USERS[7];
        String realPassword = SecureDatabase.PASSWORDS[7];

        // Очень длинный логин
        String longLogin = "a".repeat(1000);
        String result1 = state.doAction("login", longLogin, realPassword);
        assertNull(result1, "Очень длинный логин не должен работать");

        // Очень длинный пароль
        String longPassword = "p".repeat(1000);
        String result2 = state.doAction("login", realUser, longPassword);
        assertNull(result2, "Очень длинный пароль не должен работать");

        // Очень длинная команда
        String longCommand = "E " + "1 ".repeat(100);
        String result3 = state.doAction(longCommand, "arg1", "arg2");
        assertEquals("Ошибка", result3, "Очень длинная команда должна возвращать ошибку");
    }

    @Test
    void shouldHandleSystemCommandsWithExtraArguments() {
        SecureStateImpl state = new SecureStateImpl();

        // Берем реального пользователя
        String realUser = SecureDatabase.USERS[7];
        String realPassword = SecureDatabase.PASSWORDS[7];

        // Команда LOGIN с недостаточными аргументами
        String result1 = state.doAction("login");
        assertNull(result1);

        // Команда LOGIN только с логином
        String result2 = state.doAction("login", realUser);
        assertNull(result2);

        // Команда LOGIN с лишними аргументами
        String result3 = state.doAction("login", realUser, realPassword, "extra", "args");
        // Система должна игнорировать лишние аргументы
        assertNotNull(result3);
        state.doAction("Q");
    }

    @Test
    void shouldHandleEmptySystemState() {
        SecureStateImpl state = new SecureStateImpl();

        // Получение истории в пустом состоянии
        java.util.List<Object> history = state.getActionHistory();
        assertNotNull(history);

        // Получение списка зон
        java.util.List<Object> areas = state.getAreaList();
        assertNotNull(areas);
        assertFalse(areas.isEmpty());

        // Попытка выхода без входа
        String result = state.doAction("Q");
        assertEquals("OK", result, "Выход без входа должен работать");

        // Попытка покинуть зону без входа
        result = state.doAction("L");
        assertEquals("Ошибка", result, "Выход из зоны без входа должен возвращать ошибку");

        // Попытка посмотреть журнал без входа
        result = state.doAction("J");
        assertEquals("Ошибка", result, "Просмотр журнала без входа должен возвращать ошибку");
    }

    @Test
    void shouldUseAllIconsFromSecureDatabase() {
        // Проверяем, что все иконки из SecureDatabase используются
        Map<String, String> icons = SecureDatabase.USER_ICONS;
        String[] users = SecureDatabase.USERS;

        for (String user : users) {
            assertTrue(icons.containsKey(user),
                    "Для пользователя " + user + " должна быть иконка в SecureDatabase.USER_ICONS");
            String icon = icons.get(user);
            assertNotNull(icon, "Иконка пользователя " + user + " не должна быть null");
            assertFalse(icon.trim().isEmpty(), "Иконка пользователя " + user + " не должна быть пустой");
        }

        assertEquals(users.length, icons.size(),
                "Количество иконок должно совпадать с количеством пользователей");
    }

    @Test
    void shouldHaveConsistentDataInSecureDatabase() {
        // Проверяем целостность данных в SecureDatabase

        String[] users = SecureDatabase.USERS;
        String[] passwords = SecureDatabase.PASSWORDS;
        String[][] userRoles = SecureDatabase.USER_ROLES;
        Map<String, String> icons = SecureDatabase.USER_ICONS;

        // Все массивы должны быть одинаковой длины
        assertEquals(users.length, passwords.length,
                "Количество пользователей и паролей должно совпадать");
        assertEquals(users.length, userRoles.length,
                "Количество пользователей и ролей должно совпадать");
        assertEquals(users.length, icons.size(),
                "Количество пользователей и иконок должно совпадать");

        // Проверяем, что у каждого пользователя есть пароль
        for (int i = 0; i < users.length; i++) {
            String user = users[i];
            String password = passwords[i];
            String[] roleData = userRoles[i];

            assertNotNull(user, "Логин пользователя не должен быть null");
            assertFalse(user.trim().isEmpty(), "Логин пользователя не должен быть пустым");

            assertNotNull(password, "Пароль пользователя " + user + " не должен быть null");
            assertFalse(password.trim().isEmpty(), "Пароль пользователя " + user + " не должен быть пустым");

            assertNotNull(roleData, "Роль пользователя " + user + " не должна быть null");
            assertEquals(1, roleData.length, "У пользователя " + user + " должна быть одна роль");
            assertNotNull(roleData[0], "Название роли пользователя " + user + " не должно быть null");
            assertFalse(roleData[0].trim().isEmpty(), "Название роли пользователя " + user + " не должно быть пустым");
        }

        // Проверяем уникальность логинов
        for (int i = 0; i < users.length; i++) {
            for (int j = i + 1; j < users.length; j++) {
                assertNotEquals(users[i], users[j],
                        "Логины должны быть уникальными: " + users[i] + " и " + users[j]);
            }
        }
    }
}