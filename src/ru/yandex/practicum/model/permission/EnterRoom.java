package ru.yandex.practicum.model.permission;

import ru.yandex.practicum.model.condition.Condition;

import java.util.List;

/**
 * Разрешение на вход в учительскую.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class EnterRoom extends AbstractPermission {

    /**
     * Создает разрешение на вход в учительскую.
     *
     * @param conditions список условий для входа
     */
    public EnterRoom(List<Condition> conditions) {
        super(Actions.ENTER, Targets.ROOM, conditions);
    }
}