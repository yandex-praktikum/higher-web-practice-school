package ru.yandex.practicum.model.role;

import ru.yandex.practicum.model.permission.*;

import java.util.List;
import java.util.Set;

/**
 * Роль директора школы (Сова).
 * Имеет доступ ко всем помещениям и может просматривать журнал.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class Chief extends AbstractRole {
    private static final Set<Permission> CHIEF_PERMISSIONS = Set.of(
            new EnterSchool(List.of()),
            new EnterClass(List.of()),
            new EnterCabin(List.of()),
            new EnterRoom(List.of()),
            new WatchJournal(List.of())
    );

    /**
     * Создает роль директора.
     */
    public Chief() {
        super(Roles.CHIEF, CHIEF_PERMISSIONS);
    }
}