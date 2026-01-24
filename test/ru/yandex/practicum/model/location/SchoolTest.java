package ru.yandex.practicum.model.location;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.role.*;
import ru.yandex.practicum.model.user.User;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для школы.
 */
class SchoolTest {

    @Test
    void everyoneShouldEnterSchool() {
        School school = new School();

        User chief = User.createUser("owl", "Сова", "", "pass", new Chief(), null);
        User teacher = User.createUser("t", "Учитель", "", "pass", new Teacher(), null);
        User student = User.createUser("s", "Ученик", "", "pass", new Student(), null);
        User parent = User.createUser("p", "Родитель", "", "pass", new Parent(), null, null);
        User admin = User.createUser("a", "Админ", "", "pass", new Admin(), null);
        User guard = User.createUser("g", "Охранник", "", "pass", new Guard(), null);

        assertTrue(school.canUserEnter(chief));
        assertTrue(school.canUserEnter(teacher));
        assertTrue(school.canUserEnter(student));
        assertTrue(school.canUserEnter(parent));
        assertTrue(school.canUserEnter(admin));
        assertTrue(school.canUserEnter(guard));
    }
}