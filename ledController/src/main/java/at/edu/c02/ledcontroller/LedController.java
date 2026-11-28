package at.edu.c02.ledcontroller;

import org.json.JSONObject;

import java.io.IOException;
import java.time.LocalDateTime;

public interface LedController {
    void demo() throws IOException;

    JSONObject[] getGroupLeds() throws IOException;

    JSONObject getLight(int id) throws IOException;

    void setLed(int id, String color) throws IOException;

    void turnOffAllLeds() throws IOException;

    void spinningLed(String color, int turns) throws IOException, InterruptedException;

    void spinningWheel(int steps) throws IOException, InterruptedException;

    void showTime(LocalDateTime time) throws IOException;

    void deleteLed(int id) throws IOException;
}
