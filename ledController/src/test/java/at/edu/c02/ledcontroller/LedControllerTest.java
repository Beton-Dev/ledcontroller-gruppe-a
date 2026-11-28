package at.edu.c02.ledcontroller;

import org.json.JSONObject;
import org.junit.Test;

import org.mockito.InOrder;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.anyBoolean;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;


public class LedControllerTest {

    /**
     * LedControllerImpl that does not really wait, but records every pause.
     */
    private static class NoWaitLedController extends LedControllerImpl {
        final List<Long> pauses = new ArrayList<>();

        NoWaitLedController(ApiService apiService) {
            super(apiService);
        }

        @Override
        protected void pause(long millis) {
            pauses.add(millis);
        }
    }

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

    @Test
    public void spinningLedTurnsOffAllThenSpinsThroughLedsThenTurnsOffAll() throws Exception {
        ApiService apiService = mock(ApiService.class);
        when(apiService.getLights()).thenReturn(new JSONObject(LIGHTS_RESPONSE));
        NoWaitLedController ledController = new NoWaitLedController(apiService);

        ledController.spinningLed("#f00", 1);

        InOrder inOrder = inOrder(apiService);
        // first all group LEDs are turned off
        inOrder.verify(apiService).setLight(1, "#000", false);
        inOrder.verify(apiService).setLight(3, "#fff", false);
        // then LED by LED: on in the given color, after 1s off again, next LED on
        inOrder.verify(apiService).setLight(1, "#f00", true);
        inOrder.verify(apiService).setLight(1, "#f00", false);
        inOrder.verify(apiService).setLight(3, "#f00", true);
        inOrder.verify(apiService).setLight(3, "#f00", false);
        // at the end all group LEDs are turned off
        inOrder.verify(apiService).setLight(1, "#000", false);
        inOrder.verify(apiService).setLight(3, "#fff", false);
        assertEquals(Arrays.asList(1000L, 1000L), ledController.pauses);
    }

    @Test
    public void spinningLedRunsGivenNumberOfTurns() throws Exception {
        ApiService apiService = mock(ApiService.class);
        when(apiService.getLights()).thenReturn(new JSONObject(LIGHTS_RESPONSE));
        NoWaitLedController ledController = new NoWaitLedController(apiService);

        ledController.spinningLed("#f00", 3);

        verify(apiService, times(3)).setLight(1, "#f00", true);
        verify(apiService, times(3)).setLight(3, "#f00", true);
        verify(apiService, never()).setLight(eq(2), anyString(), eq(true));
        assertEquals(6, ledController.pauses.size());
    }

    @Test
    public void spinningLedWithZeroTurnsOnlyTurnsOffAllLeds() throws Exception {
        ApiService apiService = mock(ApiService.class);
        when(apiService.getLights()).thenReturn(new JSONObject(LIGHTS_RESPONSE));
        NoWaitLedController ledController = new NoWaitLedController(apiService);

        ledController.spinningLed("#f00", 0);

        verify(apiService, never()).setLight(anyInt(), anyString(), eq(true));
        assertEquals(0, ledController.pauses.size());
    }

    private static final String WHEEL_RESPONSE = "{\"lights\": ["
            + "{\"id\": 1, \"color\": \"#f00\", \"on\": true, \"groupByGroup\": {\"name\": \"A\"}},"
            + "{\"id\": 2, \"color\": \"#0f0\", \"on\": true, \"groupByGroup\": {\"name\": \"A\"}},"
            + "{\"id\": 9, \"color\": \"#00f\", \"on\": true, \"groupByGroup\": {\"name\": \"B\"}},"
            + "{\"id\": 3, \"color\": \"#ff0\", \"on\": false, \"groupByGroup\": {\"name\": \"A\"}}"
            + "]}";

    @Test
    public void spinningWheelMovesEveryLedOnePlaceClockwisePerStep() throws Exception {
        ApiService apiService = mock(ApiService.class);
        when(apiService.getLights()).thenReturn(new JSONObject(WHEEL_RESPONSE));
        NoWaitLedController ledController = new NoWaitLedController(apiService);

        ledController.spinningWheel(2);

        InOrder inOrder = inOrder(apiService);
        // red-green-yellow -> after 1 step: yellow-red-green
        inOrder.verify(apiService).setLight(1, "#ff0", false);
        inOrder.verify(apiService).setLight(2, "#f00", true);
        inOrder.verify(apiService).setLight(3, "#0f0", true);
        // -> after 2 steps: green-yellow-red
        inOrder.verify(apiService).setLight(1, "#0f0", true);
        inOrder.verify(apiService).setLight(2, "#ff0", false);
        inOrder.verify(apiService).setLight(3, "#f00", true);
        verify(apiService, never()).setLight(eq(9), anyString(), anyBoolean());
        assertEquals(Arrays.asList(1000L, 1000L), ledController.pauses);
    }

    @Test
    public void spinningWheelReadsLedsOnlyOnce() throws Exception {
        ApiService apiService = mock(ApiService.class);
        when(apiService.getLights()).thenReturn(new JSONObject(WHEEL_RESPONSE));
        NoWaitLedController ledController = new NoWaitLedController(apiService);

        ledController.spinningWheel(4);

        verify(apiService, times(1)).getLights();
        verify(apiService, times(12)).setLight(anyInt(), anyString(), anyBoolean());
        assertEquals(4, ledController.pauses.size());
    }

    @Test
    public void spinningWheelWithZeroStepsChangesNothing() throws Exception {
        ApiService apiService = mock(ApiService.class);
        when(apiService.getLights()).thenReturn(new JSONObject(WHEEL_RESPONSE));
        NoWaitLedController ledController = new NoWaitLedController(apiService);

        ledController.spinningWheel(0);

        verify(apiService, never()).setLight(anyInt(), anyString(), anyBoolean());
        assertEquals(0, ledController.pauses.size());
    }

    @Test
    public void deleteLedCallsDeleteLight() throws IOException {
        ApiService apiService = mock(ApiService.class);
        LedController ledController = new LedControllerImpl(apiService);

        ledController.deleteLed(4);

        verify(apiService).deleteLight(4);
        verifyNoMoreInteractions(apiService);
    }
}
