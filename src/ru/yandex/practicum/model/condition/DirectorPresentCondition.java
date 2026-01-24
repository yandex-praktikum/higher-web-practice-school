package ru.yandex.practicum.model.condition;

import ru.yandex.practicum.model.location.Location;
import ru.yandex.practicum.model.user.UserInterface;

/**
 * Условие, требующее присутствия директора в кабинете.
 * Используется для особых случаев доступа, когда требуется личное присутствие директора.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class DirectorPresentCondition extends AbstractCondition {

    /**
     * Создает условие "Директор должен присутствовать".
     */
    public DirectorPresentCondition() {
        super("DIRECTOR_PRESENT", "Требуется присутствие директора в кабинете");
    }

    @Override
    protected boolean doCheck(UserInterface user, Object... context) {
        if (context.length > 0 && context[0] instanceof Location location) {
            return location.isDirectorPresent();
        }
        return false;
    }
}