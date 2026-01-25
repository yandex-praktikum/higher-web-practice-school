package ru.yandex.practicum.model;

import java.util.Locale;

/**
 * School areas (locations).
 *
 * This enum is intentionally minimal and matches the console menu.
 * You can extend it later (e.g., add principal cabinet vs. owl cabin) if needed.
 */
public enum Area {
    OUTSIDE("outside"),

    SCHOOL("school"),
    OWL_CABIN("cabin"),
    TEACHERS_ROOM("room"),

    CLASS_A("class"),
    CLASS_B("class"),
    CLASS_C("class"),
    CLASS_D("class");

    /**
     * Resource tag used when checking permissions (matches SecureDatabase.AREA values).
     * Example: entering CLASS_A still checks resource "class".
     */
    private final String permissionResource;

    Area(String permissionResource) {
        this.permissionResource = permissionResource;
    }

    public String getPermissionResource() {
        return permissionResource;
    }

    public boolean isClassroom() {
        return this == CLASS_A || this == CLASS_B || this == CLASS_C || this == CLASS_D;
    }

    public static Area classroom(char letter) {
        return switch (Character.toUpperCase(letter)) {
            case 'A' -> CLASS_A;
            case 'B' -> CLASS_B;
            case 'C' -> CLASS_C;
            case 'D' -> CLASS_D;
            default -> throw new IllegalArgumentException("Unknown class: " + letter);
        };
    }

    /**
     * Parses a simple token into area. Examples: "school", "room", "cabin", "A".
     */
    public static Area fromToken(String token) {
        if (token == null || token.isBlank()) return null;
        String t = token.trim().toLowerCase(Locale.ROOT);

        return switch (t) {
            case "outside" -> OUTSIDE;
            case "school" -> SCHOOL;
            case "room", "teachers", "teachers_room", "teachersroom" -> TEACHERS_ROOM;
            case "cabin", "owl", "owl_cabin", "owlcabin" -> OWL_CABIN;
            case "a" -> CLASS_A;
            case "b" -> CLASS_B;
            case "c" -> CLASS_C;
            case "d" -> CLASS_D;
            default -> null;
        };
    }
}
