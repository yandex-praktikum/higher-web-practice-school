package ru.yandex.practicum.model.condition;

import ru.yandex.practicum.model.user.UserInterface;

/**
 * Условие, ограничивающее доступ только к данным собственного ребенка.
 * Используется для родителей при просмотре журнала оценок.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class OwnChildOnlyCondition extends AbstractCondition {

    /**
     * Создает условие "Только собственный ребенок".
     */
    public OwnChildOnlyCondition() {
        super("OWN_CHILD_ONLY", "Доступ разрешен только к данным собственного ребенка");
    }

    @Override
    protected boolean doCheck(UserInterface user, Object... context) {
        if (context.length > 0 && context[0] instanceof UserInterface targetStudent) {
            return user.getChildrenNames().contains(targetStudent.getName());
        }
        return false;
    }
}