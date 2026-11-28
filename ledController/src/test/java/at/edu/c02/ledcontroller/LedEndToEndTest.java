package at.edu.c02.ledcontroller;

import org.json.JSONObject;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.assertEquals;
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
}
