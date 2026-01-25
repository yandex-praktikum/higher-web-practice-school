package ru.yandex.practicum;

import org.junit.jupiter.api.Test;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * UI tests for SecureSchool.
 *
 * Uses a fake SecureState to verify mapping of console commands -> doAction(action,args...).
 */
public class SecureSchoolTest {

    static class FakeState implements SecureState {
        final List<String> calls = new ArrayList<>();
        final List<Object> areas;
        final List<Object> history;
        String loginResult = "owl";

        FakeState(List<Object> areas, List<Object> history) {
            this.areas = areas;
            this.history = history;
        }

        @Override
        public List<Object> getAreaList() {
            return areas;
        }

        @Override
        public List<Object> getActionHistory() {
            return history;
        }

        @Override
        public String doAction(String action, String... arguments) {
            StringBuilder sb = new StringBuilder(action);
            if (arguments != null && arguments.length > 0) {
                sb.append("|");
                for (int i = 0; i < arguments.length; i++) {
                    if (i > 0) sb.append(",");
                    sb.append(arguments[i]);
                }
            }
            calls.add(sb.toString());

            if ("login".equalsIgnoreCase(action)) {
                return loginResult;
            }
            return "";
        }
    }

    private static String runWithInput(FakeState state, String input) {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);

        SecureSchool app = new SecureSchool(state, new Scanner(in, StandardCharsets.UTF_8), out);
        app.run();

        return outBytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    void shouldLoginEnterClassAndExit() {
        FakeState state = new FakeState(
                List.of("SCHOOL: []"),
                List.of("H1", "H2")
        );

        String output = runWithInput(state, ""
                + "owl\n"
                + "pwd\n"
                + "E 4 A\n"
                + "X\n"
        );

        assertEquals(List.of(
                "login|owl,pwd",
                "enter|class,A"
        ), state.calls);

        assertTrue(output.contains("== [ Menu ] =="));
        assertTrue(output.contains("-- [ DAILY HISTORY ] --"));
        assertTrue(output.contains("H1"));
        assertTrue(output.contains("H2"));
    }

    @Test
    void shouldRejectInvalidEnterClassArgumentAndNotCallEnter() {
        FakeState state = new FakeState(List.of("SCHOOL: []"), List.of());

        String output = runWithInput(state, ""
                + "owl\n"
                + "pwd\n"
                + "E 4 Z\n"
                + "X\n"
        );

        assertEquals(List.of("login|owl,pwd"), state.calls);
        assertTrue(output.contains("Invalid arguments"));
    }

    @Test
    void shouldTranslateLeaveWatchLogoutThenLoginAgainAndExit() {
        FakeState state = new FakeState(List.of("SCHOOL: []"), List.of());

        String output = runWithInput(state, ""
                + "owl\n"
                + "pwd\n"
                + "L\n"
                + "J\n"
                + "Q\n"
                + "owl\n"
                + "pwd\n"
                + "X\n"
        );

        assertEquals(List.of(
                "login|owl,pwd",
                "leave",
                "watch|journal",
                "logout",
                "login|owl,pwd"
        ), state.calls);

        assertTrue(output.contains("Enter login:"));
        assertTrue(output.contains("Enter password:"));
        assertTrue(output.contains("-- [ DAILY HISTORY ] --"));
    }

    @Test
    void shouldPrintHistoryOnHWithoutCallingDoAction() {
        FakeState state = new FakeState(
                List.of("SCHOOL: []"),
                List.of("REC-1")
        );

        String output = runWithInput(state, ""
                + "owl\n"
                + "pwd\n"
                + "H\n"
                + "X\n"
        );

        // only login call; history is printed via getActionHistory(), not doAction()
        assertEquals(List.of("login|owl,pwd"), state.calls);

        int count = countOccurrences(output, "-- [ DAILY HISTORY ] --");
        assertTrue(count >= 2, "History should be printed on 'H' and again on exit. Actual: " + count);
        assertTrue(output.contains("REC-1"));
    }

    @Test
    void shouldExitGracefullyOnEofAfterLogin() {
        FakeState state = new FakeState(List.of("SCHOOL: []"), List.of("END"));
        // after login there is no menu input -> should exit without exception
        String output = runWithInput(state, ""
                + "owl\n"
                + "pwd\n"
        );

        assertEquals(List.of("login|owl,pwd"), state.calls);
        assertTrue(output.contains("-- [ DAILY HISTORY ] --"), "On EOF app should exit via X-path and print history.");
        assertTrue(output.contains("END"));
    }

    private static int countOccurrences(String haystack, String needle) {
        int count = 0;
        int idx = 0;
        while ((idx = haystack.indexOf(needle, idx)) >= 0) {
            count++;
            idx += needle.length();
        }
        return count;
    }
}
