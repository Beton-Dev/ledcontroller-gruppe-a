package at.edu.c02.ledcontroller;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

/**
 * Tests for the commands in {@link Main} with a mocked LedController (no real API calls).
 */
public class MainTest {

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();
    private final PrintStream out = new PrintStream(output, true);

    private static BufferedReader input(String text) {
        return new BufferedReader(new StringReader(text));
    }

    private String printed() {
        return output.toString().replace("\r\n", "\n");
    }

    @Test
    public void spinningWheelAsksForStepsAndStartsEffect() throws Exception {
        LedController ledController = mock(LedController.class);

        Main.spinningWheelCommand(input("3\n"), ledController, out);

        assertEquals("How many steps?\nStarting SpinningWheel effect...\n", printed());
        verify(ledController).spinningWheel(3);
        verifyNoMoreInteractions(ledController);
    }

    @Test
    public void spinningWheelIgnoresSurroundingWhitespace() throws Exception {
        LedController ledController = mock(LedController.class);

        Main.spinningWheelCommand(input("  5 \n"), ledController, out);

        verify(ledController).spinningWheel(5);
    }

    @Test
    public void spinningWheelWithInvalidStepsDoesNotStartEffect() throws Exception {
        LedController ledController = mock(LedController.class);

        Main.spinningWheelCommand(input("abc\n"), ledController, out);

        assertTrue(printed().contains("Invalid number of steps, please enter a number."));
        verify(ledController, never()).spinningWheel(anyInt());
    }

    @Test
    public void spinningWheelServerErrorIsPrintedAndDoesNotEndProgram() throws Exception {
        LedController ledController = mock(LedController.class);
        doThrow(new IOException("Error: setLight request failed with response code 403"))
                .when(ledController).spinningWheel(3);

        Main.spinningWheelCommand(input("3\n"), ledController, out);

        assertTrue(printed().contains("Error: setLight request failed with response code 403"));
    }

    private static final LocalDateTime TIME = LocalDateTime.of(2026, 11, 28, 15, 30, 45);

    @Test
    public void clockShowsCurrentTimeRightAwayAndStopsOnEnter() throws Exception {
        LedController ledController = mock(LedController.class);

        Main.clockCommand(input("\n"), ledController, out, () -> TIME);

        verify(ledController).showTime(TIME);
        assertTrue(printed().contains("Showing the time on the LEDs, updated every 5 seconds. Press Enter to stop."));
        assertTrue(printed().contains("Clock stopped."));
    }

    @Test
    public void clockServerErrorIsPrintedAndDoesNotEndProgram() throws Exception {
        LedController ledController = mock(LedController.class);
        doThrow(new IOException("Error: setLight request failed with response code 401"))
                .when(ledController).showTime(TIME);

        Main.clockCommand(input("\n"), ledController, out, () -> TIME);

        assertTrue(printed().contains("Error: setLight request failed with response code 401"));
    }

    @Test
    public void deleteAsksForIdAndDeletesLed() throws Exception {
        LedController ledController = mock(LedController.class);

        Main.deleteCommand(input(" 4 \n"), ledController, out);

        assertEquals("Please specify LED ID:\nLED 4 deleted.\n", printed());
        verify(ledController).deleteLed(4);
        verifyNoMoreInteractions(ledController);
    }

    @Test
    public void deleteWithInvalidIdDeletesNothing() throws Exception {
        LedController ledController = mock(LedController.class);

        Main.deleteCommand(input("abc\n"), ledController, out);

        assertTrue(printed().contains("Invalid LED ID, please enter a number."));
        verify(ledController, never()).deleteLed(anyInt());
    }

    @Test
    public void deleteServerErrorIsPrintedAndDoesNotEndProgram() throws Exception {
        LedController ledController = mock(LedController.class);
        doThrow(new IOException("Error: lights/4 request failed with response code 403"))
                .when(ledController).deleteLed(4);

        Main.deleteCommand(input("4\n"), ledController, out);

        assertTrue(printed().contains("Error: lights/4 request failed with response code 403"));
    }
}
