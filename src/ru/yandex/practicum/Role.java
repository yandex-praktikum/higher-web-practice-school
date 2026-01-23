package ru.yandex.practicum;

public interface Role {
    String getName();
    boolean isAllowed(String action);
}
