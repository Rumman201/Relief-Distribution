package com.example.reliefdistribution.data.drone;

import androidx.annotation.NonNull;

import com.example.reliefdistribution.data.spatial.GeoCoordinate;

import java.util.Objects;

/**
 * Version 3.0 3D Geofenced Aerial No-Fly Zone Primitive.
 * Models low-altitude airspace restrictions (e.g. airport approach paths,
 * high-voltage electrical grid corridors, active wildfire smoke perimeters, military safety zones)
 * with distinct 3D ceiling and floor altitudes.
 */
public final class DroneNoFlyZone {

    public enum RestrictionReason {
        AIRPORT_SURFACE_ZONE,
        HIGH_VOLTAGE_TRANSMISSION_GRID,
        WILDFIRE_SMOKE_COLUMN,
        HOSPITAL_HELIPAD_CORRIDOR,
        MILITARY_RESTRICTION
    }

    private final String zoneId;
    private final String name;
    private final RestrictionReason reason;
    private final GeoCoordinate centerPoint;
    private final double radiusMeters;
    private final double floorAltitudeAglMeters;
    private final double ceilingAltitudeAglMeters;
    private final boolean active;

    public DroneNoFlyZone(@NonNull String zoneId,
                          @NonNull String name,
                          @NonNull RestrictionReason reason,
                          @NonNull GeoCoordinate centerPoint,
                          double radiusMeters,
                          double floorAltitudeAglMeters,
                          double ceilingAltitudeAglMeters,
                          boolean active) {
        this.zoneId = Objects.requireNonNull(zoneId, "zoneId cannot be null");
        this.name = Objects.requireNonNull(name, "name cannot be null");
        this.reason = Objects.requireNonNull(reason, "reason cannot be null");
        this.centerPoint = Objects.requireNonNull(centerPoint, "centerPoint cannot be null");
        this.radiusMeters = Math.max(10.0, radiusMeters);
        this.floorAltitudeAglMeters = Math.max(0.0, floorAltitudeAglMeters);
        this.ceilingAltitudeAglMeters = Math.max(floorAltitudeAglMeters + 10.0, ceilingAltitudeAglMeters);
        this.active = active;
    }

    @NonNull
    public String getZoneId() {
        return zoneId;
    }

    @NonNull
    public String getName() {
        return name;
    }

    @NonNull
    public RestrictionReason getReason() {
        return reason;
    }

    @NonNull
    public GeoCoordinate getCenterPoint() {
        return centerPoint;
    }

    public double getRadiusMeters() {
        return radiusMeters;
    }

    public double getFloorAltitudeAglMeters() {
        return floorAltitudeAglMeters;
    }

    public double getCeilingAltitudeAglMeters() {
        return ceilingAltitudeAglMeters;
    }

    public boolean isActive() {
        return active;
    }

    /**
     * Checks if a 3D coordinate encroaches within this active restricted airspace cylinder.
     */
    public boolean conflictsWith(@NonNull GeoCoordinate position, double altitudeAglMeters) {
        if (!active) {
            return false;
        }

        // 1. Altitude vertical envelope check
        if (altitudeAglMeters < floorAltitudeAglMeters || altitudeAglMeters > ceilingAltitudeAglMeters) {
            return false;
        }

        // 2. Horizontal cylindrical ground distance check
        double groundDist = centerPoint.distanceTo(position);
        return groundDist <= radiusMeters;
    }

    /**
     * Checks if a direct 3D flight trajectory from start to end at altitude intersects this cylinder.
     */
    public boolean intersectsFlightTrajectory(@NonNull GeoCoordinate start,
                                              @NonNull GeoCoordinate end,
                                              double flightAltitudeAglMeters) {
        if (!active) {
            return false;
        }

        if (flightAltitudeAglMeters < floorAltitudeAglMeters || flightAltitudeAglMeters > ceilingAltitudeAglMeters) {
            return false;
        }

        return distancePointToSegment(centerPoint, start, end) <= radiusMeters;
    }

    private static double distancePointToSegment(GeoCoordinate pt, GeoCoordinate segA, GeoCoordinate segB) {
        double latP = pt.getLatitude();
        double lonP = pt.getLongitude();
        double latA = segA.getLatitude();
        double lonA = segA.getLongitude();
        double latB = segB.getLatitude();
        double lonB = segB.getLongitude();

        double dx = lonB - lonA;
        double dy = latB - latA;
        double segLengthSq = dx * dx + dy * dy;

        if (segLengthSq < 1e-12) {
            return pt.distanceTo(segA);
        }

        double t = ((lonP - lonA) * dx + (latP - latA) * dy) / segLengthSq;
        t = Math.max(0.0, Math.min(1.0, t));

        GeoCoordinate proj = new GeoCoordinate(latA + t * dy, lonA + t * dx);
        return pt.distanceTo(proj);
    }
}
