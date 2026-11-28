package at.edu.c02.ledcontroller;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * This class should handle all HTTP communication with the server.
 * Each method here should correspond to an API call, accept the correct parameters and return the response.
 * Do not implement any other logic here - the ApiService will be mocked to unit test the logic without needing a server.
 */
public class ApiServiceImpl implements ApiService {
    private static final String BASE_URL = "https://campus02-led-server.vercel.app/api/rest/";
    private static final String GROUP_KEY = "Todo";

    /**
     * This method calls the `GET /getLights` endpoint and returns the response.
     *
     * @return `getLights` response JSON object
     * @throws IOException Throws if the request could not be completed successfully
     */
    @Override
    public JSONObject getLights() throws IOException
    {
        return get("getLights");
    }

    @Override
    public JSONObject getLight(int id) throws IOException
    {
        return get("lights/" + id);
    }

    private JSONObject get(String endpoint) throws IOException
    {
        // Connect to the server
        URL url = new URL(BASE_URL + endpoint);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        // and send a GET request
        connection.setRequestMethod("GET");
        connection.setRequestProperty("X-LED-Group-Key", GROUP_KEY);
        // Read the response code
        int responseCode = connection.getResponseCode();
        if(responseCode != HttpURLConnection.HTTP_OK) {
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
            return new JSONObject(sb.toString());
        }
    }
}
