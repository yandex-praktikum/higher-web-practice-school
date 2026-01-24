package ru.yandex.practicum;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.impl.SecureStateImpl;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Интеграционные тесты для приложения Волшебной школы.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
class SecureSchoolTest {

    @Test
    void shouldMaintainStateBetweenUserSessions() {
        SecureStateImpl state = new SecureStateImpl();

        String owlName = state.doAction("login", "owl", "7&");
        assertNotNull(owlName);
        assertEquals("OK", state.doAction("E", "1"));
        assertEquals("OK", state.doAction("E", "2"));
        assertEquals("OK", state.doAction("Q"));

        String eeyoreName = state.doAction("login", "eeyore", "4$");
        assertNotNull(eeyoreName);
        assertEquals("OK", state.doAction("E", "1"));
        assertEquals("Доступ запрещен", state.doAction("E", "2"));
    }

    @Test
    void shouldHandleMultipleLoginLogoutScenarios() {
        SecureStateImpl state = new SecureStateImpl();

        assertNotNull(state.doAction("login", "pooh", "1!"));
        assertEquals("OK", state.doAction("E", "1"));
        assertEquals("Доступ запрещен", state.doAction("E", "2"));
        assertEquals("Доступ запрещен", state.doAction("E", "3"));
        assertEquals("Доступ запрещен", state.doAction("E", "4", "A"));
        assertEquals("OK", state.doAction("Q"));

        assertNotNull(state.doAction("login", "roo", "5%"));
        assertEquals("OK", state.doAction("E", "1"));
        assertEquals("Доступ запрещен", state.doAction("E", "4", "A"));
        assertEquals("OK", state.doAction("Q"));
    }

    @Test
    void shouldTrackActionHistory() {
        SecureStateImpl state = new SecureStateImpl();

        assertNotNull(state.doAction("login", "owl", "7&"));
        assertEquals("OK", state.doAction("E", "1"));
        assertEquals("OK", state.doAction("H"));
        assertEquals("OK", state.doAction("Q"));

        List<Object> history = state.getActionHistory();

        assertTrue(history.stream().anyMatch(x -> x.toString().contains("Успешный вход")));
        assertTrue(history.stream().anyMatch(x -> x.toString().contains("вошел в")));
        assertTrue(history.stream().anyMatch(x -> x.toString().contains("История запрошена")));
        assertTrue(history.stream().anyMatch(x -> x.toString().contains("Выход")));
    }

    @Test
    void shouldHandleJournalAccessCorrectly() {
        SecureStateImpl state = new SecureStateImpl();

        assertNotNull(state.doAction("login", "pooh", "1!"));
        assertEquals("Доступ запрещен", state.doAction("J"));
        assertEquals("OK", state.doAction("Q"));

        assertNotNull(state.doAction("login", "kanga", "??"));
        String journalResult = state.doAction("J");
        assertNotNull(journalResult);
        assertTrue(journalResult.contains("Крошка Ру") ||
                journalResult.contains("No child bound") ||
                journalResult.contains("Child user not found"));
        assertEquals("OK", state.doAction("Q"));

        assertNotNull(state.doAction("login", "robin", "**"));
        journalResult = state.doAction("J");
        assertNotNull(journalResult);
        assertNotEquals("Доступ запрещен", journalResult);
        assertEquals("OK", state.doAction("Q"));
    }

    @Test
    void shouldHandleInvalidCommandsGracefully() {
        SecureStateImpl state = new SecureStateImpl();

        assertEquals("Ошибка", state.doAction("INVALID_COMMAND"));
        assertNull(state.doAction("login"));
        assertNull(state.doAction("login", "owl"));
        assertEquals("Ошибка", state.doAction("E", "1"));
        assertEquals("Ошибка", state.doAction("J"));
        assertEquals("OK", state.doAction("Q"));
    }

    @Test
    void shouldHandleInvalidLocationCodes() {
        SecureStateImpl state = new SecureStateImpl();

        assertNotNull(state.doAction("login", "owl", "7&"));
        assertEquals("Ошибка", state.doAction("E", "99"));
        assertEquals("Ошибка", state.doAction("E", "4"));
        assertEquals("Ошибка", state.doAction("E", "4", "X"));
        assertEquals("OK", state.doAction("Q"));
    }

    @Test
    void shouldUseCorrectPasswordsFromSecureDatabase() {
        SecureStateImpl state = new SecureStateImpl();

        String[] users = {"pooh", "piglet", "tigger", "eeyore", "kanga", "roo", "rabbit", "owl", "robin"};
        String[] passwords = {"1!", "2@", "3#", "4$", "??", "5%", "6^", "7&", "**"};

        for (int i = 0; i < users.length; i++) {
            String result = state.doAction("login", users[i], passwords[i]);
            assertNotNull(result, "Должен войти пользователь " + users[i] + " с паролем " + passwords[i]);
            state.doAction("Q");
        }
    }
}