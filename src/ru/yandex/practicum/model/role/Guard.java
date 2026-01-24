package ru.yandex.practicum.model.role;

import ru.yandex.practicum.model.permission.*;

import java.util.List;
import java.util.Set;

/**
 * Роль охранника (Винни Пух).
 * Может входить только в школу.
 * Не имеет доступа к кабинетам и журналу.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class Guard extends AbstractRole {
    private static final Set<Permission> GUARD_PERMISSIONS = Set.of(
            new EnterSchool(List.of())
    );

    /**
     * Создает роль охранника.
     */
    public Guard() {
        super(Roles.GUARD, GUARD_PERMISSIONS);
    }
}