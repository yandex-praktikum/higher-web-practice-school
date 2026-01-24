package ru.yandex.practicum.model.journal;

import ru.yandex.practicum.model.user.UserInterface;

import java.util.List;
import java.util.Map;

/**
 * Интерфейс для работы с журналом оценок.
 * Определяет контракт для хранения и управления оценками учащихся.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public interface JournalInterface {

    /**
     * Получает оценки указанного студента.
     *
     * @param student студент, чьи оценки нужно получить
     * @return карта с именем студента и списком его оценок
     */
    Map<String, List<Integer>> getGrades(UserInterface student);

    /**
     * Проверяет, может ли пользователь просматривать оценки указанного студента.
     *
     * @param user пользователь, запрашивающий доступ
     * @param targetStudent студент, чьи оценки запрашиваются
     * @return true если доступ разрешен, false в противном случае
     */
    boolean canUserView(UserInterface user, UserInterface targetStudent);

    /**
     * Проверяет, может ли пользователь редактировать журнал.
     *
     * @param user пользователь, запрашивающий доступ
     * @return true если редактирование разрешено, false в противном случае
     */
    boolean canUserEdit(UserInterface user);

    /**
     * Добавляет оценку студенту.
     *
     * @param teacher учитель, выставляющий оценку
     * @param student студент, получающий оценку
     * @param grade оценка (от 1 до 5)
     * @throws SecurityException если учитель не имеет права редактировать журнал
     */
    void addGrade(UserInterface teacher, UserInterface student, int grade);
}