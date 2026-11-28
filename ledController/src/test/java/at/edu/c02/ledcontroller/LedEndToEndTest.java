package at.edu.c02.ledcontroller;

import org.json.JSONObject;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

/**
 * Calls the real LED server. Only runs with `mvn test -De2e=true` and LED_GROUP_KEY set.
 */
public class LedEndToEndTest {
    private static final int OWN_LED_ID = 1;

    @Test
    public void setLightChangesColorAndStateOfOwnLed() throws IOException {
        assumeTrue(Boolean.getBoolean("e2e"));
        assumeTrue(System.getenv("LED_GROUP_KEY") != null);
        ApiService apiService = new ApiServiceImpl();

        apiService.setLight(OWN_LED_ID, "#f00", true);
        JSONObject light = apiService.getLight(OWN_LED_ID).getJSONArray("lights").getJSONObject(0);

        assertEquals(OWN_LED_ID, light.getInt("id"));
        assertEquals("#f00", light.getString("color"));
        assertEquals(true, light.getBoolean("on"));
    }

    @Test
    public void turnOffAllLedsTurnsOffEveryLedOfOwnGroup() throws IOException {
        assumeTrue(Boolean.getBoolean("e2e"));
        assumeTrue(System.getenv("LED_GROUP_KEY") != null);
        ApiService apiService = new ApiServiceImpl();
        LedController ledController = new LedControllerImpl(apiService);
        apiService.setLight(OWN_LED_ID, "#0f0", true);

        ledController.turnOffAllLeds();

        JSONObject[] groupLeds = ledController.getGroupLeds();
        assertTrue(groupLeds.length > 0);
        for (JSONObject led : groupLeds) {
            assertFalse("LED " + led.getInt("id") + " is still on", led.getBoolean("on"));
        }
    }

    @Test
    public void spinningLedLightsEveryLedOfOwnGroupAndTurnsAllOffAtTheEnd() throws IOException, InterruptedException {
        assumeTrue(Boolean.getBoolean("e2e"));
        assumeTrue(System.getenv("LED_GROUP_KEY") != null);
        LedController ledController = new LedControllerImpl(new ApiServiceImpl());
        String color = "#0f0";

        ledController.spinningLed(color, 1);

        // every group LED was lit in the given color (the color is kept when turning off) and is off now
        JSONObject[] groupLeds = ledController.getGroupLeds();
        assertTrue(groupLeds.length > 0);
        for (JSONObject led : groupLeds) {
            assertEquals("LED " + led.getInt("id") + " was not lit", color, led.getString("color"));
            assertFalse("LED " + led.getInt("id") + " is still on", led.getBoolean("on"));
        }
    }
}
