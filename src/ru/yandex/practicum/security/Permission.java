package ru.yandex.practicum.security;

import java.util.Objects;

/**
 * Atomic permission, parsed from SecureDatabase.ROLE_ACTIONS entries.
 *
 * Examples of raw entries:
 *  - "enter"                 -> action="enter", resource=null, conditional=false
 *  - "enter:school"          -> action="enter", resource="school", conditional=false
 *  - "watch:journal?"        -> action="watch", resource="journal", conditional=true
 *  - "enter:cabin?"          -> action="enter", resource="cabin", conditional=true
 */
public final class Permission {

    private final String action;
    private final String resource;      // may be null when permission is action-wide
    private final boolean conditional;

    public Permission(String action, String resource, boolean conditional) {
        this.action = normalize(action);
        this.resource = resource == null ? null : normalize(resource);
        this.conditional = conditional;
        if (this.action.isEmpty()) {
            throw new IllegalArgumentException("action must not be blank");
        }
    }

    public String getAction() {
        return action;
    }

    /**
     * Resource or scope of permission. Examples: "school", "room", "cabin", "class", "journal".
     * May be {@code null} when permission is action-wide (e.g. "leave").
     */
    public String getResource() {
        return resource;
    }

    /**
     * If true, this permission requires additional policy checks (conditions) based on context/arguments.
     */
    public boolean isConditional() {
        return conditional;
    }

    /**
     * Checks if this permission matches a requested (action, resource) pair.
     * If this permission has null resource, it matches any resource for the same action.
     */
    public boolean matches(String action, String resource) {
        String a = normalize(action);
        String r = resource == null ? null : normalize(resource);
        if (!this.action.equals(a)) return false;
        return this.resource == null || Objects.equals(this.resource, r);
    }

    /**
     * Canonical textual form, useful for logs/debug.
     */
    public String asKey() {
        return action + (resource == null ? "" : ":" + resource) + (conditional ? "?" : "");
    }

    @Override
    public String toString() {
        return "Permission{" + asKey() + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Permission)) return false;
        Permission that = (Permission) o;
        return conditional == that.conditional
                && action.equals(that.action)
                && Objects.equals(resource, that.resource);
    }

    @Override
    public int hashCode() {
        return Objects.hash(action, resource, conditional);
    }

    private static String normalize(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }
}
