package ru.yandex.practicum.service.state;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.location.Classroom;
import ru.yandex.practicum.model.location.DirectorCabin;
import ru.yandex.practicum.model.location.Location;
import ru.yandex.practicum.model.location.School;
import ru.yandex.practicum.model.role.Teacher;
import ru.yandex.practicum.model.user.User;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для класса состояния школы.
 * Проверяет отслеживание пользователей в локациях.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
class SchoolStateTest {
    private SchoolState schoolState;
    private User teacher;
    private User student;
    private Location school;
    private Location classroom;
    private Location cabin;

    @BeforeEach
    void setUp() {
        schoolState = new SchoolState();
        teacher = User.createUser("teacher", "Учитель", "👨‍🏫", "pass", new Teacher(), null);
        student = User.createUser("student", "Ученик", "👨‍🎓", "pass", new ru.yandex.practicum.model.role.Student(), null);
        school = new School();
        classroom = new Classroom(1);
        cabin = new DirectorCabin();
    }

    @Test
    void shouldAddUserToLocation() {
        schoolState.addUserToLocation(teacher, classroom);

        Set<ru.yandex.practicum.model.user.UserInterface> users = schoolState.getUsersInLocation(classroom);
        assertNotNull(users);
        assertEquals(1, users.size());
        assertTrue(users.contains(teacher));
    }

    @Test
    void shouldRemoveUserFromLocation() {
        schoolState.addUserToLocation(teacher, classroom);
        schoolState.addUserToLocation(student, classroom);

        Set<ru.yandex.practicum.model.user.UserInterface> users = schoolState.getUsersInLocation(classroom);
        assertEquals(2, users.size());

        schoolState.removeUserFromLocation(teacher, classroom);

        users = schoolState.getUsersInLocation(classroom);
        assertEquals(1, users.size());
        assertFalse(users.contains(teacher));
        assertTrue(users.contains(student));
    }

    @Test
    void shouldHandleMultipleLocations() {
        // Учитель в классе
        schoolState.addUserToLocation(teacher, classroom);

        // Ученик в школе
        schoolState.addUserToLocation(student, school);

        // Проверяем класс
        Set<ru.yandex.practicum.model.user.UserInterface> classroomUsers = schoolState.getUsersInLocation(classroom);
        assertEquals(1, classroomUsers.size());
        assertTrue(classroomUsers.contains(teacher));

        // Проверяем школу
        Set<ru.yandex.practicum.model.user.UserInterface> schoolUsers = schoolState.getUsersInLocation(school);
        assertEquals(1, schoolUsers.size());
        assertTrue(schoolUsers.contains(student));

        // Проверяем пустой кабинет
        Set<ru.yandex.practicum.model.user.UserInterface> cabinUsers = schoolState.getUsersInLocation(cabin);
        assertNotNull(cabinUsers);
        assertTrue(cabinUsers.isEmpty());
    }

    @Test
    void shouldClearLocationWhenEmpty() {
        schoolState.addUserToLocation(teacher, classroom);
        schoolState.removeUserFromLocation(teacher, classroom);

        Set<ru.yandex.practicum.model.user.UserInterface> users = schoolState.getUsersInLocation(classroom);
        assertNotNull(users);
        assertTrue(users.isEmpty());
    }

    @Test
    void shouldTrackCurrentUserAndLocation() {
        schoolState.setCurrentUser(teacher);
        schoolState.setCurrentLocation(classroom);

        assertEquals(teacher, schoolState.getCurrentUser());
        assertEquals(classroom, schoolState.getCurrentLocation());

        // Смена пользователя
        schoolState.setCurrentUser(student);
        schoolState.setCurrentLocation(school);

        assertEquals(student, schoolState.getCurrentUser());
        assertEquals(school, schoolState.getCurrentLocation());

        // Очистка
        schoolState.setCurrentUser(null);
        schoolState.setCurrentLocation(null);

        assertNull(schoolState.getCurrentUser());
        assertNull(schoolState.getCurrentLocation());
    }

    @Test
    void shouldTrackParentChildRelationships() {
        String parentName = "Кенга";
        String childName = "Крошка Ру";

        schoolState.setParentChild(parentName, childName);

        String retrievedChild = schoolState.getChildForParent(parentName);
        assertEquals(childName, retrievedChild);

        // Проверка несуществующего родителя
        String unknownParent = schoolState.getChildForParent("Неизвестный");
        assertNull(unknownParent);
    }

    @Test
    void shouldTrackTeacherInLocation() {
        schoolState.setTeacherInLocation(classroom, teacher);

        ru.yandex.practicum.model.user.UserInterface teacherInClass = schoolState.getTeacherInLocation(classroom);
        assertEquals(teacher, teacherInClass);

        // Проверка наличия учителя
        assertTrue(schoolState.isTeacherPresent(classroom));

        // Проверка отсутствия учителя
        assertFalse(schoolState.isTeacherPresent(school));
    }

    @Test
    void shouldHandleMultipleTeachersInDifferentLocations() {
        User teacher2 = User.createUser("teacher2", "Учитель 2", "👩‍🏫", "pass", new Teacher(), null);

        schoolState.setTeacherInLocation(classroom, teacher);
        schoolState.setTeacherInLocation(school, teacher2);

        assertEquals(teacher, schoolState.getTeacherInLocation(classroom));
        assertEquals(teacher2, schoolState.getTeacherInLocation(school));

        assertTrue(schoolState.isTeacherPresent(classroom));
        assertTrue(schoolState.isTeacherPresent(school));
        assertFalse(schoolState.isTeacherPresent(cabin));
    }

    @Test
    void shouldReturnEmptySetForUnknownLocation() {
        Location unknownLocation = new Classroom(999);

        Set<ru.yandex.practicum.model.user.UserInterface> users = schoolState.getUsersInLocation(unknownLocation);
        assertNotNull(users);
        assertTrue(users.isEmpty());
    }
}