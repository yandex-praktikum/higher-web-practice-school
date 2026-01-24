package ru.yandex.practicum.model.permission;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.condition.DirectorAbsentCondition;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для разрешения входа в кабинет директора.
 */
class EnterCabinTest {

    @Test
    void shouldCreateEnterCabinPermission() {
        EnterCabin permission = new EnterCabin(List.of());

        assertEquals(Actions.ENTER, permission.getAction());
        assertEquals(Targets.CABIN, permission.getTarget());
        assertTrue(permission.getConditions().isEmpty());
        assertFalse(permission.isConditional());
    }

    @Test
    void shouldCreateConditionalEnterCabinPermission() {
        EnterCabin permission = new EnterCabin(List.of(new DirectorAbsentCondition()));

        assertEquals(Actions.ENTER, permission.getAction());
        assertEquals(Targets.CABIN, permission.getTarget());
        assertEquals(1, permission.getConditions().size());
        assertTrue(permission.isConditional());
    }

    @Test
    void shouldHaveCorrectToString() {
        EnterCabin permission = new EnterCabin(List.of());
        assertEquals("ENTER@CABIN", permission.toString());
    }
}