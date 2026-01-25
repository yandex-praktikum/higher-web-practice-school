package ru.yandex.practicum.security;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AccessPolicyTest {

    @Test
    void conditionalPermissionWithoutRuleIsDeniedByDefault() {
        AccessPolicy policy = new AccessPolicy();
        Permission p = new Permission("watch", "journal", true);

        boolean allowed = policy.isAllowed("u", "PARENT", p, new String[]{"journal"}, Map.of());
        assertFalse(allowed);
    }

    @Test
    void singleConditionAllowsWhenTrue() {
        AccessPolicy policy = new AccessPolicy();
        Permission p = new Permission("enter", "cabin", true);
        policy.register("TEACHER", p, ctx -> true);

        boolean allowed = policy.isAllowed("piglet", "TEACHER", p, new String[]{"cabin"}, Map.of());
        assertTrue(allowed);
    }

    @Test
    void multipleConditionsAreAnded() {
        AccessPolicy policy = new AccessPolicy();
        Permission p = new Permission("watch", "journal", true);
        policy.register("PARENT", p, ctx -> true);
        policy.register("PARENT", p, ctx -> false);

        boolean allowed = policy.isAllowed("kanga", "PARENT", p, new String[]{"journal"}, Map.of());
        assertFalse(allowed);
    }

    @Test
    void teacherPresentHelperReadsBooleanAttribute() {
        AccessPolicy policy = new AccessPolicy();
        Permission p = new Permission("watch", "journal", true);
        policy.register("PARENT", p, AccessPolicy.teacherPresent());

        assertFalse(policy.isAllowed("kanga", "PARENT", p, new String[]{"journal"}, Map.of("teacherPresent", false)));
        assertTrue(policy.isAllowed("kanga", "PARENT", p, new String[]{"journal"}, Map.of("teacherPresent", true)));
    }

    @Test
    void onlyOwnChildHelperValidatesRequestedStudent() {
        AccessPolicy policy = new AccessPolicy();
        Permission p = new Permission("watch", "journal", true);
        policy.register("PARENT", p, AccessPolicy.onlyOwnChild());

        Map<String, String> childMap = Map.of("kanga", "roo");
        Map<String, Object> attrs = new HashMap<>();
        attrs.put("childOfParent", childMap);
        attrs.put("requestedStudent", "roo");

        assertTrue(policy.isAllowed("kanga", "PARENT", p, new String[]{"journal"}, attrs));

        attrs.put("requestedStudent", "piglet");
        assertFalse(policy.isAllowed("kanga", "PARENT", p, new String[]{"journal"}, attrs));
    }
}
