package ru.yandex.practicum.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * History entry for one attempted action.
 *
 * This is printed by SecureSchool via getActionHistory().
 */
public final class ActionRecord {

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss");

    private final LocalDateTime timestamp;
    private final String userLogin;
    private final String action;
    private final List<String> arguments;
    private final boolean allowed;
    private final String message;

    public ActionRecord(LocalDateTime timestamp,
            String userLogin,
            String action,
            List<String> arguments,
            boolean allowed,
            String message) {
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp");
        this.userLogin = normalize(userLogin);
        this.action = normalizeRequired(action, "action");
        this.arguments = arguments == null ? List.of() : List.copyOf(arguments);
        this.allowed = allowed;
        this.message = message;
    }

    public static ActionRecord now(String userLogin,
            String action,
            String[] arguments,
            boolean allowed,
            String message) {
        List<String> args = (arguments == null) ? List.of() : Arrays.asList(arguments);
        return new ActionRecord(LocalDateTime.now(), userLogin, action, args, allowed, message);
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getUserLogin() {
        return userLogin;
    }

    public String getAction() {
        return action;
    }

    public List<String> getArguments() {
        return arguments;
    }

    public boolean isAllowed() {
        return allowed;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        String who = (userLogin == null || userLogin.isBlank()) ? "<anon>" : userLogin;
        String args = arguments.isEmpty() ? "" : " " + arguments;
        String status = allowed ? "✅" : "⛔";
        String msg = (message == null || message.isBlank()) ? "" : " — " + message;
        return TS.format(timestamp) + " " + status + " " + who + " -> " + action + args + msg;
    }

    private static String normalize(String s) {
        return s == null ? null : s.trim().toLowerCase();
    }

    private static String normalizeRequired(String s, String field) {
        if (s == null)
            throw new IllegalArgumentException(field + " must not be null");
        String v = s.trim().toLowerCase();
        if (v.isEmpty())
            throw new IllegalArgumentException(field + " must not be blank");
        return v;
    }
}
