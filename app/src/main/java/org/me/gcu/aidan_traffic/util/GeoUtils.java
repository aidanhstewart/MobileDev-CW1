package org.me.gcu.aidan_traffic.util;

/**
 * Simple geographic helpers (Haversine distance).
 */
public final class GeoUtils {
    private GeoUtils() {
    }

    /** Default reference point: Glasgow city centre (coursework allows a fixed location). */
    public static final double DEFAULT_LAT = 55.8642;
    public static final double DEFAULT_LON = -4.2518;

    /** Emulators often report a US default location — ignore those for distance filtering. */
    public static boolean isPlausibleUkLocation(double lat, double lon) {
        return Double.isFinite(lat) && Double.isFinite(lon)
                && lat >= 49.0 && lat <= 61.5
                && lon >= -9.0 && lon <= 2.5;
    }

    public static double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        final double earthRadiusKm = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadiusKm * c;
    }
}
