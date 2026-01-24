package ru.yandex.practicum.model.condition;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.location.DirectorCabin;
import ru.yandex.practicum.model.role.Chief;
import ru.yandex.practicum.model.role.Teacher;
import ru.yandex.practicum.model.user.User;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для условия присутствия директора в кабинете.
 */
class DirectorPresentConditionTest {
    private DirectorPresentCondition condition;
    private DirectorCabin cabin;

    @BeforeEach
    void setUp() {
        condition = new DirectorPresentCondition();
        cabin = new DirectorCabin();
    }

    @Test
    void shouldReturnFalseWhenCabinIsEmpty() {
        User teacher = User.createUser("t", "Учитель", "", "pass", new Teacher(), null);
        assertFalse(condition.check(teacher, cabin));
    }

    @Test
    void shouldReturnTrueWhenDirectorPresent() {
        User director = User.createUser("owl", "Сова", "", "pass", new Chief(), null);
        cabin.userEnters(director);

        User teacher = User.createUser("t", "Учитель", "", "pass", new Teacher(), null);
        assertTrue(condition.check(teacher, cabin));
    }

    @Test
    void shouldHaveCorrectCodeAndDescription() {
        assertEquals("DIRECTOR_PRESENT", condition.getConditionCode());
        assertEquals("Требуется присутствие директора в кабинете", condition.getDescription());
    }
}