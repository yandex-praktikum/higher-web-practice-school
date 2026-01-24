package ru.yandex.practicum.model.permission;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.condition.OwnChildOnlyCondition;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для разрешения просмотра журнала.
 */
class WatchJournalTest {

    @Test
    void shouldCreateWatchJournalPermission() {
        WatchJournal permission = new WatchJournal(List.of());

        assertEquals(Actions.WATCH, permission.getAction());
        assertEquals(Targets.JOURNAL, permission.getTarget());
    }

    @Test
    void shouldCreateConditionalWatchJournalPermission() {
        WatchJournal permission = new WatchJournal(List.of(new OwnChildOnlyCondition()));

        assertEquals(Actions.WATCH, permission.getAction());
        assertEquals(Targets.JOURNAL, permission.getTarget());
        assertEquals(1, permission.getConditions().size());
        assertTrue(permission.isConditional());
    }
}