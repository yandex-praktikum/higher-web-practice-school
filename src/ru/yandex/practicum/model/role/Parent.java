package ru.yandex.practicum.model.role;

import ru.yandex.practicum.model.condition.OwnChildOnlyCondition;
import ru.yandex.practicum.model.permission.*;

import java.util.List;
import java.util.Set;

/**
 * Роль родителя (Кенга).
 * Может входить в школу.
 * Может просматривать журнал только своего ребенка.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class Parent extends AbstractRole {
    private static final Set<Permission> PARENT_PERMISSIONS = Set.of(
            new EnterSchool(List.of()),
            new WatchJournal(List.of(new OwnChildOnlyCondition()))
    );

    /**
     * Создает роль родителя.
     */
    public Parent() {
        super(Roles.PARENT, PARENT_PERMISSIONS);
    }
}