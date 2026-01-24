package ru.yandex.practicum.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.role.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для основной реализации системы безопасности.
 * Проверяет корректность загрузки пользователей и работу системы.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
class SecureStateImplTest {
    private SecureStateImpl secureState;

    @BeforeEach
    void setUp() {
        secureState = new SecureStateImpl();
    }

    @Test
    void shouldLoadAllUsersFromDatabase() {
        List<Object> areaList = secureState.getAreaList();
        assertNotNull(areaList);
        assertFalse(areaList.isEmpty());
    }

    @Test
    void shouldHandleConsecutiveUserSessions() {
        // Сначала входит администратор
        String adminName = secureState.doAction("login", "robin", "**");
        assertNotNull(adminName);
        assertEquals("Кристофер Робин", adminName);

        assertEquals("OK", secureState.doAction("E", "1")); // Школа
        assertEquals("OK", secureState.doAction("E", "2")); // Кабинет
        assertEquals("OK", secureState.doAction("Q")); // Выход

        // Затем входит ученик
        String studentName = secureState.doAction("login", "roo", "5%");
        assertNotNull(studentName);
        assertEquals("Крошка Ру", studentName);

        assertEquals("OK", secureState.doAction("E", "1")); // Школа
        assertEquals("Доступ запрещен", secureState.doAction("E", "2")); // Кабинет запрещен
    }

    @Test
    void shouldClearStateOnLogout() {
        // Пользователь входит и выполняет действия
        String owlName = secureState.doAction("login", "owl", "7&");
        assertNotNull(owlName);

        assertEquals("OK", secureState.doAction("E", "1"));
        assertEquals("OK", secureState.doAction("E", "2"));

        // Выход
        assertEquals("OK", secureState.doAction("Q"));

        // Новый пользователь не должен видеть предыдущее состояние
        String pigletName = secureState.doAction("login", "piglet", "2@");
        assertNotNull(pigletName);

        // Проверяем, что система в начальном состоянии
        assertEquals("OK", secureState.doAction("E", "1"));
        assertEquals("Доступ запрещен", secureState.doAction("E", "2")); // Кабинет директора
    }

    @Test
    void shouldHandleInvalidAuthentication() {
        // Неправильный пароль
        String result = secureState.doAction("login", "owl", "wrong_password");
        assertNull(result);

        // Несуществующий пользователь
        result = secureState.doAction("login", "nonexistent", "password");
        assertNull(result);

        // Пустой логин
        result = secureState.doAction("login", "", "password");
        assertNull(result);

        // Пустой пароль (но в базе есть пароли для всех)
        result = secureState.doAction("login", "owl", "");
        assertNull(result);
    }

    @Test
    void shouldMaintainActionHistory() {
        // Выполняем несколько действий
        secureState.doAction("login", "rabbit", "6^");
        secureState.doAction("E", "1");
        secureState.doAction("H");
        secureState.doAction("Q");

        // Проверяем историю
        List<Object> history = secureState.getActionHistory();
        assertNotNull(history);
        assertFalse(history.isEmpty());
        assertTrue(history.size() >= 4); // как минимум 4 записи
    }

    @Test
    void shouldHandleJournalAccessForDifferentRoles() {
        // Охранник не может смотреть журнал
        secureState.doAction("login", "pooh", "1!");
        assertEquals("Доступ запрещен", secureState.doAction("J"));
        secureState.doAction("Q");

        // Учитель может смотреть журнал
        secureState.doAction("login", "piglet", "2@");
        String journalResult = secureState.doAction("J");
        assertNotNull(journalResult);
        assertNotEquals("Доступ запрещен", journalResult);
        secureState.doAction("Q");

        // Родитель может смотреть только своего ребенка
        secureState.doAction("login", "kanga", "??");
        journalResult = secureState.doAction("J");
        assertNotNull(journalResult);
        assertTrue(journalResult.contains("Крошка Ру"));
        secureState.doAction("Q");
    }

    @Test
    void shouldReturnAreaListWithCurrentState() {
        // Пользователь входит в школу
        secureState.doAction("login", "owl", "7&");
        secureState.doAction("E", "1"); // Вход в школу

        List<Object> areaList = secureState.getAreaList();
        assertNotNull(areaList);

        // Проверяем, что в списке есть информация о школе
        boolean schoolFound = areaList.stream()
                .anyMatch(area -> area.toString().contains("school"));
        assertTrue(schoolFound, "Список зон должен содержать школу");

        secureState.doAction("Q");
    }
}