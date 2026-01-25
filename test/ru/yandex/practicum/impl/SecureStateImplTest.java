package ru.yandex.practicum.impl;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.SecureState;

import java.util.List;

import static org.junit.Assert.fail;
import static org.junit.jupiter.api.Assertions.*;

class SecureStateImplTest {

    private static String areaLine(List<Object> areaList, String startsWith) {
        for (Object o : areaList) {
            String s = String.valueOf(o);
            if (s.toUpperCase().startsWith(startsWith.toUpperCase())) {
                return s;
            }
        }
        fail("No area line starting with: " + startsWith);
        return null;
    }

    @Test
    void loginSuccessAndFailure() {
        SecureState state = new SecureStateImpl();

        assertNull(state.doAction("login", "owl", "wrong"));
        assertEquals("owl", state.doAction("login", "owl", "7&"));

        String msg = state.doAction("logout");
        assertTrue(msg.toLowerCase().contains("logged out"));
    }

    @Test
    void enterSchoolIsAllowedForStudent() {
        SecureState state = new SecureStateImpl();
        assertEquals("roo", state.doAction("login", "roo", "5%"));

        String msg = state.doAction("enter", "school");
        assertTrue(msg.toLowerCase().contains("you entered"));

        String schoolLine = areaLine(state.getAreaList(), "SCHOOL");
        assertTrue(schoolLine.contains("roo"));
    }

    @Test
    void teacherCannotEnterCabinUntilChiefIsInside() {
        SecureState state = new SecureStateImpl();

        // piglet is TEACHER
        assertEquals("piglet", state.doAction("login", "piglet", "2@"));
        assertTrue(state.doAction("enter", "school").toLowerCase().contains("you entered"));

        String denied = state.doAction("enter", "cabin");
        assertTrue(denied.toLowerCase().contains("access denied"));
        state.doAction("logout");

        // owl is CHIEF, enters cabin
        assertEquals("owl", state.doAction("login", "owl", "7&"));
        assertTrue(state.doAction("enter", "cabin").toLowerCase().contains("you entered"));
        state.doAction("logout");

        // piglet now allowed
        assertEquals("piglet", state.doAction("login", "piglet", "2@"));
        String ok = state.doAction("enter", "cabin");
        assertTrue(ok.toLowerCase().contains("you entered"));
    }

    @Test
    void studentCanEnterOnlyOwnClass() {
        SecureState state = new SecureStateImpl();
        assertEquals("roo", state.doAction("login", "roo", "5%"));
        state.doAction("enter", "school");

        String ok = state.doAction("enter", "class", "A");
        assertTrue(ok.toLowerCase().contains("you entered"));

        String denied = state.doAction("enter", "class", "B");
        assertTrue(denied.toLowerCase().contains("access denied"));
    }

    @Test
    void parentWatchJournalRequiresTeacherPresentAndOnlyOwnChild() {
        SecureState state = new SecureStateImpl();

        // no teacher present initially
        assertEquals("kanga", state.doAction("login", "kanga", "??"));
        String denied = state.doAction("watch", "journal");
        assertTrue(denied.toLowerCase().contains("access denied"));
        state.doAction("logout");

        // make a teacher present (piglet enters school)
        assertEquals("piglet", state.doAction("login", "piglet", "2@"));
        state.doAction("enter", "school");
        state.doAction("logout");

        // now parent can watch child's journal
        assertEquals("kanga", state.doAction("login", "kanga", "??"));
        String journal = state.doAction("watch", "journal");

        assertTrue(journal.contains("roo"));
        // should not include other students
        assertFalse(journal.contains("piglet ->"));
        assertFalse(journal.contains("robin ->"));
    }

    @Test
    void studentCanWatchOnlyOwnJournal() {
        SecureState state = new SecureStateImpl();
        assertEquals("roo", state.doAction("login", "roo", "5%"));

        String journal = state.doAction("watch", "journal");
        assertTrue(journal.contains("roo"));
        assertFalse(journal.contains("piglet"));
        assertFalse(journal.contains("robin"));
    }
}
