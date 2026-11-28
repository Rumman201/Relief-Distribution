package com.example.reliefdistribution.data.spatial;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Version 2.0 Comprehensive Route Manifest.
 * Encapsulates an end-to-end navigational path for disaster distributors,
 * containing all sequential segments, total metrics, detour flags, and hazard warnings.
 */
public final class RouteManifest {

    private final String routeId;
    private final GeoCoordinate origin;
    private final GeoCoordinate destination;
    private final List<RouteSegment> segments;
    private final double totalDistanceMeters;
    private final long totalTravelTimeSeconds;
    private final boolean detourRequired;
    private final List<String> hazardWarnings;

    public RouteManifest(@NonNull String routeId,
                         @NonNull GeoCoordinate origin,
                         @NonNull GeoCoordinate destination,
                         @NonNull List<RouteSegment> segments,
                         boolean detourRequired,
                         @NonNull List<String> hazardWarnings) {
        this.routeId = Objects.requireNonNull(routeId, "routeId cannot be null");
        this.origin = Objects.requireNonNull(origin, "origin cannot be null");
        this.destination = Objects.requireNonNull(destination, "destination cannot be null");
        Objects.requireNonNull(segments, "segments cannot be null");
        this.segments = Collections.unmodifiableList(new ArrayList<>(segments));
        this.detourRequired = detourRequired;
        this.hazardWarnings = Collections.unmodifiableList(new ArrayList<>(
                Objects.requireNonNull(hazardWarnings, "hazardWarnings cannot be null")
        ));

        double sumDist = 0.0;
        long sumTime = 0;
        for (RouteSegment seg : this.segments) {
            sumDist += seg.getDistanceMeters();
            sumTime += seg.getEstimatedTravelTimeSeconds();
        }
        this.totalDistanceMeters = sumDist;
        this.totalTravelTimeSeconds = sumTime;
    }

    @NonNull
    public String getRouteId() {
        return routeId;
    }

    @NonNull
    public GeoCoordinate getOrigin() {
        return origin;
    }

    @NonNull
    public GeoCoordinate getDestination() {
        return destination;
    }

    @NonNull
    public List<RouteSegment> getSegments() {
        return segments;
    }

    public double getTotalDistanceMeters() {
        return totalDistanceMeters;
    }

    public long getTotalTravelTimeSeconds() {
        return totalTravelTimeSeconds;
    }

    public boolean isDetourRequired() {
        return detourRequired;
    }

    @NonNull
    public List<String> getHazardWarnings() {
        return hazardWarnings;
    }

    public int getSegmentCount() {
        return segments.size();
    }
}
