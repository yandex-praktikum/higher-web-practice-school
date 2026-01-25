package ru.yandex.practicum.security;

import java.util.Objects;

/**
 * Parses entries from SecureDatabase.ROLE_ACTIONS.
 *
 * Grammar (simplified):
 *   token         := action ( ":" resource )? ("?")?
 *   action        := non-empty string
 *   resource      := non-empty string
 *
 * Examples:
 *   "enter"           -> Permission("enter", null, false)
 *   "leave:school"    -> Permission("leave", "school", false)
 *   "watch:journal?"  -> Permission("watch", "journal", true)
 */
public final class PermissionParser {

    public Permission parse(String token) {
        Objects.requireNonNull(token, "token");
        String t = token.trim();
        if (t.isEmpty()) {
            throw new IllegalArgumentException("token must not be blank");
        }

        boolean conditional = false;
        if (t.endsWith("?")) {
            conditional = true;
            t = t.substring(0, t.length() - 1).trim();
        }

        String action;
        String resource = null;

        int colon = t.indexOf(':');
        if (colon < 0) {
            action = t;
        } else {
            action = t.substring(0, colon).trim();
            resource = t.substring(colon + 1).trim();
            if (resource.isEmpty()) {
                throw new IllegalArgumentException("resource must not be blank in token: " + token);
            }
        }

        if (action.isEmpty()) {
            throw new IllegalArgumentException("action must not be blank in token: " + token);
        }

        return new Permission(action, resource, conditional);
    }
}
