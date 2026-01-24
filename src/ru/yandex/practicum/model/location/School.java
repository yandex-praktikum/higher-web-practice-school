package ru.yandex.practicum.model.location;

import ru.yandex.practicum.model.user.UserInterface;

/**
 * Класс, представляющий школу в целом.
 * Все пользователи могут войти в школу.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class School extends AbstractLocation {

    /**
     * Создает школу.
     */
    public School() {
        super(Locations.SCHOOL);
    }

    @Override
    public boolean canUserEnter(UserInterface user) {
        return true;
    }
}