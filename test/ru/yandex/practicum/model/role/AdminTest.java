package ru.yandex.practicum.model.role;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.permission.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AdminTest {

    @Test
    void adminShouldHaveEnterSchoolPermission() {
        Admin admin = new Admin();
        assertTrue(admin.hasPermission(new EnterSchool(List.of())));
    }

    @Test
    void adminShouldHaveEnterClassPermission() {
        Admin admin = new Admin();
        assertTrue(admin.hasPermission(new EnterClass(List.of())));
    }

    @Test
    void adminShouldHaveEnterCabinPermission() {
        Admin admin = new Admin();
        assertTrue(admin.hasPermission(new EnterCabin(List.of())));
    }

    @Test
    void adminShouldHaveEnterRoomPermission() {
        Admin admin = new Admin();
        assertTrue(admin.hasPermission(new EnterRoom(List.of())));
    }

    @Test
    void adminShouldHaveWatchJournalPermission() {
        Admin admin = new Admin();
        assertTrue(admin.hasPermission(new WatchJournal(List.of())));
    }

    @Test
    void adminShouldHaveEditJournalPermission() {
        Admin admin = new Admin();
        assertTrue(admin.hasPermission(new EditJournal(List.of())));
    }

    @Test
    void adminRoleShouldBeAdmin() {
        Admin admin = new Admin();
        assertEquals(Roles.ADMIN, admin.getRole());
    }

    @Test
    void adminShouldHaveAllPermissions() {
        Admin admin = new Admin();
        assertEquals(6, admin.getPermissions().size());
    }
}