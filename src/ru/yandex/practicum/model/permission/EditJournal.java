package ru.yandex.practicum.model.permission;

import ru.yandex.practicum.model.condition.Condition;

import java.util.List;

/**
 * Разрешение на редактирование журнала оценок.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class EditJournal extends AbstractPermission {

    /**
     * Создает разрешение на редактирование журнала оценок.
     *
     * @param conditions список условий для редактирования
     */
    public EditJournal(List<Condition> conditions) {
        super(Actions.EDIT, Targets.JOURNAL, conditions);
    }
}