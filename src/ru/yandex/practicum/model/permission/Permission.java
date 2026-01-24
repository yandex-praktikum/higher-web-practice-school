package ru.yandex.practicum.model.permission;

import ru.yandex.practicum.model.condition.Condition;

import java.util.List;

/**
 * Интерфейс для представления разрешений в системе авторизации.
 * Определяет действие, цель и условия для выполнения действия.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public interface Permission {

    /**
     * Возвращает цель, к которой применяется разрешение.
     *
     * @return цель разрешения
     */
    Targets getTarget();

    /**
     * Возвращает действие, которое разрешено.
     *
     * @return действие разрешения
     */
    Actions getAction();

    /**
     * Возвращает список условий, которые должны быть выполнены.
     *
     * @return список условий
     */
    List<Condition> getConditions();

    /**
     * Проверяет, является ли разрешение условным.
     *
     * @return true если есть условия, false если разрешение безусловное
     */
    boolean isConditional();
}