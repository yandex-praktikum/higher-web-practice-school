package ru.yandex.practicum.model.user;

import ru.yandex.practicum.model.location.Location;
import ru.yandex.practicum.model.role.Role;

import java.util.List;

/**
 * Интерфейс для представления пользователей системы.
 * Определяет основные характеристики и поведение пользователя.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public interface UserInterface {

    /**
     * Возвращает логин пользователя.
     *
     * @return логин пользователя
     */
    String getLogin();

    /**
     * Возвращает имя пользователя.
     *
     * @return имя пользователя
     */
    String getName();

    /**
     * Возвращает иконку пользователя.
     *
     * @return строковое представление иконки
     */
    String getIcon();

    /**
     * Возвращает роль пользователя.
     *
     * @return роль пользователя
     */
    Role getRole();

    /**
     * Возвращает текущую локацию пользователя.
     *
     * @return локация, в которой находится пользователь
     */
    Location getCurrentLocation();

    /**
     * Возвращает список имен детей пользователя.
     * Актуально только для роли PARENT.
     *
     * @return список имен детей
     */
    List<String> getChildrenNames();

    /**
     * Устанавливает текущую локацию пользователя.
     *
     * @param location новая локация пользователя
     */
    void setCurrentLocation(Location location);

    /**
     * Проверяет пароль пользователя.
     *
     * @param password пароль для проверки
     * @return true если пароль верный, false в противном случае
     */
    boolean checkPassword(String password);
}