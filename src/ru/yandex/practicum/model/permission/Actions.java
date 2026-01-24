package ru.yandex.practicum.model.permission;

/**
 * Перечисление возможных действий в системе.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public enum Actions {
    /** Войти в помещение */
    ENTER,

    /** Покинуть помещение */
    LEAVE,

    /** Просмотреть данные */
    WATCH,

    /** Редактировать данные */
    EDIT
}