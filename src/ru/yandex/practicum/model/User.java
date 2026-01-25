package ru.yandex.practicum.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Minimal user model for the SecureSchool project.
 *
 * Contains:
 *  - login (unique id)
 *  - icon (optional, for printing)
 *  - roles (at least one)
 */
public final class User {

    private final String login;
    private final String icon;
    private final Set<Role> roles;

    public User(String login, String icon, Set<Role> roles) {
        this.login = normalizeRequired(login, "login");
        this.icon = icon == null ? null : icon.trim();

        Objects.requireNonNull(roles, "roles");
        if (roles.isEmpty()) {
            throw new IllegalArgumentException("roles must not be empty");
        }
        // keep insertion order stable for printing
        this.roles = Collections.unmodifiableSet(new LinkedHashSet<>(roles));
    }

    public String getLogin() {
        return login;
    }

    public String getIcon() {
        return icon;
    }

    public Set<Role> getRoles() {
        return roles;
    }

    public boolean hasRole(Role role) {
        return roles.contains(role);
    }

    /**
     * Convenience: returns the first role in the set (stable order).
     * Useful when your app assumes a single primary role per user.
     */
    public Role getPrimaryRole() {
        return roles.iterator().next();
    }

    @Override
    public String toString() {
        String prefix = (icon == null || icon.isBlank()) ? "" : (icon + " ");
        return prefix + login + " " + roles;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        User user = (User) o;
        return login.equals(user.login);
    }

    @Override
    public int hashCode() {
        return Objects.hash(login);
    }

    private static String normalizeRequired(String value, String field) {
        if (value == null) throw new IllegalArgumentException(field + " must not be null");
        String v = value.trim().toLowerCase();
        if (v.isEmpty()) throw new IllegalArgumentException(field + " must not be blank");
        return v;
    }
}
