package ru.yandex.practicum.model.role;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.condition.TeacherPresentCondition;
import ru.yandex.practicum.model.permission.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для роли ученика.
 */
class StudentTest {

    @Test
    void studentShouldHaveEnterSchoolPermission() {
        Student student = new Student();
        assertTrue(student.hasPermission(new EnterSchool(List.of())));
    }

    @Test
    void studentShouldHaveConditionalEnterClassPermission() {
        Student student = new Student();
        // Ученик имеет разрешение EnterClass с условием TeacherPresentCondition
        assertTrue(student.hasPermission(new EnterClass(List.of(new TeacherPresentCondition()))));
    }

    @Test
    void studentShouldHaveConditionalWatchJournalPermission() {
        Student student = new Student();
        // Ученик имеет разрешение WatchJournal с условием TeacherPresentCondition
        assertTrue(student.hasPermission(new WatchJournal(List.of(new TeacherPresentCondition()))));
    }

    @Test
    void studentShouldNotHaveEnterCabinPermission() {
        Student student = new Student();
        // Ученик не должен иметь разрешения EnterCabin вообще
        assertFalse(student.hasPermission(new EnterCabin(List.of())));
    }

    @Test
    void studentShouldNotHaveEditJournalPermission() {
        Student student = new Student();
        assertFalse(student.hasPermission(new EditJournal(List.of())));
    }

    @Test
    void studentPermissionsShouldBeConditional() {
        Student student = new Student();

        // Проверяем EnterClass разрешение
        Permission enterClassPermission = student.getPermissions().stream()
                .filter(p -> p.getAction() == Actions.ENTER && p.getTarget() == Targets.CLASS)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Ученик должен иметь разрешение EnterClass"));

        assertTrue(enterClassPermission.isConditional(),
                "Разрешение ученика на вход в класс должно быть условным");
        assertEquals(1, enterClassPermission.getConditions().size());
        assertInstanceOf(TeacherPresentCondition.class, enterClassPermission.getConditions().getFirst());

        // Проверяем WatchJournal разрешение
        Permission watchJournalPermission = student.getPermissions().stream()
                .filter(p -> p.getAction() == Actions.WATCH && p.getTarget() == Targets.JOURNAL)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Ученик должен иметь разрешение WatchJournal"));

        assertTrue(watchJournalPermission.isConditional(),
                "Разрешение ученика на просмотр журнала должно быть условным");
        assertEquals(1, watchJournalPermission.getConditions().size());
        assertInstanceOf(TeacherPresentCondition.class, watchJournalPermission.getConditions().getFirst());
    }
}