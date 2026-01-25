package ru.yandex.practicum.security;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Permissions of a single role, split into unconditional and conditional.
 */
public final class PermissionSet {

    private final String role;
    private final Set<Permission> unconditional = new LinkedHashSet<>();
    private final Set<Permission> conditional = new LinkedHashSet<>();

    public PermissionSet(String role) {
        this.role = normalize(role);
        if (this.role.isEmpty()) {
            throw new IllegalArgumentException("role must not be blank");
        }
    }

    public String getRole() {
        return role;
    }

    public void add(Permission permission) {
        Objects.requireNonNull(permission, "permission");
        if (permission.isConditional()) {
            conditional.add(permission);
        } else {
            unconditional.add(permission);
        }
    }

    public Set<Permission> getUnconditional() {
        return Collections.unmodifiableSet(unconditional);
    }

    public Set<Permission> getConditional() {
        return Collections.unmodifiableSet(conditional);
    }

    /**
     * True if role has an unconditional permission matching (action, resource).
     */
    public boolean hasUnconditional(String action, String resource) {
        return unconditional.stream().anyMatch(p -> p.matches(action, resource));
    }

    /**
     * True if role has a conditional permission matching (action, resource).
     */
    public boolean hasConditional(String action, String resource) {
        return conditional.stream().anyMatch(p -> p.matches(action, resource));
    }

    /**
     * Finds any unconditional permission matching (action, resource).
     */
    public Optional<Permission> findUnconditional(String action, String resource) {
        return unconditional.stream().filter(p -> p.matches(action, resource)).findFirst();
    }

    /**
     * Finds any conditional permission matching (action, resource).
     */
    public Optional<Permission> findConditional(String action, String resource) {
        return conditional.stream().filter(p -> p.matches(action, resource)).findFirst();
    }

    /**
     * Convenience: check any (unconditional first, then conditional).
     */
    public boolean hasAny(String action, String resource) {
        return hasUnconditional(action, resource) || hasConditional(action, resource);
    }

    @Override
    public String toString() {
        return "PermissionSet{" +
                "role='" + role + '\'' +
                ", unconditional=" + unconditional +
                ", conditional=" + conditional +
                '}';
    }

    private static String normalize(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }
}
