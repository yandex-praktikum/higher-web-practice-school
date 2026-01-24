package ru.yandex.practicum;

import java.util.Map;

/**
 * Конфигурационная база данных пользователей и ролей.
 * Содержит статические данные для инициализации системы.
 *
 * @author YandexPracticum
 * @version 1.0.0 base version
 */
public class SecureDatabase {

    /** Список пользователей системы */
    public static final String[] USERS = {
            "pooh", "piglet", "tigger", "eeyore", "kanga", "roo", "rabbit", "owl", "robin"
    };

    /** Иконки пользователей */
    public static final Map<String, String> USER_ICONS = Map.of(
            "pooh", "🐻",
            "piglet", "🐷",
            "tigger", "🐯",
            "eeyore", "🐴",
            "kanga", "🦘",
            "roo", "🐭",
            "rabbit", "🐰",
            "owl", "🦉",
            "robin", "🧒"
    );

    /** Пароли пользователей */
    public static final String[] PASSWORDS = {
            "1!", "2@",  "3#", "4$", "??", "5%", "6^", "7&", "**"
    };

    /** Доступные роли в системе */
    public static final String[] ROLES = {
            "ADMIN", "CHIEF", "TEACHER", "GUARD", "STUDENT", "PARENT"
    };

    /** Соответствие пользователей и их ролей */
    public static final String[][] USER_ROLES = {
            {"GUARD"},
            {"TEACHER"},
            {"TEACHER"},
            {"TEACHER"},
            {"PARENT"},
            {"STUDENT"},
            {"TEACHER"},
            {"CHIEF"},
            {"ADMIN"}
    };

    /** Доступные действия */
    public static final String[] ACTIONS = {
            "enter", "leave", "watch", "edit"
    };

    /** Зоны доступа */
    public static final String[] AREA = {
            "school", "room", "cabin", "class"
    };

    /** Типы данных */
    public static final String[] DATA = {
            "journal"
    };

    /** Соответствие ролей и разрешенных действий */
    public static final String[][] ROLE_ACTIONS = {
            {"ADMIN", "enter", "leave", "watch", "edit"},
            {"CHIEF", "enter", "leave", "watch"},
            {"TEACHER", "enter:school", "leave", "enter:room", "enter:class", "enter:cabin?", "watch:journal", "edit:journal"},
            {"GUARD", "enter:school", "leave:school"},
            {"STUDENT", "enter:school", "enter:class?", "leave", "watch:journal?"},
            {"PARENT", "enter:school", "leave", "watch:journal?", "enter:cabin?"}
    };
}