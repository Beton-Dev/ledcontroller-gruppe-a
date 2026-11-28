package at.edu.c02.ledcontroller;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

/**
 * Tests for the spinningwheel command in {@link Main} with a mocked LedController (no real API calls).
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
}
