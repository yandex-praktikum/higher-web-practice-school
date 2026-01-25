package ru.yandex.practicum.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PermissionSetTest {

    @Test
    void splitsConditionalAndUnconditional() {
        PermissionSet set = new PermissionSet("STUDENT");
        set.add(new Permission("enter", "school", false));
        set.add(new Permission("watch", "journal", true));

        assertEquals(1, set.getUnconditional().size());
        assertEquals(1, set.getConditional().size());

        assertTrue(set.hasUnconditional("enter", "school"));
        assertFalse(set.hasUnconditional("watch", "journal"));

        assertTrue(set.hasConditional("watch", "journal"));
        assertFalse(set.hasConditional("enter", "school"));
    }

    @Test
    void actionWidePermissionMatchesAnyResource() {
        PermissionSet set = new PermissionSet("CHIEF");
        set.add(new Permission("enter", null, false));

        assertTrue(set.hasUnconditional("enter", "school"));
        assertTrue(set.hasUnconditional("enter", "cabin"));
        assertTrue(set.hasAny("enter", "class"));
        assertFalse(set.hasAny("leave", "school"));
    }
}
