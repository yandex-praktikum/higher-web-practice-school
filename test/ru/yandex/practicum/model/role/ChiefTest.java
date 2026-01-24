package ru.yandex.practicum.model.role;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.permission.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChiefTest {

    @Test
    void chiefShouldHaveEnterSchoolPermission() {
        Chief chief = new Chief();
        assertTrue(chief.hasPermission(new EnterSchool(List.of())));
    }

    @Test
    void chiefShouldHaveEnterClassPermission() {
        Chief chief = new Chief();
        assertTrue(chief.hasPermission(new EnterClass(List.of())));
    }

    @Test
    void chiefShouldHaveEnterCabinPermission() {
        Chief chief = new Chief();
        assertTrue(chief.hasPermission(new EnterCabin(List.of())));
    }

    @Test
    void chiefShouldHaveWatchJournalPermission() {
        Chief chief = new Chief();
        assertTrue(chief.hasPermission(new WatchJournal(List.of())));
    }

    @Test
    void chiefShouldNotHaveEditJournalPermission() {
        Chief chief = new Chief();
        assertFalse(chief.hasPermission(new EditJournal(List.of())));
    }

    @Test
    void chiefRoleShouldBeChief() {
        Chief chief = new Chief();
        assertEquals(Roles.CHIEF, chief.getRole());
    }

    @Test
    void chiefShouldHaveExactly4Permissions() {
        Chief chief = new Chief();
        assertEquals(5, chief.getPermissions().size());
    }
}