package com.example.reliefdistribution.data.spatial;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Version 2.0 Precision Hazard Polygon Primitive.
 * Represents an arbitrary polygonal disaster boundary (e.g., flood inundation zone,
 * wildfire spread perimeter, mudslide contour).
 * Utilizes Bounding Box pre-filtering and Ray-Casting Algorithm (Even-Odd rule)
 * for point containment, plus segment-intersection detection for route traversal safety.
 */
public final class HazardPolygon {

    private final String polygonId;
    private final String name;
    private final HazardZone.HazardType hazardType;
    private final HazardZone.Severity severity;
    private final List<GeoCoordinate> vertices;
    private final boolean active;

    // Pre-computed bounding box for O(1) rejection
    private final double minLat;
    private final double maxLat;
    private final double minLng;
    private final double maxLng;

    public HazardPolygon(@NonNull String polygonId,
                         @NonNull String name,
                         @NonNull HazardZone.HazardType hazardType,
                         @NonNull HazardZone.Severity severity,
                         @NonNull List<GeoCoordinate> vertices,
                         boolean active) {
        this.polygonId = Objects.requireNonNull(polygonId, "polygonId cannot be null");
        this.name = Objects.requireNonNull(name, "name cannot be null");
        this.hazardType = Objects.requireNonNull(hazardType, "hazardType cannot be null");
        this.severity = Objects.requireNonNull(severity, "severity cannot be null");
        Objects.requireNonNull(vertices, "vertices cannot be null");
        if (vertices.size() < 3) {
            throw new IllegalArgumentException("Hazard polygon must contain at least 3 vertices, got: " + vertices.size());
        }

        this.vertices = Collections.unmodifiableList(new ArrayList<>(vertices));
        this.active = active;

        // Compute axis-aligned bounding box (AABB)
        double minLa = Double.MAX_VALUE;
        double maxLa = -Double.MAX_VALUE;
        double minLn = Double.MAX_VALUE;
        double maxLn = -Double.MAX_VALUE;

        for (GeoCoordinate coord : this.vertices) {
            if (coord.getLatitude() < minLa) minLa = coord.getLatitude();
            if (coord.getLatitude() > maxLa) maxLa = coord.getLatitude();
            if (coord.getLongitude() < minLn) minLn = coord.getLongitude();
            if (coord.getLongitude() > maxLn) maxLn = coord.getLongitude();
        }

        this.minLat = minLa;
        this.maxLat = maxLa;
        this.minLng = minLn;
        this.maxLng = maxLn;
    }

