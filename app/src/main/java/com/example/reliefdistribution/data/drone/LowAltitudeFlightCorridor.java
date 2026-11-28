package com.example.reliefdistribution.data.drone;

import androidx.annotation.NonNull;

import com.example.reliefdistribution.data.spatial.GeoCoordinate;

import java.util.Objects;

/**
 * Version 3.0 Low-Altitude Safe Aerial Transit Corridor.
 * Defines a dedicated safe 3D airway tube through which disaster relief UAVs navigate,
 * guaranteeing deconfliction with ground obstacles, radio towers, and manned aviation.
 */
public final class LowAltitudeFlightCorridor {

    private final String corridorId;
    private final String corridorName;
    private final GeoCoordinate waypointStart;
    private final GeoCoordinate waypointEnd;
    private final double corridorWidthMeters;
    private final double minSafeAltitudeAglMeters;
    private final double maxSafeAltitudeAglMeters;
    private final boolean bidirectional;

    public LowAltitudeFlightCorridor(@NonNull String corridorId,
                                     @NonNull String corridorName,
                                     @NonNull GeoCoordinate waypointStart,
                                     @NonNull GeoCoordinate waypointEnd,
                                     double corridorWidthMeters,
                                     double minSafeAltitudeAglMeters,
                                     double maxSafeAltitudeAglMeters,
                                     boolean bidirectional) {
        this.corridorId = Objects.requireNonNull(corridorId, "corridorId cannot be null");
        this.corridorName = Objects.requireNonNull(corridorName, "corridorName cannot be null");
        this.waypointStart = Objects.requireNonNull(waypointStart, "waypointStart cannot be null");
        this.waypointEnd = Objects.requireNonNull(waypointEnd, "waypointEnd cannot be null");
        this.corridorWidthMeters = Math.max(20.0, corridorWidthMeters);
        this.minSafeAltitudeAglMeters = Math.max(30.0, minSafeAltitudeAglMeters);
        this.maxSafeAltitudeAglMeters = Math.max(minSafeAltitudeAglMeters + 20.0, maxSafeAltitudeAglMeters);
        this.bidirectional = bidirectional;
    }

    @NonNull
    public String getCorridorId() {
        return corridorId;
    }

    @NonNull
    public String getCorridorName() {
        return corridorName;
    }

    @NonNull
    public GeoCoordinate getWaypointStart() {
        return waypointStart;
    }

    @NonNull
    public GeoCoordinate getWaypointEnd() {
        return waypointEnd;
    }

    public double getCorridorWidthMeters() {
        return corridorWidthMeters;
    }

    public double getMinSafeAltitudeAglMeters() {
        return minSafeAltitudeAglMeters;
    }

    public double getMaxSafeAltitudeAglMeters() {
        return maxSafeAltitudeAglMeters;
    }

    public boolean isBidirectional() {
        return bidirectional;
    }

    public double getCorridorLengthMeters() {
        return waypointStart.distanceTo(waypointEnd);
    }
}
