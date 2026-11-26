package org.me.gcu.aidan_traffic.model;

import java.io.Serializable;
import java.util.Locale;

/**
 * Domain model for one DATEX II situation / situationRecord.
 */
public class Situation implements Serializable {
    private String id;
    private String recordType;
    private SituationCategory category;
    private String description;
    private String probability;
    private String validityStatus;
    private String startTime;
    private String endTime;
    private String impactSummary;
    private String delaysType;
    private DelayLevel delayLevel = DelayLevel.NONE;
    private String managementType;
    private String roadName;
    private String direction;
    private double fromLat = Double.NaN;
    private double fromLon = Double.NaN;
    private double toLat = Double.NaN;
    private double toLon = Double.NaN;
    private String fromLabel;
    private String toLabel;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRecordType() {
        return recordType;
    }

    public void setRecordType(String recordType) {
        this.recordType = recordType;
    }

    public SituationCategory getCategory() {
        return category;
    }

    public void setCategory(SituationCategory category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getProbability() {
        return probability;
    }

    public void setProbability(String probability) {
        this.probability = probability;
    }

    public String getValidityStatus() {
        return validityStatus;
    }

    public void setValidityStatus(String validityStatus) {
        this.validityStatus = validityStatus;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getImpactSummary() {
        return impactSummary;
    }

    public void setImpactSummary(String impactSummary) {
        this.impactSummary = impactSummary;
    }

    public String getDelaysType() {
        return delaysType;
    }

    public void setDelaysType(String delaysType) {
        this.delaysType = delaysType;
        this.delayLevel = DelayLevel.fromDelaysType(delaysType);
    }

    public DelayLevel getDelayLevel() {
        return delayLevel;
    }

    public String getManagementType() {
        return managementType;
    }

    public void setManagementType(String managementType) {
        this.managementType = managementType;
    }

    public String getRoadName() {
        return roadName;
    }

    public void setRoadName(String roadName) {
        this.roadName = roadName;
    }

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }

    public double getFromLat() {
        return fromLat;
    }

    public void setFromLat(double fromLat) {
        this.fromLat = fromLat;
    }

    public double getFromLon() {
        return fromLon;
    }

    public void setFromLon(double fromLon) {
        this.fromLon = fromLon;
    }

    public double getToLat() {
        return toLat;
    }

    public void setToLat(double toLat) {
        this.toLat = toLat;
    }

    public double getToLon() {
        return toLon;
    }

    public void setToLon(double toLon) {
        this.toLon = toLon;
    }

    public String getFromLabel() {
        return fromLabel;
    }

    public void setFromLabel(String fromLabel) {
        this.fromLabel = fromLabel;
    }

    public String getToLabel() {
        return toLabel;
    }

    public void setToLabel(String toLabel) {
        this.toLabel = toLabel;
    }

    public boolean hasLocation() {
        return hasFromPoint() || hasToPoint();
    }

    private boolean hasFromPoint() {
        return Double.isFinite(fromLat) && Double.isFinite(fromLon);
    }

    private boolean hasToPoint() {
        return Double.isFinite(toLat) && Double.isFinite(toLon);
    }

    public double getCentreLat() {
        if (hasFromPoint() && hasToPoint()) {
            return (fromLat + toLat) / 2.0;
        }
        if (hasFromPoint()) {
            return fromLat;
        }
        return toLat;
    }

    public double getCentreLon() {
        if (hasFromPoint() && hasToPoint()) {
            return (fromLon + toLon) / 2.0;
        }
        if (hasFromPoint()) {
            return fromLon;
        }
        return toLon;
    }

    public String getDisplayType() {
        if (managementType != null && !managementType.isEmpty()) {
            return pretty(managementType);
        }
        if (recordType != null && !recordType.isEmpty()) {
            return pretty(recordType);
        }
        return category == SituationCategory.ROADWORKS ? "Roadworks" : "Incident";
    }

    public String getShortTitle() {
        String road = roadName != null && !roadName.isEmpty() ? roadName : "Unknown road";
        return getDisplayType() + " · " + road;
    }

    private static String pretty(String raw) {
        String spaced = raw.replaceAll("([a-z])([A-Z])", "$1 $2");
        if (spaced.isEmpty()) {
            return raw;
        }
        return spaced.substring(0, 1).toUpperCase(Locale.UK) + spaced.substring(1);
    }

    /**
     * Infer a road code (A74, M8, etc.) from description / junction labels.
     */
    public void inferRoadNameIfMissing() {
        if (roadName != null && !roadName.isEmpty()) {
            return;
        }
        String source = ((fromLabel == null ? "" : fromLabel) + " "
                + (toLabel == null ? "" : toLabel) + " "
                + (description == null ? "" : description)).toUpperCase(Locale.UK);
        java.util.regex.Matcher matcher = java.util.regex.Pattern
                .compile("\\b([AM]\\d+[A-Z]?(?:\\([A-Z]\\))?)\\b")
                .matcher(source);
        if (matcher.find()) {
            roadName = matcher.group(1);
        }
    }
}
