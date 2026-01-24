package ru.yandex.practicum.model.condition;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.role.Parent;
import ru.yandex.practicum.model.role.Student;
import ru.yandex.practicum.model.user.User;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для условия ограничения доступа только к данным собственного ребенка.
 */
class OwnChildOnlyConditionTest {
    private final OwnChildOnlyCondition condition = new OwnChildOnlyCondition();

    @Test
    void parentShouldAccessOwnChild() {
        User parent = User.createUser("kanga", "Кенга", "", "pass", new Parent(), null,
                List.of("Крошка Ру"));
        User child = User.createUser("roo", "Крошка Ру", "", "pass", new Student(), null);

        assertTrue(condition.check(parent, child));
    }

    @Test
    void parentShouldNotAccessOtherChild() {
        User parent = User.createUser("kanga", "Кенга", "", "pass", new Parent(), null,
                List.of("Крошка Ру"));
        User otherChild = User.createUser("other", "Другой", "", "pass", new Student(), null);

        assertFalse(condition.check(parent, otherChild));
    }

    @Test
    void shouldHandleWrongContext() {
        User parent = User.createUser("kanga", "Кенга", "", "pass", new Parent(), null,
                List.of("Крошка Ру"));
        assertFalse(condition.check(parent, "не_пользователь"));
    }

    @Test
    void shouldHandleEmptyChildrenList() {
        User parent = User.createUser("kanga", "Кенга", "", "pass", new Parent(), null,
                List.of());
        User child = User.createUser("roo", "Крошка Ру", "", "pass", new Student(), null);

        assertFalse(condition.check(parent, child));
    }
}