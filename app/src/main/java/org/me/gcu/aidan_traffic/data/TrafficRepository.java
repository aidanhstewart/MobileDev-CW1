package org.me.gcu.aidan_traffic.data;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.util.Log;

import org.me.gcu.aidan_traffic.model.Situation;
import org.me.gcu.aidan_traffic.model.SituationCategory;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads, caches and parses Traffic Scotland feeds.
 * Offline path: last good cache, then bundled sample assets.
 */
public class TrafficRepository {
    private static final String TAG = "TrafficRepository";
    private static final String CACHE_INCIDENTS = "cache_unplanned.xml";
    private static final String CACHE_ROADWORKS = "cache_roadworks.xml";

    private final Context appContext;
    private final TrafficFetcher fetcher;
    private final DatexXmlParser parser = new DatexXmlParser();

    public TrafficRepository(Context context, String clientId, String clientKey) {
        this.appContext = context.getApplicationContext();
        this.fetcher = new TrafficFetcher(clientId, clientKey);
    }

    public static class LoadResult {
        public final List<Situation> situations;
        public final String sourceMessage;
        public final boolean fromNetwork;

        public LoadResult(List<Situation> situations, String sourceMessage, boolean fromNetwork) {
            this.situations = situations;
            this.sourceMessage = sourceMessage;
            this.fromNetwork = fromNetwork;
        }
    }

    public LoadResult loadAll() throws Exception {
        List<Situation> all = new ArrayList<>();
        boolean networkUsed = false;
        String message;

        String incidentXml;
        String roadworksXml;

        if (fetcher.hasRealCredentials()) {
            if (!isOnline()) {
                incidentXml = readCacheOrAsset(CACHE_INCIDENTS, "unplanned_sample.xml");
                roadworksXml = readCacheOrAsset(CACHE_ROADWORKS, "roadworks_sample.xml");
                message = "No internet — showing cached/sample Traffic Scotland data";
            } else {
                try {
                    incidentXml = fetcher.download(TrafficFetcher.UNPLANNED_URL);
                    roadworksXml = fetcher.download(TrafficFetcher.ROADWORKS_URL);
                    writeCache(CACHE_INCIDENTS, incidentXml);
                    writeCache(CACHE_ROADWORKS, roadworksXml);
                    networkUsed = true;
                    message = "Live Traffic Scotland data";
                } catch (IOException networkError) {
                    Log.w(TAG, "Network failed, trying cache/assets", networkError);
                    incidentXml = readCacheOrAsset(CACHE_INCIDENTS, "unplanned_sample.xml");
                    roadworksXml = readCacheOrAsset(CACHE_ROADWORKS, "roadworks_sample.xml");
                    message = "Offline / cached data (download failed)";
                }
            }
        } else {
            incidentXml = readCacheOrAsset(CACHE_INCIDENTS, "unplanned_sample.xml");
            roadworksXml = readCacheOrAsset(CACHE_ROADWORKS, "roadworks_sample.xml");
            message = "Sample/cached data (add DATEX credentials in local.properties)";
        }

        all.addAll(parser.parse(incidentXml, SituationCategory.INCIDENT));
        all.addAll(parser.parse(roadworksXml, SituationCategory.ROADWORKS));
        return new LoadResult(all, message, networkUsed);
    }

    private boolean isOnline() {
        ConnectivityManager cm = (ConnectivityManager)
                appContext.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) {
            return true;
        }
        NetworkCapabilities caps = cm.getNetworkCapabilities(cm.getActiveNetwork());
        if (caps == null) {
            return false;
        }
        // Prefer validated internet; fall back to transport checks on older/odd emulator states.
        if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) {
            return true;
        }
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) && (
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                        || caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                        || caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        );
    }

    private void writeCache(String fileName, String xml) {
        File file = new File(appContext.getFilesDir(), fileName);
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(xml.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            Log.e(TAG, "Failed to write cache " + fileName, e);
        }
    }

    private String readCacheOrAsset(String cacheName, String assetName) throws IOException {
        File cache = new File(appContext.getFilesDir(), cacheName);
        if (cache.exists() && cache.length() > 0) {
            return readFile(cache);
        }
        return readAsset(assetName);
    }

    private String readFile(File file) throws IOException {
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line).append('\n');
            }
        }
        return builder.toString();
    }

    private String readAsset(String assetName) throws IOException {
        StringBuilder builder = new StringBuilder();
        try (InputStream in = appContext.getAssets().open(assetName);
             BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line).append('\n');
            }
        }
        return builder.toString();
    }
}
