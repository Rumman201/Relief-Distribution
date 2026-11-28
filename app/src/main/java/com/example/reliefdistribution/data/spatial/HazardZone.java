package com.example.reliefdistribution.data.spatial;

import androidx.annotation.NonNull;

import java.util.Objects;

/**
 * Version 2.0 Disaster Hazard Zone Primitive.
 * Models geographical disaster hazard boundaries (flood inundation, blocked bridges, landslides)
 * to prevent field relief distributors from routing into danger zones.
 */
public final class HazardZone {

    public enum HazardType {
        FLOOD,
        MUDSLIDE,
        BRIDGE_COLLAPSE,
        ROAD_BLOCKED,
        CYCLONE_SURGE
    }

    public enum Severity {
        LOW,
        MEDIUM,
        HIGH,
        CRITICAL
    }

    private static final double EARTH_RADIUS_METERS = 6371000.0;

    private final String zoneId;
    private final String zoneName;
    private final HazardType hazardType;
    private final Severity severity;
    private final double centerLatitude;
    private final double centerLongitude;
    private final double radiusMeters;
    private final boolean active;
    private final long reportedAt;

    public HazardZone(@NonNull String zoneId,
                      @NonNull String zoneName,
                      @NonNull HazardType hazardType,
                      @NonNull Severity severity,
                      double centerLatitude,
                      double centerLongitude,
                      double radiusMeters,
                      boolean active,
                      long reportedAt) {
        this.zoneId = Objects.requireNonNull(zoneId, "zoneId cannot be null");
        this.zoneName = Objects.requireNonNull(zoneName, "zoneName cannot be null");
        this.hazardType = Objects.requireNonNull(hazardType, "hazardType cannot be null");
        this.severity = Objects.requireNonNull(severity, "severity cannot be null");
        this.centerLatitude = centerLatitude;
        this.centerLongitude = centerLongitude;
        this.radiusMeters = Math.max(10.0, radiusMeters);
        this.active = active;
        this.reportedAt = reportedAt;
    }

    @NonNull
    public String getZoneId() {
        return zoneId;
    }

    @NonNull
    public String getZoneName() {
        return zoneName;
    }

    @NonNull
    public HazardType getHazardType() {
        return hazardType;
    }

    @NonNull
    public Severity getSeverity() {
        return severity;
    }

    public double getCenterLatitude() {
        return centerLatitude;
    }

    public double getCenterLongitude() {
        return centerLongitude;
    }

    public double getRadiusMeters() {
        return radiusMeters;
    }

    public boolean isActive() {
        return active;
    }

    public long getReportedAt() {
        return reportedAt;
    }

    /**
     * Calculates the great-circle distance from this hazard center to target coordinates in meters
     * using the Haversine formula.
     */
    public double distanceTo(double latitude, double longitude) {
        double dLat = Math.toRadians(latitude - centerLatitude);
        double dLon = Math.toRadians(longitude - centerLongitude);

        double lat1 = Math.toRadians(centerLatitude);
        double lat2 = Math.toRadians(latitude);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.sin(dLon / 2) * Math.sin(dLon / 2) * Math.cos(lat1) * Math.cos(lat2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_METERS * c;
    }

    /**
     * Checks if given coordinates fall inside this active hazard zone.
     */
    public boolean containsCoordinate(double latitude, double longitude) {
        if (!active) {
            return false;
        }
        return distanceTo(latitude, longitude) <= radiusMeters;
    }
}