    @NonNull
    public String getPolygonId() {
        return polygonId;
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
    public List<GeoCoordinate> getVertices() {
        return vertices;
    }

    public boolean isActive() {
        return active;
    }

    public double getMinLat() {
        return minLat;
    }

    public double getMaxLat() {
        return maxLat;
    }

    public double getMinLng() {
        return minLng;
    }

    public double getMaxLng() {
        return maxLng;
    }

    /**
     * Point-in-polygon containment check using Ray-Casting algorithm.
     * Evaluates horizontal ray casting eastward from point (lat, lng).
     */
    public boolean containsPoint(@NonNull GeoCoordinate point) {
        if (!active) {
            return false;
        }

        double ptLat = point.getLatitude();
        double ptLng = point.getLongitude();

        // 1. O(1) Bounding box pre-check
        if (ptLat < minLat || ptLat > maxLat || ptLng < minLng || ptLng > maxLng) {
            return false;
        }

        // 2. Ray-casting algorithm
        boolean inside = false;
        int n = vertices.size();
        for (int i = 0, j = n - 1; i < n; j = i++) {
            double xi = vertices.get(i).getLongitude();
            double yi = vertices.get(i).getLatitude();
            double xj = vertices.get(j).getLongitude();
            double yj = vertices.get(j).getLatitude();

            // Check if horizontal ray crosses segment (yi, xi) - (yj, xj)
            boolean intersect = ((yi > ptLat) != (yj > ptLat)) &&
                    (ptLng < (xj - xi) * (ptLat - yi) / (yj - yi) + xi);
            if (intersect) {
                inside = !inside;
            }
        }
        return inside;
    }

    /**
     * Determines whether a line segment between start and end intersects this polygon
     * or either endpoint lies inside this active hazard polygon.
     */
    public boolean intersectsSegment(@NonNull GeoCoordinate start, @NonNull GeoCoordinate end) {
        if (!active) {
            return false;
        }

        // If either endpoint is inside, it clearly intersects/breaches
        if (containsPoint(start) || containsPoint(end)) {
            return true;
        }

        // Fast rejection: check if segment bounding box overlaps polygon bounding box
        double segMinLat = Math.min(start.getLatitude(), end.getLatitude());
        double segMaxLat = Math.max(start.getLatitude(), end.getLatitude());
        double segMinLng = Math.min(start.getLongitude(), end.getLongitude());
        double segMaxLng = Math.max(start.getLongitude(), end.getLongitude());

        if (segMaxLat < minLat || segMinLat > maxLat || segMaxLng < minLng || segMinLng > maxLng) {
            return false;
        }

        // Check intersection with each polygon boundary segment
        int n = vertices.size();
        for (int i = 0, j = n - 1; i < n; j = i++) {
            GeoCoordinate p1 = vertices.get(j);
            GeoCoordinate p2 = vertices.get(i);
            if (doSegmentsIntersect(start, end, p1, p2)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Calculates the geometric centroid coordinate of the polygon.
     */
    @NonNull
    public GeoCoordinate getCentroid() {
        double sumLat = 0;
        double sumLng = 0;
        for (GeoCoordinate v : vertices) {
            sumLat += v.getLatitude();
            sumLng += v.getLongitude();
        }
        int count = vertices.size();
        return new GeoCoordinate(sumLat / count, sumLng / count);
    }

    /**
     * Checks if line segments AB and CD intersect using CCW orientation tests.
     */
    private static boolean doSegmentsIntersect(GeoCoordinate a, GeoCoordinate b,
                                                GeoCoordinate c, GeoCoordinate d) {
        double ccw1 = ccw(a, c, d);
        double ccw2 = ccw(b, c, d);
        double ccw3 = ccw(a, b, c);
        double ccw4 = ccw(a, b, d);

        // General case: segments intersect if orientations differ
        if (((ccw1 > 0 && ccw2 < 0) || (ccw1 < 0 && ccw2 > 0)) &&
            ((ccw3 > 0 && ccw4 < 0) || (ccw3 < 0 && ccw4 > 0))) {
            return true;
        }

        // Special Collinear cases
        if (Math.abs(ccw1) < 1e-9 && onSegment(c, a, d)) return true;
        if (Math.abs(ccw2) < 1e-9 && onSegment(c, b, d)) return true;
        if (Math.abs(ccw3) < 1e-9 && onSegment(a, c, b)) return true;
        if (Math.abs(ccw4) < 1e-9 && onSegment(a, d, b)) return true;

        return false;
    }

    private static double ccw(GeoCoordinate a, GeoCoordinate b, GeoCoordinate c) {
        return (b.getLongitude() - a.getLongitude()) * (c.getLatitude() - a.getLatitude()) -
               (b.getLatitude() - a.getLatitude()) * (c.getLongitude() - a.getLongitude());
    }

    private static boolean onSegment(GeoCoordinate p, GeoCoordinate q, GeoCoordinate r) {
        return q.getLongitude() <= Math.max(p.getLongitude(), r.getLongitude()) &&
               q.getLongitude() >= Math.min(p.getLongitude(), r.getLongitude()) &&
               q.getLatitude() <= Math.max(p.getLatitude(), r.getLatitude()) &&
               q.getLatitude() >= Math.min(p.getLatitude(), r.getLatitude());
    }
}
