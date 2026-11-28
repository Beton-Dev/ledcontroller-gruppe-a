package at.edu.c02.ledcontroller;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * This class should handle all HTTP communication with the server.
 * Each method here should correspond to an API call, accept the correct parameters and return the response.
 * Do not implement any other logic here - the ApiService will be mocked to unit test the logic without needing a server.
 */
public class ApiServiceImpl implements ApiService {
    private static final String BASE_URL = "https://campus02-led-server.vercel.app/api/rest/";

    /**
     * This method calls the `GET /getLights` endpoint and returns the response.
     *
     * @return `getLights` response JSON object
     * @throws IOException Throws if the request could not be completed successfully
     */
    @Override
    public JSONObject getLights() throws IOException
    {
        return request("GET", "getLights", null);
    }

    @Override
    public JSONObject getLight(int id) throws IOException
    {
        return request("GET", "lights/" + id, null);
    }

    @Override
    public JSONObject setLight(int id, String color, boolean state) throws IOException
    {
        JSONObject body = new JSONObject();
        body.put("id", id);
        body.put("color", color);
        body.put("state", state);
        return request("PUT", "setLight", body);
    }

    @Override
    public JSONObject deleteLight(int id) throws IOException
    {
        return request("DELETE", "lights/" + id, null);
    }

    private JSONObject request(String method, String endpoint, JSONObject body) throws IOException
    {
        // Connect to the server
        URL url = new URL(BASE_URL + endpoint);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        // and send the request with the given method
        connection.setRequestMethod(method);
        if (!"GET".equals(method)) {
            // Write access (PUT, DELETE): authenticate with the group key
            connection.setRequestProperty("X-LED-Group-Key", GroupKey.read());
        }
        if (body != null) {
            // Send the request body as JSON
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);
            try (OutputStream os = connection.getOutputStream()) {
                os.write(body.toString().getBytes(StandardCharsets.UTF_8));
            }
        }
        // Read the response code
        int responseCode = connection.getResponseCode();
        if(responseCode < 200 || responseCode >= 300) {
            // Something went wrong with the request
            throw new IOException("Error: " + endpoint + " request failed with response code " + responseCode);
        }

        // The request was successful, read the response
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
            // Save the response in this StringBuilder
            StringBuilder sb = new StringBuilder();

            int character;
            // Read the response, character by character. The response ends when we read -1.
            while((character = reader.read()) != -1) {
                sb.append((char) character);
            }

            // Convert response into a json object
            // A response without body (e.g. 204 No Content) becomes an empty json object
            String text = sb.toString().trim();
            return text.isEmpty() ? new JSONObject() : new JSONObject(text);
        }
    }
}
