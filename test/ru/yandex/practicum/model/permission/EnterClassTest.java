package ru.yandex.practicum.model.permission;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.condition.TeacherPresentCondition;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для разрешения входа в класс.
 */
class EnterClassTest {

    @Test
    void shouldCreateEnterClassPermission() {
        EnterClass permission = new EnterClass(List.of());

        assertEquals(Actions.ENTER, permission.getAction());
        assertEquals(Targets.CLASS, permission.getTarget());
    }

    @Test
    void shouldCreateConditionalEnterClassPermission() {
        EnterClass permission = new EnterClass(List.of(new TeacherPresentCondition()));

        assertEquals(Actions.ENTER, permission.getAction());
        assertEquals(Targets.CLASS, permission.getTarget());
        assertEquals(1, permission.getConditions().size());
        assertTrue(permission.isConditional());
    }
}