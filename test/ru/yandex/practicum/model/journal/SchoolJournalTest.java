package ru.yandex.practicum.model.journal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.role.*;
import ru.yandex.practicum.model.user.User;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для школьного журнала оценок.
 */
class SchoolJournalTest {
    private SchoolJournal journal;
    private User teacher;
    private User student;
    private User parent;
    private User admin;
    private User chief;
    private User guard;

    @BeforeEach
    void setUp() {
        journal = new SchoolJournal();
        teacher = User.createUser("piglet", "Пятачок", "", "pass", new Teacher(), null);
        student = User.createUser("roo", "Крошка Ру", "", "pass", new Student(), null);
        parent = User.createUser("kanga", "Кенга", "", "pass", new Parent(), null,
                List.of("Крошка Ру"));
        admin = User.createUser("robin", "Кристофер Робин", "", "pass", new Admin(), null);
        chief = User.createUser("owl", "Сова", "", "pass", new Chief(), null);
        guard = User.createUser("pooh", "Винни Пух", "", "pass", new Guard(), null);
    }

    @Test
    void teacherShouldBeAbleToEditJournal() {
        assertTrue(journal.canUserEdit(teacher));
    }

    @Test
    void adminShouldBeAbleToEditJournal() {
        assertTrue(journal.canUserEdit(admin));
    }

    @Test
    void parentShouldNotBeAbleToEditJournal() {
        assertFalse(journal.canUserEdit(parent));
    }

    @Test
    void studentShouldNotBeAbleToEditJournal() {
        assertFalse(journal.canUserEdit(student));
    }

    @Test
    void guardShouldNotBeAbleToEditJournal() {
        assertFalse(journal.canUserEdit(guard));
    }

    @Test
    void teacherShouldBeAbleToViewAnyStudent() {
        assertTrue(journal.canUserView(teacher, student));
    }

    @Test
    void adminShouldBeAbleToViewAnyStudent() {
        assertTrue(journal.canUserView(admin, student));
    }

    @Test
    void chiefShouldBeAbleToViewAnyStudent() {
        assertTrue(journal.canUserView(chief, student));
    }

    @Test
    void parentShouldOnlyViewOwnChild() {
        User otherStudent = User.createUser("other", "Другой", "", "pass", new Student(), null);
        assertTrue(journal.canUserView(parent, student));
        assertFalse(journal.canUserView(parent, otherStudent));
    }

    @Test
    void studentShouldNotBeAbleToViewJournal() {
        assertFalse(journal.canUserView(student, student));
    }

    @Test
    void guardShouldNotBeAbleToViewJournal() {
        assertFalse(journal.canUserView(guard, student));
    }

    @Test
    void shouldAddGradeWhenTeacherEdits() {
        assertDoesNotThrow(() -> journal.addGrade(teacher, student, 5));

        Map<String, List<Integer>> grades = journal.getGrades(student);
        assertEquals(1, grades.get("Крошка Ру").size());
        assertEquals(5, grades.get("Крошка Ру").getFirst());
    }

    @Test
    void shouldThrowSecurityExceptionWhenParentTriesToAddGrade() {
        assertThrows(SecurityException.class,
                () -> journal.addGrade(parent, student, 5));
    }

    @Test
    void shouldAddMultipleGrades() {
        journal.addGrade(teacher, student, 5);
        journal.addGrade(teacher, student, 4);

        Map<String, List<Integer>> grades = journal.getGrades(student);
        assertEquals(2, grades.get("Крошка Ру").size());
        assertTrue(grades.get("Крошка Ру").contains(5));
        assertTrue(grades.get("Крошка Ру").contains(4));
    }

    @Test
    void shouldReturnEmptyMapForUnknownStudent() {
        User unknown = User.createUser("unknown", "Неизвестный", "", "pass", new Student(), null);
        Map<String, List<Integer>> grades = journal.getGrades(unknown);
        assertTrue(grades.isEmpty());
    }
}