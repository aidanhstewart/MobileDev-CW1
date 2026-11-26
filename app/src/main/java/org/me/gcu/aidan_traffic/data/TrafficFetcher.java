package org.me.gcu.aidan_traffic.data;

import android.util.Log;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Downloads DATEX II publication XML using Basic-style credentials.
 * Network work is intended to run on a background executor (not the UI thread).
 */
public class TrafficFetcher {
    private static final String TAG = "TrafficFetcher";

    public static final String UNPLANNED_URL =
            "https://datex2.trafficscotland.org/rest/2.3/publications/UnplannedEvents/Content.xml";
    public static final String ROADWORKS_URL =
            "https://datex2.trafficscotland.org/rest/2.3/publications/CurrentRoadworks/Content.xml";

    private final String clientId;
    private final String clientKey;

    public TrafficFetcher(String clientId, String clientKey) {
        this.clientId = clientId == null ? "" : clientId.trim();
        this.clientKey = clientKey == null ? "" : clientKey.trim();
    }

    public boolean hasRealCredentials() {
        return !clientId.isEmpty()
                && !clientKey.isEmpty()
                && !clientId.equalsIgnoreCase("YOUR_ID_HERE")
                && !clientKey.equalsIgnoreCase("YOUR_KEY_HERE");
    }

    public String download(String urlString) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setConnectTimeout(30000);
        // CurrentRoadworks can be >1MB
        connection.setReadTimeout(90000);
        connection.setRequestMethod("GET");

        // Coursework skeleton style: Authorization = Base64(clientId:clientKey)
        // (Traffic Scotland also accepts the "Basic " prefix; both work with these credentials.)
        String token = Base64.getEncoder()
                .encodeToString((clientId + ":" + clientKey).getBytes(StandardCharsets.UTF_8));
        connection.setRequestProperty("Authorization", token);
        connection.setRequestProperty("Accept", "application/xml, text/xml, */*");

        int code = connection.getResponseCode();
        InputStream stream = code >= 200 && code < 300
                ? connection.getInputStream()
                : connection.getErrorStream();

        String body = readFully(stream);
        connection.disconnect();

        if (code < 200 || code >= 300) {
            Log.e(TAG, "HTTP " + code + " for " + urlString);
            throw new IOException("HTTP " + code + " downloading " + urlString);
        }
        return body;
    }

    private String readFully(InputStream stream) throws IOException {
        if (stream == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line).append('\n');
            }
        }
        return builder.toString();
    }
}
