package ru.yandex.practicum.model.location;

import ru.yandex.practicum.model.user.UserInterface;

import java.util.Set;

/**
 * Интерфейс для представления локаций в школе.
 * Определяет поведение всех помещений школы.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public interface Location {

    /**
     * Возвращает тип локации.
     *
     * @return тип локации из перечисления Locations
     */
    Locations getLocation();

    /**
     * Возвращает множество пользователей, находящихся в локации.
     *
     * @return текущие посетители локации
     */
    Set<UserInterface> getCurrentUsers();

    /**
     * Проверяет, может ли пользователь войти в локацию.
     *
     * @param user пользователь, пытающийся войти
     * @return true если вход разрешен, false в противном случае
     */
    boolean canUserEnter(UserInterface user);

    /**
     * Добавляет пользователя в локацию.
     *
     * @param user пользователь, входящий в локацию
     */
    void userEnters(UserInterface user);

    /**
     * Удаляет пользователя из локации.
     *
     * @param user пользователь, покидающий локацию
     */
    void userLeaves(UserInterface user);

    /**
     * Проверяет, присутствует ли учитель в локации.
     *
     * @return true если учитель присутствует, false в противном случае
     */
    boolean isTeacherPresent();

    /**
     * Проверяет, присутствует ли директор в локации.
     *
     * @return true если директор присутствует, false в противном случае
     */
    boolean isDirectorPresent();
}