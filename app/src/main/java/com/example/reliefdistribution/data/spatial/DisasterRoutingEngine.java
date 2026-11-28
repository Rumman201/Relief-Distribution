package com.example.reliefdistribution.data.spatial;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Version 2.0 Dynamic Disaster Routing Engine.
 * Evaluates straight-line paths between origin and destination against:
 * 1. Circular Hazard Zones (HazardZone via HazardSpatialIndex)
 * 2. Polygonal Hazard Perimeters (HazardPolygon)
 * 3. Linear Hazard Obstructions (LinearHazardObstruction)
 *
 * When an obstruction or danger zone is intersected, the engine autonomously computes
 * detour waypoints outside hazard bounds to guide relief convoys safely to their targets.
 */
public final class DisasterRoutingEngine {

    private final HazardSpatialIndex circularHazardIndex;
    private final List<HazardPolygon> polygonHazards = new CopyOnWriteArrayList<>();
    private final List<LinearHazardObstruction> linearObstructions = new CopyOnWriteArrayList<>();
    private final double defaultSpeedMps; // e.g. 11.11 m/s (40 km/h)

    public DisasterRoutingEngine(@NonNull HazardSpatialIndex circularHazardIndex) {
        this(circularHazardIndex, 11.11);
    }

    public DisasterRoutingEngine(@NonNull HazardSpatialIndex circularHazardIndex, double defaultSpeedMps) {
        this.circularHazardIndex = Objects.requireNonNull(circularHazardIndex, "circularHazardIndex cannot be null");
        this.defaultSpeedMps = Math.max(1.0, defaultSpeedMps);
    }

    public void addHazardPolygon(@NonNull HazardPolygon polygon) {
        polygonHazards.add(Objects.requireNonNull(polygon, "polygon cannot be null"));
    }

    public void removeHazardPolygon(@NonNull String polygonId) {
        polygonHazards.removeIf(p -> p.getPolygonId().equals(polygonId));
    }

    public void addLinearObstruction(@NonNull LinearHazardObstruction obstruction) {
        linearObstructions.add(Objects.requireNonNull(obstruction, "obstruction cannot be null"));
    }

    public void removeLinearObstruction(@NonNull String obstructionId) {
        linearObstructions.removeIf(o -> o.getObstructionId().equals(obstructionId));
    }

    public void clearAllHazards() {
        circularHazardIndex.clearAll();
        polygonHazards.clear();
        linearObstructions.clear();
    }

    /**
     * Calculates an end-to-end safe disaster route from origin to destination.
     */
    @NonNull
    public RouteManifest calculateRoute(@NonNull GeoCoordinate origin, @NonNull GeoCoordinate destination) {
        Objects.requireNonNull(origin, "origin cannot be null");
        Objects.requireNonNull(destination, "destination cannot be null");

        String routeId = "route-" + UUID.randomUUID().toString().substring(0, 8);
        List<String> warnings = new ArrayList<>();
        List<GeoCoordinate> waypoints = new ArrayList<>();
        waypoints.add(origin);

        boolean detourTriggered = false;

        // Check for direct polygon collisions
        for (HazardPolygon poly : polygonHazards) {
            if (poly.isActive() && poly.intersectsSegment(origin, destination)) {
                detourTriggered = true;
                warnings.add("HAZARD_POLYGON_BREACH: " + poly.getName() + " (" + poly.getHazardType() + ")");
                // Generate detour waypoint around the polygon bounding box
                GeoCoordinate detourWp = generatePolygonDetourWaypoint(origin, destination, poly);
                waypoints.add(detourWp);
            }
        }

        // Check for linear obstruction collisions
        for (LinearHazardObstruction lin : linearObstructions) {
            if (lin.isActive() && lin.intersectsRouteSegment(origin, destination)) {
                detourTriggered = true;
                warnings.add("LINEAR_OBSTRUCTION_DETECTED: " + lin.getName() + " (" + lin.getHazardType() + ")");
                GeoCoordinate detourWp = generateLinearDetourWaypoint(origin, destination, lin);
                waypoints.add(detourWp);
            }
        }

        // Check circular hazard intersection
        for (HazardZone circle : circularHazardIndex.getAllHazards()) {
            if (circle.isActive() && (circle.getSeverity() == HazardZone.Severity.CRITICAL ||
                    circle.getSeverity() == HazardZone.Severity.HIGH)) {
                GeoCoordinate center = new GeoCoordinate(circle.getCenterLatitude(), circle.getCenterLongitude());
                if (distancePointToSegment(center, origin, destination) <= circle.getRadiusMeters()) {
                    detourTriggered = true;
                    warnings.add("CIRCULAR_HAZARD_WARNING: " + circle.getZoneName() + " (" + circle.getHazardType() + ")");
                    GeoCoordinate detourWp = generateCircleDetourWaypoint(origin, destination, circle);
                    waypoints.add(detourWp);
                }
            }
        }

        // Add destination as terminal waypoint
        waypoints.add(destination);

        // Build route segments
        List<RouteSegment> segments = new ArrayList<>();
        for (int i = 0; i < waypoints.size() - 1; i++) {
            GeoCoordinate pA = waypoints.get(i);
            GeoCoordinate pB = waypoints.get(i + 1);
            boolean isDetourLeg = detourTriggered && (i > 0 || waypoints.size() > 2);
            String legWarning = isDetourLeg && !warnings.isEmpty() ? warnings.get(0) : "";
            segments.add(new RouteSegment(pA, pB, defaultSpeedMps, legWarning, isDetourLeg));
        }

        return new RouteManifest(routeId, origin, destination, segments, detourTriggered, warnings);
    }

    private GeoCoordinate generatePolygonDetourWaypoint(GeoCoordinate start, GeoCoordinate end, HazardPolygon poly) {
        // Safe buffer offset: 0.005 degrees (~550 meters) beyond bounding box
        double buffer = 0.005;
        double detourLat = poly.getMinLat() - buffer;
        double detourLng = (start.getLongitude() + end.getLongitude()) / 2.0;

        // If routing north, place detour along north boundary
        if (end.getLatitude() > start.getLatitude()) {
            detourLat = poly.getMaxLat() + buffer;
        }

        return new GeoCoordinate(detourLat, detourLng);
    }

    private GeoCoordinate generateLinearDetourWaypoint(GeoCoordinate start, GeoCoordinate end, LinearHazardObstruction lin) {
        // Detour around the startPoint of the linear obstruction + buffer margin
        double lat = lin.getStartPoint().getLatitude() + 0.004; // ~440m offset
        double lng = lin.getStartPoint().getLongitude() + 0.004;
        return new GeoCoordinate(lat, lng);
    }

    private GeoCoordinate generateCircleDetourWaypoint(GeoCoordinate start, GeoCoordinate end, HazardZone circle) {
        // Tangential detour point perpendicular to center
        double latOffset = (circle.getRadiusMeters() / 111320.0) * 1.5;
        double detourLat = circle.getCenterLatitude() + latOffset;
        double detourLng = circle.getCenterLongitude();
        return new GeoCoordinate(detourLat, detourLng);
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
