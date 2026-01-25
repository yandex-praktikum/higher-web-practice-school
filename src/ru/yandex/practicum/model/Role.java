package ru.yandex.practicum.model;

import java.util.Locale;

/**
 * Application roles. Values correspond to SecureDatabase.ROLES entries.
 */
public enum Role {
    ADMIN,
    CHIEF,
    TEACHER,
    GUARD,
    STUDENT,
    PARENT;

    /**
     * Parses a role name (case-insensitive). Returns null if input is null/blank.
     */
    public static Role fromString(String value) {
        if (value == null) return null;
        String v = value.trim();
        if (v.isEmpty()) return null;
        return Role.valueOf(v.toUpperCase(Locale.ROOT));
    }
}
