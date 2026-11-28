package com.example.reliefdistribution.data.spatial;

import androidx.annotation.NonNull;

import java.util.Objects;

/**
 * Version 2.0 Route Waypoint Segment.
 * Models a single leg of a disaster relief distribution route between two waypoints,
 * tracking ground distance, bearing, estimated travel time, and safety status.
 */
public final class RouteSegment {

    private final GeoCoordinate startPoint;
    private final GeoCoordinate endPoint;
    private final double distanceMeters;
    private final double initialBearingDegrees;
    private final long estimatedTravelTimeSeconds;
    private final String hazardWarning;
    private final boolean isHazardDetour;

    public RouteSegment(@NonNull GeoCoordinate startPoint,
                        @NonNull GeoCoordinate endPoint,
                        double speedMetersPerSecond,
                        @NonNull String hazardWarning,
                        boolean isHazardDetour) {
        this.startPoint = Objects.requireNonNull(startPoint, "startPoint cannot be null");
        this.endPoint = Objects.requireNonNull(endPoint, "endPoint cannot be null");
        this.distanceMeters = startPoint.distanceTo(endPoint);
        this.initialBearingDegrees = startPoint.initialBearingTo(endPoint);
        double speed = speedMetersPerSecond > 0.1 ? speedMetersPerSecond : 11.11; // default ~40 km/h
        this.estimatedTravelTimeSeconds = Math.round(this.distanceMeters / speed);
        this.hazardWarning = Objects.requireNonNull(hazardWarning, "hazardWarning cannot be null");
        this.isHazardDetour = isHazardDetour;
    }

    @NonNull
    public GeoCoordinate getStartPoint() {
        return startPoint;
    }

    @NonNull
    public GeoCoordinate getEndPoint() {
        return endPoint;
    }

    public double getDistanceMeters() {
        return distanceMeters;
    }

    public double getInitialBearingDegrees() {
        return initialBearingDegrees;
    }

    public long getEstimatedTravelTimeSeconds() {
        return estimatedTravelTimeSeconds;
    }

    @NonNull
    public String getHazardWarning() {
        return hazardWarning;
    }

    public boolean isHazardDetour() {
        return isHazardDetour;
    }

    @NonNull
    @Override
    public String toString() {
        return "RouteSegment{" +
                "from=" + startPoint +
                ", to=" + endPoint +
                ", dist=" + Math.round(distanceMeters) + "m" +
                ", bearing=" + Math.round(initialBearingDegrees) + "°" +
                (isHazardDetour ? " [DETOUR: " + hazardWarning + "]" : "") +
                '}';
    }
}
