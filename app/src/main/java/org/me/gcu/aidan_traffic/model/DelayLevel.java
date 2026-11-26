package org.me.gcu.aidan_traffic.model;

/**
 * Colour-coding helper for roadworks delay duration.
 */
public enum DelayLevel {
    NONE,
    SHORT,
    LONG;

    public static DelayLevel fromDelaysType(String delaysType) {
        if (delaysType == null || delaysType.isEmpty()) {
            return NONE;
        }
        String normalised = delaysType.trim().toLowerCase();
        if (normalised.contains("long")) {
            return LONG;
        }
        if (normalised.contains("delay")) {
            return SHORT;
        }
        return NONE;
    }
}
