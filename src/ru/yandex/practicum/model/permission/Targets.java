package ru.yandex.practicum.model.permission;

/**
 * Перечисление целей, к которым применяются действия.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public enum Targets {
    /** Школа */
    SCHOOL,

    /** Учительская */
    ROOM,

    /** Учебный класс */
    CLASS,

    /** Кабинет директора */
    CABIN,

    /** Журнал оценок */
    JOURNAL
}