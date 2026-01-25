package ru.yandex.practicum.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PermissionParserTest {

    @Test
    void parsesActionOnly() {
        PermissionParser parser = new PermissionParser();
        Permission p = parser.parse("leave");

        assertEquals("leave", p.getAction());
        assertNull(p.getResource());
        assertFalse(p.isConditional());
        assertTrue(p.matches("leave", "school")); // resource-wide
    }

    @Test
    void parsesActionWithResource() {
        PermissionParser parser = new PermissionParser();
        Permission p = parser.parse("enter:school");

        assertEquals("enter", p.getAction());
        assertEquals("school", p.getResource());
        assertFalse(p.isConditional());
        assertTrue(p.matches("enter", "school"));
        assertFalse(p.matches("enter", "cabin"));
    }

    @Test
    void parsesConditional() {
        PermissionParser parser = new PermissionParser();
        Permission p = parser.parse("watch:journal?");

        assertEquals("watch", p.getAction());
        assertEquals("journal", p.getResource());
        assertTrue(p.isConditional());
        assertEquals("watch:journal?", p.asKey());
    }

    @Test
    void trimsAndNormalizesToLowercase() {
        PermissionParser parser = new PermissionParser();
        Permission p = parser.parse("  EnTeR:ScHoOl?  ");

        assertEquals("enter", p.getAction());
        assertEquals("school", p.getResource());
        assertTrue(p.isConditional());
    }

    @Test
    void invalidTokenThrows() {
        PermissionParser parser = new PermissionParser();
        assertThrows(IllegalArgumentException.class, () -> parser.parse(""));
        assertThrows(IllegalArgumentException.class, () -> parser.parse(":school"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("enter:"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("watch:?"));
    }
}
