package at.edu.c02.ledcontroller;

import org.json.JSONObject;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assume.assumeTrue;

/**
 * Manual check against the real LED server.
 * Turns on all group LEDs (white), waits 5 seconds, then turns them off again with turnOffAllLeds().
 * Only runs with `mvn test -Dmanual=true -Dtest=ManualTurnOnAllLedsTest` and LED_GROUP_KEY set.
 */
public class ManualTurnOnAllLedsTest {
    private static final String COLOR = "#fff";

    @Test
    public void turnOnAllGroupLedsThenTurnOff() throws IOException, InterruptedException {
        assumeTrue(Boolean.getBoolean("manual"));
        assumeTrue(System.getenv("LED_GROUP_KEY") != null);
        ApiService apiService = new ApiServiceImpl();
        LedController ledController = new LedControllerImpl(apiService);

        for (JSONObject led : ledController.getGroupLeds()) {
            apiService.setLight(led.getInt("id"), COLOR, true);
            System.out.println("LED " + led.getInt("id") + " turned on");
        }
        for (JSONObject led : ledController.getGroupLeds()) {
            System.out.println("LED " + led.getInt("id") + " is now " + (led.getBoolean("on") ? "on" : "off")
                    + ". Color: " + led.getString("color"));
        }

        Thread.sleep(5000);

        ledController.turnOffAllLeds();
        System.out.println("All group LEDs turned off again");
    }
}
