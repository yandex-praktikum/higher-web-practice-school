package ru.yandex.practicum.model.role;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.condition.OwnChildOnlyCondition;
import ru.yandex.practicum.model.permission.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для роли родителя.
 */
class ParentTest {

    @Test
    void parentShouldHaveEnterSchoolPermission() {
        Parent parent = new Parent();
        assertTrue(parent.hasPermission(new EnterSchool(List.of())));
    }

    @Test
    void parentShouldHaveConditionalWatchJournalPermission() {
        Parent parent = new Parent();
        // Родитель имеет разрешение WatchJournal с условием OwnChildOnlyCondition
        assertTrue(parent.hasPermission(new WatchJournal(List.of(new OwnChildOnlyCondition()))));
    }

    @Test
    void parentShouldNotHaveEnterClassPermission() {
        Parent parent = new Parent();
        assertFalse(parent.hasPermission(new EnterClass(List.of())));
    }

    @Test
    void parentShouldNotHaveEnterCabinPermission() {
        Parent parent = new Parent();
        assertFalse(parent.hasPermission(new EnterCabin(List.of())));
    }

    @Test
    void parentShouldNotHaveEditJournalPermission() {
        Parent parent = new Parent();
        assertFalse(parent.hasPermission(new EditJournal(List.of())));
    }

    @Test
    void parentWatchJournalPermissionShouldBeConditional() {
        Parent parent = new Parent();
        Permission watchJournalPermission = parent.getPermissions().stream()
                .filter(p -> p.getAction() == Actions.WATCH && p.getTarget() == Targets.JOURNAL)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Родитель должен иметь разрешение WatchJournal"));

        assertTrue(watchJournalPermission.isConditional(),
                "Разрешение родителя на просмотр журнала должно быть условным");
        assertEquals(1, watchJournalPermission.getConditions().size());
        assertInstanceOf(OwnChildOnlyCondition.class, watchJournalPermission.getConditions().getFirst());
    }
}