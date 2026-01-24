package ru.yandex.practicum.model.permission;

import ru.yandex.practicum.model.condition.Condition;

import java.util.List;

/**
 * Разрешение на вход в учебный класс.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class EnterClass extends AbstractPermission {

    /**
     * Создает разрешение на вход в учебный класс.
     *
     * @param conditions список условий для входа
     */
    public EnterClass(List<Condition> conditions) {
        super(Actions.ENTER, Targets.CLASS, conditions);
    }
}