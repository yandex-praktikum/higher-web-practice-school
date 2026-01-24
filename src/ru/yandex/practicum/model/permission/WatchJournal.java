package ru.yandex.practicum.model.permission;

import ru.yandex.practicum.model.condition.Condition;

import java.util.List;

/**
 * Разрешение на просмотр журнала оценок.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class WatchJournal extends AbstractPermission {

    /**
     * Создает разрешение на просмотр журнала оценок.
     *
     * @param conditions список условий для просмотра
     */
    public WatchJournal(List<Condition> conditions) {
        super(Actions.WATCH, Targets.JOURNAL, conditions);
    }
}