package ru.yandex.practicum.model.permission;

import ru.yandex.practicum.model.condition.Condition;

import java.util.List;

/**
 * Разрешение на вход в кабинет директора.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class EnterCabin extends AbstractPermission {

    /**
     * Создает разрешение на вход в кабинет директора.
     *
     * @param conditions список условий для входа
     */
    public EnterCabin(List<Condition> conditions) {
        super(Actions.ENTER, Targets.CABIN, conditions);
    }
}