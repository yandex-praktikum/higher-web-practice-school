package ru.yandex.practicum.model.condition;

import ru.yandex.practicum.model.user.UserInterface;

/**
 * Абстрактный базовый класс для всех условий.
 * Реализует общую логику хранения кода и описания условия.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public abstract class AbstractCondition implements Condition {
    protected final String conditionCode;
    protected final String description;

    /**
     * Создает новое условие с указанным кодом и описанием.
     *
     * @param conditionCode уникальный код условия
     * @param description описание условия
     */
    protected AbstractCondition(String conditionCode, String description) {
        this.conditionCode = conditionCode;
        this.description = description;
    }

    @Override
    public String getConditionCode() {
        return conditionCode;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public boolean check(UserInterface user, Object... context) {
        return doCheck(user, context);
    }

    /**
     * Абстрактный метод для реализации конкретной логики проверки условия.
     *
     * @param user пользователь, для которого проверяется условие
     * @param context дополнительные параметры контекста
     * @return true если условие выполнено, false в противном случае
     */
    protected abstract boolean doCheck(UserInterface user, Object... context);
}