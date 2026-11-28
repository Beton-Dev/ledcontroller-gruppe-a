package at.edu.c02.ledcontroller;

import org.json.JSONObject;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;


public class LedControllerTest {

    private static final String LIGHTS_RESPONSE = "{\"lights\": ["
            + "{\"id\": 1, \"color\": \"#000\", \"on\": false, \"groupByGroup\": {\"name\": \"A\"}},"
            + "{\"id\": 2, \"color\": \"#f0f\", \"on\": true, \"groupByGroup\": {\"name\": \"B\"}},"
            + "{\"id\": 3, \"color\": \"#fff\", \"on\": true, \"groupByGroup\": {\"name\": \"A\"}}"
            + "]}";

    @Test
    public void getGroupLedsCallsGetLights() throws IOException {
        ApiService apiService = mock(ApiService.class);
        when(apiService.getLights()).thenReturn(new JSONObject(LIGHTS_RESPONSE));
        LedController ledController = new LedControllerImpl(apiService);

        ledController.getGroupLeds();

        verify(apiService).getLights();
        verifyNoMoreInteractions(apiService);
    }

    @Test
    public void getGroupLedsReturnsOnlyLedsOfOwnGroup() throws IOException {
        ApiService apiService = mock(ApiService.class);
        when(apiService.getLights()).thenReturn(new JSONObject(LIGHTS_RESPONSE));
        LedController ledController = new LedControllerImpl(apiService);

        JSONObject[] groupLeds = ledController.getGroupLeds();

        assertEquals(2, groupLeds.length);
        assertEquals(1, groupLeds[0].getInt("id"));
        assertEquals("#000", groupLeds[0].getString("color"));
        assertEquals(false, groupLeds[0].getBoolean("on"));
        assertEquals(3, groupLeds[1].getInt("id"));
        assertEquals("#fff", groupLeds[1].getString("color"));
        assertEquals(true, groupLeds[1].getBoolean("on"));
    }

    @Test
    public void getGroupLedsReturnsEmptyArrayWhenNoLights() throws IOException {
        ApiService apiService = mock(ApiService.class);
        when(apiService.getLights()).thenReturn(new JSONObject("{\"lights\": []}"));
        LedController ledController = new LedControllerImpl(apiService);

        JSONObject[] groupLeds = ledController.getGroupLeds();

        assertEquals(0, groupLeds.length);
    }

    @Test
    public void getLightReturnsLedWithGivenId() throws IOException {
        ApiService apiService = mock(ApiService.class);
        when(apiService.getLight(3)).thenReturn(new JSONObject(
                "{\"lights\": [{\"id\": 3, \"color\": \"#fff\", \"on\": true, \"groupByGroup\": {\"name\": \"A\"}}]}"));
        LedController ledController = new LedControllerImpl(apiService);

        JSONObject light = ledController.getLight(3);

        verify(apiService).getLight(3);
        verifyNoMoreInteractions(apiService);
        assertEquals(3, light.getInt("id"));
        assertEquals("#fff", light.getString("color"));
        assertEquals(true, light.getBoolean("on"));
    }

    @Test
    public void setLedSetsColorAndTurnsLedOn() throws IOException {
        ApiService apiService = mock(ApiService.class);
        LedController ledController = new LedControllerImpl(apiService);

        ledController.setLed(3, "#f00");

        verify(apiService).setLight(3, "#f00", true);
        verifyNoMoreInteractions(apiService);
    }

    @Test
    public void turnOffAllLedsTurnsOffEveryLedOfOwnGroup() throws IOException {
        ApiService apiService = mock(ApiService.class);
        when(apiService.getLights()).thenReturn(new JSONObject(LIGHTS_RESPONSE));
        LedController ledController = new LedControllerImpl(apiService);

        ledController.turnOffAllLeds();

        verify(apiService).getLights();
        verify(apiService).setLight(1, "#000", false);
        verify(apiService).setLight(3, "#fff", false);
        verifyNoMoreInteractions(apiService);
    }

    @Test
    public void turnOffAllLedsDoesNothingWhenGroupHasNoLeds() throws IOException {
        ApiService apiService = mock(ApiService.class);
        when(apiService.getLights()).thenReturn(new JSONObject("{\"lights\": []}"));
        LedController ledController = new LedControllerImpl(apiService);

        ledController.turnOffAllLeds();

        verify(apiService).getLights();
        verifyNoMoreInteractions(apiService);
    }
}
