package ru.yandex.practicum;

import java.util.List;

/**
 * Интерфейс для управления состоянием безопасности школы.
 * Определяет контракт для работы с системой авторизации и управления доступом.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public interface SecureState {

    /**
     * Возвращает список зон и их текущих посетителей.
     *
     * @return список объектов, представляющих зоны и посетителей
     */
    List<Object> getAreaList();

    /**
     * Возвращает историю действий в системе.
     *
     * @return список событий в хронологическом порядке
     */
    List<Object> getActionHistory();

    /**
     * Выполняет действие от имени пользователя.
     *
     * @param action действие для выполнения
     * @param arguments аргументы действия
     * @return результат выполнения действия
     */
    String doAction(String action, String ...arguments);
}