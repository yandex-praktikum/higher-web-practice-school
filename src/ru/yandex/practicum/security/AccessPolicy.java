package ru.yandex.practicum.security;

import java.util.*;

/**
 * Evaluates conditional permissions ("...?") using a context object.
 *
 * Idea:
 *  - If a permission is unconditional -> it should be accepted without calling this policy.
 *  - If a permission is conditional -> SecureStateImpl calls {@link #isAllowed(String, String, Permission, PolicyContext)}.
 *
 * This class is intentionally generic: it does not know your domain model yet.
 * You can pass any attributes (presence, current area, relationships, etc.) via {@link PolicyContext}.
 */
public class AccessPolicy {

    /**
     * Functional interface for any condition needed for a conditional permission.
     */
    @FunctionalInterface
    public interface Condition {
        boolean test(PolicyContext ctx);
    }

    /**
     * Context passed to conditions. Store everything needed for checks here.
     */
    public static final class PolicyContext {
        private final String user;              // login or id of current user
        private final String role;              // role name (e.g. "PARENT")
        private final Permission permission;    // permission being checked
        private final List<String> arguments;   // original action arguments
        private final Map<String, Object> attributes; // arbitrary state snapshot

        public PolicyContext(String user,
                             String role,
                             Permission permission,
                             String[] arguments,
                             Map<String, Object> attributes) {
            this.user = normalize(user);
            this.role = normalize(role);
            this.permission = Objects.requireNonNull(permission, "permission");
            this.arguments = arguments == null ? List.of() : List.of(arguments);
            this.attributes = attributes == null ? new HashMap<>() : new HashMap<>(attributes);
        }

        public String getUser() {
            return user;
        }

        public String getRole() {
            return role;
        }

        public Permission getPermission() {
            return permission;
        }

        public List<String> getArguments() {
            return arguments;
        }

        /**
         * Arbitrary values that conditions may need (presence, relations, current area...).
         */
        public Map<String, Object> getAttributes() {
            return attributes;
        }

        public Optional<Object> getAttr(String key) {
            return Optional.ofNullable(attributes.get(key));
        }

        public boolean getBooleanAttr(String key) {
            Object v = attributes.get(key);
            if (v instanceof Boolean) return (Boolean) v;
            if (v instanceof String) return Boolean.parseBoolean((String) v);
            return false;
        }

        public String getStringAttr(String key) {
            Object v = attributes.get(key);
            return v == null ? null : String.valueOf(v);
        }

        private static String normalize(String s) {
            return s == null ? "" : s.trim().toLowerCase();
        }
    }

    private static final class PolicyKey {
        private final String role;
        private final String action;
        private final String resource; // may be null

        private PolicyKey(String role, Permission p) {
            this.role = normalize(role);
            this.action = p.getAction();
            this.resource = p.getResource();
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof PolicyKey)) return false;
            PolicyKey policyKey = (PolicyKey) o;
            return role.equals(policyKey.role)
                    && action.equals(policyKey.action)
                    && Objects.equals(resource, policyKey.resource);
        }

        @Override
        public int hashCode() {
            return Objects.hash(role, action, resource);
        }

        @Override
        public String toString() {
            return role + ":" + action + (resource == null ? "" : ":" + resource);
        }

        private static String normalize(String s) {
            return s == null ? "" : s.trim().toLowerCase();
        }
    }

    /**
     * Map: (role + permission) -> list of conditions that must ALL pass.
     */
    private final Map<PolicyKey, List<Condition>> rules = new HashMap<>();

    /**
     * Register a condition for a specific (role, permission).
     * All registered conditions for the same key are combined with logical AND.
     */
    public void register(String role, Permission permission, Condition condition) {
        Objects.requireNonNull(permission, "permission");
        Objects.requireNonNull(condition, "condition");
        PolicyKey key = new PolicyKey(role, permission);
        rules.computeIfAbsent(key, k -> new ArrayList<>()).add(condition);
    }

    /**
     * Evaluate conditional permission.
     *
     * @return true if:
     *  - there are no rules registered for (role, permission) AND you want "conditional == allowed by default"
     *    (by default in this implementation: FALSE for safety)
     *  - OR all registered conditions return true.
     */
    public boolean isAllowed(String user, String role, Permission permission, PolicyContext ctx) {
        Objects.requireNonNull(permission, "permission");
        Objects.requireNonNull(ctx, "ctx");

        if (!permission.isConditional()) {
            // Unconditional should be accepted before calling this policy.
            return true;
        }

        PolicyKey key = new PolicyKey(role, permission);
        List<Condition> conditions = rules.get(key);

        // Security-first default: if it's marked conditional, but no rules exist -> deny.
        if (conditions == null || conditions.isEmpty()) {
            return false;
        }

        for (Condition c : conditions) {
            if (!c.test(ctx)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Convenience overload: builds context from arguments + attributes.
     */
    public boolean isAllowed(String user,
                             String role,
                             Permission permission,
                             String[] arguments,
                             Map<String, Object> attributes) {
        PolicyContext ctx = new PolicyContext(user, role, permission, arguments, attributes);
        return isAllowed(user, role, permission, ctx);
    }

    /**
     * Useful for debugging / printing which rules exist.
     */
    public Map<String, List<Condition>> describeRules() {
        Map<String, List<Condition>> out = new LinkedHashMap<>();
        for (Map.Entry<PolicyKey, List<Condition>> e : rules.entrySet()) {
            out.put(e.getKey().toString(), List.copyOf(e.getValue()));
        }
        return out;
    }

    private static String normalize(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }

    // ----------------------------------------------------------------------
    // Optional helper conditions (can be used when wiring rules in SecureStateImpl)
    // ----------------------------------------------------------------------

    /**
     * Condition helper: expects boolean attribute {@code teacherPresent} to be true.
     */
    public static Condition teacherPresent() {
        return ctx -> ctx.getBooleanAttr("teacherPresent");
    }

    /**
     * Condition helper: allows access only to "own child" journal.
     * Requires:
     *  - attribute "childOfParent" as Map<String parentLogin, String childLogin>
     *  - attribute "requestedStudent" as String (whose marks are being requested)
     */
    @SuppressWarnings("unchecked")
    public static Condition onlyOwnChild() {
        return ctx -> {
            Object mapObj = ctx.getAttributes().get("childOfParent");
            if (!(mapObj instanceof Map)) return false;
            Map<String, String> childOfParent = (Map<String, String>) mapObj;

            String requested = ctx.getStringAttr("requestedStudent");
            if (requested == null || requested.isBlank()) return false;

            String myChild = childOfParent.get(ctx.getUser());
            return myChild != null && myChild.equalsIgnoreCase(requested);
        };
    }
}
