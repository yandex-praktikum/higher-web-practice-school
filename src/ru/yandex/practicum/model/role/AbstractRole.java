package ru.yandex.practicum.model.role;

import ru.yandex.practicum.model.permission.Permission;

import java.util.HashSet;
import java.util.Set;

/**
 * Абстрактный базовый класс для всех ролей.
 * Реализует общую логику хранения и проверки разрешений.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public abstract class AbstractRole implements Role {
    protected Roles role;
    protected Set<Permission> permissions;

    /**
     * Создает новую роль.
     *
     * @param role тип роли
     * @param permissions набор разрешений роли
     */
    public AbstractRole(Roles role, Set<Permission> permissions) {
        this.role = role;
        this.permissions = permissions != null ? permissions : new HashSet<>();
    }

    @Override
    public Roles getRole() {
        return role;
    }

    @Override
    public Set<Permission> getPermissions() {
        return permissions;
    }

    @Override
    public boolean hasPermission(Permission permission) {
        return permissions.contains(permission);
    }
}