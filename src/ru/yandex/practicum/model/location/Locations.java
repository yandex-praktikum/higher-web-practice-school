package ru.yandex.practicum.model.location;

/**
 * Перечисление типов локаций в Волшебной школе.
 * Используется для идентификации различных помещений школы.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public enum Locations {
    /** Школа (общее здание) */
    SCHOOL,

    /** Учительская (общий кабинет учителей) */
    ROOM,

    /** Учебный класс */
    CLASS,

    /** Кабинет директора */
    CABIN
}