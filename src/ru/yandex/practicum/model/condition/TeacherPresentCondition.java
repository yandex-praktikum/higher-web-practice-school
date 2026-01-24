package ru.yandex.practicum.model.condition;

import ru.yandex.practicum.model.location.Location;
import ru.yandex.practicum.model.user.UserInterface;

/**
 * Условие, требующее присутствия учителя в классе.
 * Используется для контроля доступа учеников в учебные помещения.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class TeacherPresentCondition extends AbstractCondition {

    /**
     * Создает условие "Учитель должен присутствовать".
     */
    public TeacherPresentCondition() {
        super("TEACHER_PRESENT", "Требуется присутствие учителя в классе");
    }

    @Override
    protected boolean doCheck(UserInterface user, Object... context) {
        if (context.length > 0 && context[0] instanceof Location location) {
            return location.isTeacherPresent();
        }
        return false;
    }
}