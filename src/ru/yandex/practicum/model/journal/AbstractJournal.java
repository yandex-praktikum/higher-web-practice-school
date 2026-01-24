package ru.yandex.practicum.model.journal;

import ru.yandex.practicum.model.user.UserInterface;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

/**
 * Абстрактный базовый класс для журнала оценок.
 * Реализует общую логику хранения оценок и базовые проверки доступа.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public abstract class AbstractJournal implements JournalInterface {
    protected final Map<String, List<Integer>> journal = new HashMap<>();

    @Override
    public Map<String, List<Integer>> getGrades(UserInterface student) {
        String studentName = student.getName();
        List<Integer> grades = journal.get(studentName);
        if (grades != null) {
            return Map.of(studentName, List.copyOf(grades));
        } else {
            return Map.of();
        }
    }

    @Override
    public boolean canUserView(UserInterface user, UserInterface targetStudent) {
        return false;
    }

    @Override
    public boolean canUserEdit(UserInterface user) {
        return false;
    }

    @Override
    public void addGrade(UserInterface teacher, UserInterface student, int grade) {
        if (!canUserEdit(teacher)) {
            throw new SecurityException("Пользователь " + teacher.getName() +
                    " не может редактировать журнал.");
        }
        String studentName = student.getName();
        journal.putIfAbsent(studentName, new ArrayList<>());
        journal.get(studentName).add(grade);
    }

    @Override
    public String toString() {
        return journal.toString();
    }
}