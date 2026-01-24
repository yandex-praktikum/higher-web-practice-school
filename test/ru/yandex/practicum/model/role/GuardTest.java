package ru.yandex.practicum.model.role;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.permission.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для роли охранника.
 */
class GuardTest {

    @Test
    void guardShouldHaveEnterSchoolPermission() {
        Guard guard = new Guard();
        assertTrue(guard.hasPermission(new EnterSchool(List.of())));
    }

    @Test
    void guardShouldNotHaveEnterClassPermission() {
        Guard guard = new Guard();
        assertFalse(guard.hasPermission(new EnterClass(List.of())));
    }

    @Test
    void guardShouldNotHaveEnterCabinPermission() {
        Guard guard = new Guard();
        assertFalse(guard.hasPermission(new EnterCabin(List.of())));
    }

    @Test
    void guardShouldNotHaveWatchJournalPermission() {
        Guard guard = new Guard();
        assertFalse(guard.hasPermission(new WatchJournal(List.of())));
    }

    @Test
    void guardShouldNotHaveEditJournalPermission() {
        Guard guard = new Guard();
        assertFalse(guard.hasPermission(new EditJournal(List.of())));
    }

    @Test
    void guardShouldHaveOnlyOnePermission() {
        Guard guard = new Guard();
        assertEquals(1, guard.getPermissions().size());
    }
}