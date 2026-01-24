package ru.yandex.practicum.model.condition;

import ru.yandex.practicum.model.user.UserInterface;

/**
 * Интерфейс для условий проверки разрешений.
 * Определяет контракт для всех условий, которые могут применяться при авторизации.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public interface Condition {

    /**
     * Возвращает уникальный код условия.
     *
     * @return строковый идентификатор условия
     */
    String getConditionCode();

    /**
     * Проверяет выполнение условия для пользователя в заданном контексте.
     *
     * @param user пользователь, для которого проверяется условие
     * @param context дополнительные параметры контекста
     * @return true если условие выполнено, false в противном случае
     */
    boolean check(UserInterface user, Object... context);

    /**
     * Возвращает описание условия.
     *
     * @return человекочитаемое описание условия
     */
    String getDescription();
}