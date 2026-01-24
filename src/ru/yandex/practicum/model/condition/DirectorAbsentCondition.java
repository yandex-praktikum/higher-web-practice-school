package ru.yandex.practicum.model.condition;

import ru.yandex.practicum.model.location.Location;
import ru.yandex.practicum.model.user.UserInterface;

/**
 * Условие, требующее отсутствия директора в кабинете.
 * Используется для контроля доступа учителей в кабинет директора.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class DirectorAbsentCondition extends AbstractCondition {

    /**
     * Создает условие "Директор должен отсутствовать".
     */
    public DirectorAbsentCondition() {
        super("DIRECTOR_ABSENT", "Директор должен отсутствовать в кабинете");
    }

    @Override
    protected boolean doCheck(UserInterface user, Object... context) {
        if (context.length > 0 && context[0] instanceof Location location) {
            return !location.isDirectorPresent();
        }
        return false;
    }
}