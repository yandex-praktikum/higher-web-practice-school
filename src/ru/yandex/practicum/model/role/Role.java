package ru.yandex.practicum.model.role;

import ru.yandex.practicum.model.permission.Permission;

import java.util.Set;

/**
 * Интерфейс для представления ролей пользователей.
 * Определяет набор разрешений, доступных для роли.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public interface Role {

    /**
     * Возвращает тип роли.
     *
     * @return тип роли из перечисления Roles
     */
    Roles getRole();

    /**
     * Возвращает набор разрешений роли.
     *
     * @return множество разрешений
     */
    Set<Permission> getPermissions();

    /**
     * Проверяет, имеет ли роль указанное разрешение.
     *
     * @param permission разрешение для проверки
     * @return true если разрешение доступно, false в противном случае
     */
    boolean hasPermission(Permission permission);
}