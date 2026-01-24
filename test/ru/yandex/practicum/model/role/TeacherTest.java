package ru.yandex.practicum.model.role;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.condition.DirectorAbsentCondition;
import ru.yandex.practicum.model.permission.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для роли учителя.
 */
class TeacherTest {

    @Test
    void teacherShouldHaveEnterSchoolPermission() {
        Teacher teacher = new Teacher();
        assertTrue(teacher.hasPermission(new EnterSchool(List.of())));
    }

    @Test
    void teacherShouldHaveEnterClassPermission() {
        Teacher teacher = new Teacher();
        assertTrue(teacher.hasPermission(new EnterClass(List.of())));
    }

    @Test
    void teacherShouldHaveConditionalEnterCabinPermission() {
        Teacher teacher = new Teacher();
        // Учитель имеет разрешение EnterCabin с условием DirectorAbsentCondition
        assertTrue(teacher.hasPermission(new EnterCabin(List.of(new DirectorAbsentCondition()))));
    }

    @Test
    void teacherShouldHaveWatchJournalPermission() {
        Teacher teacher = new Teacher();
        assertTrue(teacher.hasPermission(new WatchJournal(List.of())));
    }

    @Test
    void teacherShouldHaveEditJournalPermission() {
        Teacher teacher = new Teacher();
        assertTrue(teacher.hasPermission(new EditJournal(List.of())));
    }

    @Test
    void teacherHasEnterCabinPermissionWithCondition() {
        Teacher teacher = new Teacher();
        // Проверяем, что разрешение действительно есть и содержит условие
        assertTrue(teacher.hasPermission(new EnterCabin(List.of(new DirectorAbsentCondition()))));
    }

    @Test
    void teacherCabinPermissionShouldBeConditional() {
        Teacher teacher = new Teacher();
        // Находим реальное разрешение EnterCabin у учителя
        Permission teacherCabinPermission = teacher.getPermissions().stream()
                .filter(p -> p.getAction() == Actions.ENTER && p.getTarget() == Targets.CABIN)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Учитель должен иметь разрешение EnterCabin"));

        // Проверяем, что оно условное
        assertTrue(teacherCabinPermission.isConditional(),
                "Разрешение учителя на вход в кабинет должно быть условным");

        // Проверяем, что содержит правильное условие
        assertEquals(1, teacherCabinPermission.getConditions().size(),
                "Должно быть одно условие");

        assertInstanceOf(DirectorAbsentCondition.class, teacherCabinPermission.getConditions().getFirst(),
                "Условие должно быть DirectorAbsentCondition");
    }

    @Test
    void teacherShouldHaveEnterRoomPermission() {
        Teacher teacher = new Teacher();
        // Учитель должен иметь доступ в учительскую
        assertTrue(teacher.hasPermission(new EnterRoom(List.of())));
    }
}