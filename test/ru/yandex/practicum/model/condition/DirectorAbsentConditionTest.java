package ru.yandex.practicum.model.condition;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.location.DirectorCabin;
import ru.yandex.practicum.model.role.Chief;
import ru.yandex.practicum.model.role.Teacher;
import ru.yandex.practicum.model.user.User;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для условия отсутствия директора в кабинете.
 * Проверяет корректность работы DirectorAbsentCondition.
 */
class DirectorAbsentConditionTest {
    private DirectorAbsentCondition condition;
    private DirectorCabin cabin;

    @BeforeEach
    void setUp() {
        condition = new DirectorAbsentCondition();
        cabin = new DirectorCabin();
    }

    @Test
    void shouldReturnTrueWhenCabinIsEmpty() {
        User teacher = User.createUser("t", "Учитель", "", "pass", new Teacher(), null);
        assertTrue(condition.check(teacher, cabin),
                "Условие должно выполняться, когда кабинет пуст");
    }

    @Test
    void shouldReturnFalseWhenDirectorPresent() {
        User director = User.createUser("owl", "Сова", "", "pass", new Chief(), null);
        cabin.userEnters(director);

        User teacher = User.createUser("t", "Учитель", "", "pass", new Teacher(), null);
        assertFalse(condition.check(teacher, cabin),
                "Условие не должно выполняться, когда директор в кабинете");
    }

    @Test
    void shouldReturnFalseWhenWrongContextType() {
        User teacher = User.createUser("t", "Учитель", "", "pass", new Teacher(), null);
        assertFalse(condition.check(teacher, "неверный_контекст"),
                "Условие не должно выполняться при неверном типе контекста");
    }

    @Test
    void shouldReturnCorrectConditionCode() {
        assertEquals("DIRECTOR_ABSENT", condition.getConditionCode(),
                "Код условия должен быть 'DIRECTOR_ABSENT'");
    }

    @Test
    void shouldReturnCorrectDescription() {
        assertEquals("Директор должен отсутствовать в кабинете", condition.getDescription(),
                "Описание условия должно соответствовать ТЗ");
    }
}