package at.edu.c02.ledcontroller;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

/**
 * This class should handle all HTTP communication with the server.
 * Each method here should correspond to an API call, accept the correct parameters and return the response.
 * Do not implement any other logic here - the ApiService will be mocked to unit test the logic without needing a server.
 */
public class ApiServiceImpl implements ApiService {
    private static final String BASE_URL = "https://campus02-led-server.vercel.app/api/rest/";
    private static final String GROUP_KEY_ENV = "LED_GROUP_KEY";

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

    private JSONObject request(String method, String endpoint, JSONObject body) throws IOException
    {
        // Connect to the server
        URL url = new URL(BASE_URL + endpoint);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        // and send the request with the given method
        connection.setRequestMethod(method);
        connection.setRequestProperty("X-LED-Group-Key", groupKey());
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

    private static String groupKey()
    {
        String key = System.getenv(GROUP_KEY_ENV);
        if (key == null || key.isBlank()) {
            key = readKeyFromEnvFile();
        }
        if (key == null || key.isBlank()) {
            throw new IllegalStateException(GROUP_KEY_ENV + " is not set (environment variable or .env file)");
        }
        return key;
    }

    /**
     * Looks for a `.env` file in the working directory and its parent directories.
     */
    private static String readKeyFromEnvFile()
    {
        Path dir = Path.of("").toAbsolutePath();
        while (dir != null) {
            Path envFile = dir.resolve(".env");
            if (Files.isRegularFile(envFile)) {
                try {
                    for (String line : Files.readAllLines(envFile)) {
                        String entry = line.trim().replaceFirst("^export\\s+", "");
                        if (entry.startsWith(GROUP_KEY_ENV + "=")) {
                            return entry.substring(GROUP_KEY_ENV.length() + 1).replaceAll("^\"|\"$", "");
                        }
                    }
                } catch (IOException e) {
                    return null;
                }
            }
            dir = dir.getParent();
        }
        return null;
    }
}
