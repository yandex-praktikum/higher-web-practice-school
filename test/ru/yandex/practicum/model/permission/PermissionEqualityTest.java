package ru.yandex.practicum.model.permission;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.condition.DirectorAbsentCondition;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты на равенство разрешений.
 */
class PermissionEqualityTest {

    @Test
    void permissionsWithSameActionAndTargetShouldBeEqual() {
        Permission p1 = new EnterCabin(List.of());
        Permission p2 = new EnterCabin(List.of());
        assertEquals(p1, p2);
    }

    @Test
    void permissionsWithDifferentConditionsButSameActionTargetShouldBeEqual() {
        Permission p1 = new EnterCabin(List.of());
        Permission p2 = new EnterCabin(List.of(new DirectorAbsentCondition()));
        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
    }

    @Test
    void permissionSetShouldContainEquivalentPermission() {
        Set<Permission> permissions = Set.of(
                new EnterSchool(List.of()),
                new EnterCabin(List.of())
        );

        assertTrue(permissions.contains(new EnterSchool(List.of())));
        assertTrue(permissions.contains(new EnterCabin(List.of())));
        assertFalse(permissions.contains(new WatchJournal(List.of())));
    }

    @Test
    void differentActionsShouldNotBeEqual() {
        Permission enter = new EnterCabin(List.of());
        Permission watch = new WatchJournal(List.of());
        assertNotEquals(enter, watch);
    }

    @Test
    void differentTargetsShouldNotBeEqual() {
        Permission enterCabin = new EnterCabin(List.of());
        Permission enterClass = new EnterClass(List.of());
        assertNotEquals(enterCabin, enterClass);
    }
}