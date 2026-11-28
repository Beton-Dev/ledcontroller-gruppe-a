package at.edu.c02.ledcontroller;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * This class handles the actual logic
 */
public class LedControllerImpl implements LedController {
    private static final String GROUP_NAME = "A";
    private static final long SPIN_DELAY_MS = 1000;
    private static final long WHEEL_DELAY_MS = 1000;

    private final ApiService apiService;

    public LedControllerImpl(ApiService apiService)
    {
        this.apiService = apiService;
    }

    @Override
    public void demo() throws IOException
    {
        // Call `getLights`, the response is a json object in the form `{ "lights": [ { ... }, { ... } ] }`
        JSONObject response = apiService.getLights();
        // get the "lights" array from the response
        JSONArray lights = response.getJSONArray("lights");
        // read the first json object of the lights array
        JSONObject firstLight = lights.getJSONObject(0);
        // read int and string properties of the light
        System.out.println("First light id is: " + firstLight.getInt("id"));
        System.out.println("First light color is: " + firstLight.getString("color"));
    }

    /**
     * Returns the status of all LEDs that belong to our group.
     */
    @Override
    public JSONObject[] getGroupLeds() throws IOException
    {
        JSONArray lights = apiService.getLights().getJSONArray("lights");
        List<JSONObject> groupLeds = new ArrayList<>();
        for (int i = 0; i < lights.length(); i++) {
            JSONObject light = lights.getJSONObject(i);
            if (GROUP_NAME.equals(light.getJSONObject("groupByGroup").getString("name"))) {
                groupLeds.add(light);
            }
        }
        return groupLeds.toArray(new JSONObject[0]);
    }

    @Override
    public JSONObject getLight(int id) throws IOException
    {
        return apiService.getLight(id).getJSONArray("lights").getJSONObject(0);
    }

    @Override
    public void setLed(int id, String color) throws IOException
    {
        apiService.setLight(id, color, true);
    }

    /**
     * Turns off all LEDs of our group. The group LEDs are determined via the API, the color is kept.
     */
    @Override
    public void turnOffAllLeds() throws IOException
    {
        for (JSONObject led : getGroupLeds()) {
            apiService.setLight(led.getInt("id"), led.getString("color"), false);
        }
    }

    /**
     * Running light: turns off all group LEDs, then turns on one LED after another in the given color
     * (each for 1 second) for the given number of turns, and finally turns off all group LEDs again.
     */
    @Override
    public void spinningLed(String color, int turns) throws IOException, InterruptedException
    {
        turnOffAllLeds();
        JSONObject[] groupLeds = getGroupLeds();
        for (int turn = 0; turn < turns; turn++) {
            for (JSONObject led : groupLeds) {
                int id = led.getInt("id");
                apiService.setLight(id, color, true);
                pause(SPIN_DELAY_MS);
                apiService.setLight(id, color, false);
            }
        }
        turnOffAllLeds();
    }

    /**
     * Spinning wheel: every second all group LEDs move one place clockwise
     * (red-green-yellow becomes yellow-red-green), for the given number of steps.
     */
    @Override
    public void spinningWheel(int steps) throws IOException, InterruptedException
    {
        JSONObject[] groupLeds = getGroupLeds();
        int count = groupLeds.length;
        for (int step = 1; step <= steps; step++) {
            pause(WHEEL_DELAY_MS);
            for (int i = 0; i < count; i++) {
                // LED i shows what the LED before it showed at the start, shifted by the number of steps
                JSONObject source = groupLeds[Math.floorMod(i - step, count)];
                apiService.setLight(groupLeds[i].getInt("id"), source.getString("color"), source.getBoolean("on"));
            }
        }
    }

    /**
     * Waits the given time. Overridden in tests so they do not really wait.
     */
    protected void pause(long millis) throws InterruptedException
    {
        Thread.sleep(millis);
    }
}
