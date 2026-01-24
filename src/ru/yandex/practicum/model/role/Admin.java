package ru.yandex.practicum.model.role;

import ru.yandex.practicum.model.permission.*;

import java.util.List;
import java.util.Set;

/**
 * Роль системного администратора (Кристофер Робин).
 * Имеет полный доступ ко всем функциям системы.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class Admin extends AbstractRole {
    private static final Set<Permission> ADMIN_PERMISSIONS = Set.of(
            new EnterSchool(List.of()),
            new EnterClass(List.of()),
            new EnterCabin(List.of()),
            new EnterRoom(List.of()),
            new WatchJournal(List.of()),
            new EditJournal(List.of())
    );

    /**
     * Создает роль администратора.
     */
    public Admin() {
        super(Roles.ADMIN, ADMIN_PERMISSIONS);
    }
}