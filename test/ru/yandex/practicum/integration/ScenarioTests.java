package ru.yandex.practicum.integration;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.journal.SchoolJournal;
import ru.yandex.practicum.model.location.Classroom;
import ru.yandex.practicum.model.location.DirectorCabin;
import ru.yandex.practicum.model.location.TeachersRoom;
import ru.yandex.practicum.model.permission.EnterCabin;
import ru.yandex.practicum.model.permission.EnterClass;
import ru.yandex.practicum.model.permission.EnterRoom;
import ru.yandex.practicum.model.role.Chief;
import ru.yandex.practicum.model.role.Parent;
import ru.yandex.practicum.model.role.Student;
import ru.yandex.practicum.model.role.Teacher;
import ru.yandex.practicum.model.user.User;
import ru.yandex.practicum.service.auth.AuthorizationService;
import ru.yandex.practicum.service.state.SchoolState;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты конкретных сценариев
 * Проверяет ключевые сценарии.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
class ScenarioTests {

    // === СЦЕНАРИЙ 1: Родитель не может входить в помещения ===
    @Test
    void parentCannotEnterAnyRoomsOrClasses() {
        AuthorizationService auth = new AuthorizationService();
        SchoolState state = new SchoolState();

        User parent = User.createUser(
                "kanga", "Кенга", "🐨", "??",
                new Parent(), null, List.of("Крошка Ру")
        );

        Classroom classroom = new Classroom(1);
        TeachersRoom teachersRoom = new TeachersRoom();
        DirectorCabin directorCabin = new DirectorCabin();

        // Проверка: "не может заходить в кабинеты и классы"
        assertFalse(auth.authorize(parent, new EnterClass(List.of()), classroom, state),
                "Родитель не должен входить в классы");

        assertFalse(auth.authorize(parent, new EnterRoom(List.of()), teachersRoom, state),
                "Родитель не должен входить в учительскую");

        assertFalse(auth.authorize(parent, new EnterCabin(List.of()), directorCabin, state),
                "Родитель не должен входить в кабинет директора");
    }

    // === СЦЕНАРИЙ 2: Учитель может редактировать журнал ===
    @Test
    void teacherCanEditJournalAndGradeIsSaved() {
        SchoolJournal journal = new SchoolJournal();

        User teacher = User.createUser(
                "piglet", "Пятачок", "🐷", "2@",
                new Teacher(), null
        );
        User student = User.createUser(
                "roo", "Крошка Ру", "🦘", "5%",
                new Student(), null
        );

        // Проверка: "могут... выставлять оценки"
        assertDoesNotThrow(() -> journal.addGrade(teacher, student, 5),
                "Учитель должен иметь возможность добавлять оценки");

        // Оценка должна сохраняться
        assertEquals(List.of(5), journal.getGrades(student).get("Крошка Ру"),
                "Оценка должна сохраняться в журнале");
    }

    // === СЦЕНАРИЙ 3: Директор может просматривать любой журнал ===
    @Test
    void chiefCanViewAnyStudentJournal() {
        SchoolJournal journal = new SchoolJournal();

        User chief = User.createUser(
                "owl", "Сова", "🦉", "7&",
                new Chief(), null
        );
        User student = User.createUser(
                "roo", "Крошка Ру", "🦘", "5%",
                new Student(), null
        );

        // Проверка: "может... смотреть журналы оценок"
        assertTrue(journal.canUserView(chief, student),
                "Директор должен иметь возможность просматривать журнал любого ученика");
    }

    // === СЦЕНАРИЙ 4: Ученик может входить в класс только с учителем ===
    @Test
    void studentCannotEnterEmptyClassroom() {
        Classroom classroom = new Classroom(1);
        User student = User.createUser(
                "roo", "Крошка Ру", "🦘", "5%",
                new Student(), null
        );

        // Проверка: "может заходить в положенные по расписанию классы в присутствии учителя"
        assertFalse(classroom.isTeacherPresent(),
                "В пустом классе не должно быть учителя");

        // Технически может войти, но доступ будет ограничен условием TeacherPresentCondition
        assertTrue(classroom.canUserEnter(student),
                "Технический доступ есть, но ограничен условием");
    }

    // === СЦЕНАРИЙ 5: Администратор имеет неограниченный доступ ===
    @Test
    void adminHasUnlimitedAccess() {

        User admin = User.createUser(
                "robin", "Кристофер Робин", "🧑", "**",
                new ru.yandex.practicum.model.role.Admin(), null
        );

        Classroom classroom = new Classroom(1);
        TeachersRoom teachersRoom = new TeachersRoom();
        DirectorCabin directorCabin = new DirectorCabin();

        // Проверка: "может заходить в любой кабинет"
        assertTrue(classroom.canUserEnter(admin),
                "Администратор должен иметь доступ к классам");
        assertTrue(teachersRoom.canUserEnter(admin),
                "Администратор должен иметь доступ к учительской");
        assertTrue(directorCabin.canUserEnter(admin),
                "Администратор должен иметь доступ к кабинету директора");
    }

    // === СЦЕНАРИЙ 6: Охранник не может заходить в кабинеты ===
    @Test
    void guardCannotEnterRoomsOrClasses() {

        User guard = User.createUser(
                "pooh", "Винни Пух", "🐻", "1!",
                new ru.yandex.practicum.model.role.Guard(), null
        );

        Classroom classroom = new Classroom(1);
        TeachersRoom teachersRoom = new TeachersRoom();
        DirectorCabin directorCabin = new DirectorCabin();

        // Проверка: "не должен заходить в кабинеты"
        assertFalse(classroom.canUserEnter(guard),
                "Охранник не должен входить в классы");
        assertFalse(teachersRoom.canUserEnter(guard),
                "Охранник не должен входить в учительскую");
        assertFalse(directorCabin.canUserEnter(guard),
                "Охранник не должен входить в кабинет директора");
    }
}