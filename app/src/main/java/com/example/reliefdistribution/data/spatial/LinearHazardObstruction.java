package com.example.reliefdistribution.data.spatial;

import androidx.annotation.NonNull;

import java.util.Objects;

/**
 * Version 2.0 Linear Hazard Obstruction Primitive.
 * Models linear physical impediments to disaster relief delivery routes, such as:
 * - Collapsed bridges
 * - Landslide-severed roads
 * - Flash flood river crossings
 * - Downed high-voltage power lines
 * Provides segment-distance projection and route traversal collision detection.
 */
public final class LinearHazardObstruction {

    private final String obstructionId;
    private final String name;
    private final HazardZone.HazardType hazardType;
    private final HazardZone.Severity severity;
    private final GeoCoordinate startPoint;
    private final GeoCoordinate endPoint;
    private final double bufferMeters;
    private final boolean active;

    public LinearHazardObstruction(@NonNull String obstructionId,
                                   @NonNull String name,
                                   @NonNull HazardZone.HazardType hazardType,
                                   @NonNull HazardZone.Severity severity,
                                   @NonNull GeoCoordinate startPoint,
                                   @NonNull GeoCoordinate endPoint,
                                   double bufferMeters,
                                   boolean active) {
        this.obstructionId = Objects.requireNonNull(obstructionId, "obstructionId cannot be null");
        this.name = Objects.requireNonNull(name, "name cannot be null");
        this.hazardType = Objects.requireNonNull(hazardType, "hazardType cannot be null");
        this.severity = Objects.requireNonNull(severity, "severity cannot be null");
        this.startPoint = Objects.requireNonNull(startPoint, "startPoint cannot be null");
        this.endPoint = Objects.requireNonNull(endPoint, "endPoint cannot be null");
        this.bufferMeters = Math.max(5.0, bufferMeters);
        this.active = active;
    }

    @NonNull
    public String getObstructionId() {
        return obstructionId;
    }

    @NonNull
    public String getName() {
        return name;
    }

    @NonNull
    public HazardZone.HazardType getHazardType() {
        return hazardType;
    }

    @NonNull
    public HazardZone.Severity getSeverity() {
        return severity;
    }

    @NonNull
    public GeoCoordinate getStartPoint() {
        return startPoint;
    }

    @NonNull
    public GeoCoordinate getEndPoint() {
        return endPoint;
    }

    public double getBufferMeters() {
        return bufferMeters;
    }

    public boolean isActive() {
        return active;
    }

    /**
     * Calculates the shortest ground distance in meters from a given coordinate to this linear segment.
     */
    public double distanceToSegment(@NonNull GeoCoordinate point) {
        double latP = point.getLatitude();
        double lonP = point.getLongitude();
        double latA = startPoint.getLatitude();
        double lonA = startPoint.getLongitude();
        double latB = endPoint.getLatitude();
        double lonB = endPoint.getLongitude();

        double dx = lonB - lonA;
        double dy = latB - latA;
        double segLengthSq = dx * dx + dy * dy;

        if (segLengthSq < 1e-12) {
            return point.distanceTo(startPoint);
        }

        // Projection factor t on segment AB
        double t = ((lonP - lonA) * dx + (latP - latA) * dy) / segLengthSq;
        t = Math.max(0.0, Math.min(1.0, t));

        GeoCoordinate closestPoint = new GeoCoordinate(latA + t * dy, lonA + t * dx);
        return point.distanceTo(closestPoint);
    }

    /**
     * Checks if a point is within the hazardous buffer zone of this linear obstruction.
     */
    public boolean containsPoint(@NonNull GeoCoordinate point) {
        if (!active) {
            return false;
        }
        return distanceToSegment(point) <= bufferMeters;
    }

    /**
     * Determines whether a planned route segment (start -> end) intersects or encroaches
     * upon this linear hazard.
     */
    public boolean intersectsRouteSegment(@NonNull GeoCoordinate routeStart, @NonNull GeoCoordinate routeEnd) {
        if (!active) {
            return false;
        }

        // 1. Direct line-line crossing test
        if (doSegmentsCross(startPoint, endPoint, routeStart, routeEnd)) {
            return true;
        }

        // 2. Buffer distance checks
        if (distanceToSegment(routeStart) <= bufferMeters) return true;
        if (distanceToSegment(routeEnd) <= bufferMeters) return true;

        // Check if endpoints of obstruction are within buffer of route segment
        if (distancePointToSegment(startPoint, routeStart, routeEnd) <= bufferMeters) return true;
        if (distancePointToSegment(endPoint, routeStart, routeEnd) <= bufferMeters) return true;

        return false;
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

    private static boolean doSegmentsCross(GeoCoordinate a, GeoCoordinate b,
                                           GeoCoordinate c, GeoCoordinate d) {
        double ccw1 = ccw(a, c, d);
        double ccw2 = ccw(b, c, d);
        double ccw3 = ccw(a, b, c);
        double ccw4 = ccw(a, b, d);

        return (((ccw1 > 0 && ccw2 < 0) || (ccw1 < 0 && ccw2 > 0)) &&
                ((ccw3 > 0 && ccw4 < 0) || (ccw3 < 0 && ccw4 > 0)));
    }

    private static double ccw(GeoCoordinate a, GeoCoordinate b, GeoCoordinate c) {
        return (b.getLongitude() - a.getLongitude()) * (c.getLatitude() - a.getLatitude()) -
                (b.getLatitude() - a.getLatitude()) * (c.getLongitude() - a.getLongitude());
    }
}
