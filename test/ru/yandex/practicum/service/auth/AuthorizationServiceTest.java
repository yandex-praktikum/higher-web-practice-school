package ru.yandex.practicum.service.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.condition.DirectorAbsentCondition;
import ru.yandex.practicum.model.condition.OwnChildOnlyCondition;
import ru.yandex.practicum.model.condition.TeacherPresentCondition;
import ru.yandex.practicum.model.location.Classroom;
import ru.yandex.practicum.model.location.DirectorCabin;
import ru.yandex.practicum.model.permission.*;
import ru.yandex.practicum.model.role.*;
import ru.yandex.practicum.model.user.User;
import ru.yandex.practicum.model.user.UserInterface;
import ru.yandex.practicum.service.state.SchoolState;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для сервиса авторизации.
 */
class AuthorizationServiceTest {
    private AuthorizationService authzService;
    private SchoolState schoolState;

    @BeforeEach
    void setUp() {
        authzService = new AuthorizationService();
        schoolState = new SchoolState();
    }

    private User createUser(String login, String name, ru.yandex.practicum.model.role.Role role) {
        return User.createUser(login, name, "", "pass123", role, null);
    }

    @Test
    void shouldAuthorizeWhenUserHasPermissionAndNoConditions() {
        UserInterface teacher = createUser("piglet", "Пятачок", new Teacher());
        Permission watchJournal = new WatchJournal(List.of());

        assertTrue(authzService.authorize(teacher, watchJournal, new Object(), schoolState));
    }

    @Test
    void shouldNotAuthorizeWhenUserDoesNotHavePermission() {
        UserInterface guard = createUser("pooh", "Винни Пух", new Guard());
        Permission watchJournal = new WatchJournal(List.of());

        assertFalse(authzService.authorize(guard, watchJournal, new Object(), schoolState));
    }

    @Test
    void shouldCheckDirectorAbsentConditionForTeacherEnteringCabin() {
        DirectorCabin cabin = new DirectorCabin();
        UserInterface teacher = createUser("piglet", "Пятачок", new Teacher());

        // Учитель имеет безусловное разрешение EnterCabin? НЕТ, только с условием
        // Но hasPermission вернет true для любой версии EnterCabin

        // Однако авторизация будет проверять условия
        Permission enterCabinWithCondition = new EnterCabin(List.of(new DirectorAbsentCondition()));

        // Кабинет пуст - условие выполнено
        assertTrue(authzService.authorize(teacher, enterCabinWithCondition, cabin, schoolState),
                "Учитель должен иметь доступ в пустой кабинет");

        // Добавляем директора
        UserInterface director = createUser("owl", "Сова", new Chief());
        cabin.userEnters(director);

        // Теперь условие не выполнено
        assertFalse(authzService.authorize(teacher, enterCabinWithCondition, cabin, schoolState),
                "Учитель не должен иметь доступ когда директор в кабинете");
    }
    @Test
    void shouldCheckTeacherPresentConditionForStudentEnteringClass() {
        Classroom classroom = new Classroom(1);
        UserInterface student = createUser("roo", "Крошка Ру", new Student());
        Permission enterClass = new EnterClass(List.of(new TeacherPresentCondition()));

        assertFalse(authzService.authorize(student, enterClass, classroom, schoolState),
                "Ученик не должен входить в класс без учителя");

        UserInterface teacher = createUser("piglet", "Пятачок", new Teacher());
        classroom.userEnters(teacher);

        assertTrue(authzService.authorize(student, enterClass, classroom, schoolState),
                "Ученик должен входить в класс когда учитель присутствует");
    }

    @Test
    void shouldCheckOwnChildOnlyConditionForParentViewingJournal() {
        UserInterface parent = User.createUser("kanga", "Кенга", "", "pass123",
                new Parent(), null, List.of("Крошка Ру"));
        UserInterface ownChild = createUser("roo", "Крошка Ру", new Student());
        UserInterface otherChild = createUser("other", "Другой", new Student());
        Permission watchOwnChild = new WatchJournal(List.of(new OwnChildOnlyCondition()));

        assertTrue(authzService.authorize(parent, watchOwnChild, ownChild, schoolState),
                "Родитель должен иметь доступ к журналу своего ребенка");

        assertFalse(authzService.authorize(parent, watchOwnChild, otherChild, schoolState),
                "Родитель не должен иметь доступ к журналу чужого ребенка");
    }

    @Test
    void shouldHandleMultipleConditions() {
        Classroom classroom = new Classroom(1);
        UserInterface student = createUser("roo", "Крошка Ру", new Student());

        Permission permissionWithTwoConditions = new WatchJournal(List.of(
                new TeacherPresentCondition(),
                new TeacherPresentCondition() // Дублирование для теста
        ));

        assertFalse(authzService.authorize(student, permissionWithTwoConditions, classroom, schoolState),
                "Должны проверяться все условия");

        UserInterface teacher = createUser("piglet", "Пятачок", new Teacher());
        classroom.userEnters(teacher);

        assertTrue(authzService.authorize(student, permissionWithTwoConditions, classroom, schoolState),
                "Должны выполняться все условия");
    }

    @Test
    void shouldAuthorizeUnconditionalPermissionEvenWithWrongContext() {
        UserInterface admin = createUser("robin", "Кристофер Робин", new Admin());
        Permission enterSchool = new EnterSchool(List.of());

        assertTrue(authzService.authorize(admin, enterSchool, "неправильный_контекст", schoolState),
                "Безусловное разрешение должно работать с любым контекстом");
    }

    @Test
    void shouldNotAuthorizeConditionalPermissionWithWrongContextType() {
        UserInterface student = createUser("roo", "Крошка Ру", new Student());
        Permission enterClass = new EnterClass(List.of(new TeacherPresentCondition()));

        assertFalse(authzService.authorize(student, enterClass, "не_локация", schoolState),
                "Должна возвращаться false при неверном типе контекста для условия");
    }
}