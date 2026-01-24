package ru.yandex.practicum.model.permission;

import ru.yandex.practicum.model.condition.Condition;

import java.util.List;

/**
 * Разрешение на вход в школу.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class EnterSchool extends AbstractPermission {

    /**
     * Создает разрешение на вход в школу.
     *
     * @param conditions список условий для входа
     */
    public EnterSchool(List<Condition> conditions) {
        super(Actions.ENTER, Targets.SCHOOL, conditions);
    }
}