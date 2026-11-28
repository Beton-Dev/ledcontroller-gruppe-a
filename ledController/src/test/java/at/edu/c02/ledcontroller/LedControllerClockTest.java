package at.edu.c02.ledcontroller;

import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.time.LocalDateTime;

import static org.mockito.Matchers.anyBoolean;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for the clock display (story 4.1) with a mocked ApiService (no real API calls).
 * The 8 group LEDs form a clock face: the first group LED is 12 o'clock, then clockwise.
 * red = hours, green = minutes, blue = seconds, rounded to the nearest LED, overlapping colors are mixed.
 */
public class LedControllerClockTest {

    /** 8 LEDs of group A (ids 1-8) and one LED of another group (id 9). */
    private static final String LIGHTS_RESPONSE = "{\"lights\": ["
            + led(1, "A") + "," + led(2, "A") + "," + led(3, "A") + "," + led(4, "A") + ","
            + led(5, "A") + "," + led(6, "A") + "," + led(7, "A") + "," + led(8, "A") + ","
            + led(9, "B")
            + "]}";

    private ApiService apiService;
    private LedController ledController;

    private static String led(int id, String group) {
        return "{\"id\": " + id + ", \"color\": \"#000\", \"on\": false, \"groupByGroup\": {\"name\": \"" + group + "\"}}";
    }

    private static LocalDateTime time(int hour, int minute, int second) {
        return LocalDateTime.of(2026, 11, 28, hour, minute, second);
    }

    @Before
    public void setUp() throws IOException {
        apiService = mock(ApiService.class);
        when(apiService.getLights()).thenReturn(new JSONObject(LIGHTS_RESPONSE));
        ledController = new LedControllerImpl(apiService);
    }

    /** Verifies that exactly the given LEDs are on with the given color and all other group LEDs are off. */
    private void verifyOnlyLit(int[] ids, String[] colors) throws IOException {
        for (int id = 1; id <= 8; id++) {
            int index = indexOf(ids, id);
            if (index >= 0) {
                verify(apiService).setLight(id, colors[index], true);
            } else {
                verify(apiService).setLight(eq(id), anyString(), eq(false));
                verify(apiService, never()).setLight(eq(id), anyString(), eq(true));
            }
        }
        verify(apiService, never()).setLight(eq(9), anyString(), anyBoolean());
    }

    private static int indexOf(int[] ids, int id) {
        for (int i = 0; i < ids.length; i++) {
            if (ids[i] == id) {
                return i;
            }
        }
        return -1;
    }

    @Test
    public void midnightMixesAllColorsOnFirstLed() throws IOException {
        ledController.showTime(time(0, 0, 0));

        verifyOnlyLit(new int[]{1}, new String[]{"#fff"});
    }

    @Test
    public void hoursMinutesAndSecondsAreShownOnSeparateLeds() throws IOException {
        // hours 3/12*8 = 2 -> LED 3, minutes 45/60*8 = 6 -> LED 7, seconds 30/60*8 = 4 -> LED 5
        ledController.showTime(time(3, 45, 30));

        verifyOnlyLit(new int[]{3, 7, 5}, new String[]{"#f00", "#0f0", "#00f"});
    }

    @Test
    public void hoursAndMinutesOnSameLedAreMixedToYellow() throws IOException {
        // hours 3 -> position 2, minutes 15/60*8 = 2 -> position 2, seconds 30 -> position 4
        ledController.showTime(time(3, 15, 30));

        verifyOnlyLit(new int[]{3, 5}, new String[]{"#ff0", "#00f"});
    }

    @Test
    public void afternoonHoursUseTwelveHourClock() throws IOException {
        // 15:45:30 shows the same as 03:45:30
        ledController.showTime(time(15, 45, 30));

        verifyOnlyLit(new int[]{3, 7, 5}, new String[]{"#f00", "#0f0", "#00f"});
    }

    @Test
    public void positionsAreRoundedToNearestLed() throws IOException {
        // hours 10/12*8 = 6.67 -> 7 (LED 8), minutes 7/60*8 = 0.93 -> 1 (LED 2), seconds 50/60*8 = 6.67 -> 7 (LED 8)
        ledController.showTime(time(10, 7, 50));

        verifyOnlyLit(new int[]{8, 2}, new String[]{"#f0f", "#0f0"});
    }

    @Test
    public void roundingPastLastLedWrapsAroundToFirstLed() throws IOException {
        // hours 11/12*8 = 7.33 -> 7 (LED 8), minutes 57/60*8 = 7.6 -> 8 = 0 (LED 1), seconds 58/60*8 = 7.73 -> 0 (LED 1)
        ledController.showTime(time(23, 57, 58));

        verifyOnlyLit(new int[]{8, 1}, new String[]{"#f00", "#0ff"});
    }
}
