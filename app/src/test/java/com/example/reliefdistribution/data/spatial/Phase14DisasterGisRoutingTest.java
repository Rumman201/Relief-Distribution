package com.example.reliefdistribution.data.spatial;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Version 2.0 Phase 14 Test Suite: Disaster Spatial GIS Analytics & Dynamic Routing.
 * Verifies:
 * 1. Precision Geographic Coordinate distance and bearing calculations.
 * 2. Ray-Casting Point-in-Polygon containment and segment collision detection.
 * 3. Linear hazard obstruction buffer projection and crossing detection.
 * 4. Dynamic detour generation around danger zones.
 * 5. Multi-waypoint survivor delivery tour optimization.
 */
public class Phase14DisasterGisRoutingTest {

    private HazardSpatialIndex circularIndex;
    private DisasterRoutingEngine routingEngine;

    @Before
    public void setUp() {
        circularIndex = new HazardSpatialIndex();
        routingEngine = new DisasterRoutingEngine(circularIndex, 11.11); // ~40 km/h
    }

    @Test
    public void testGeoCoordinate_DistanceAndBearing() {
        // Dhaka (23.8103, 90.4125) to Chittagong (22.3569, 91.7832)
        GeoCoordinate dhaka = new GeoCoordinate(23.8103, 90.4125);
        GeoCoordinate chittagong = new GeoCoordinate(22.3569, 91.7832);

        double distanceMeters = dhaka.distanceTo(chittagong);
        // Approx distance is ~215-225 km
        assertTrue("Distance should be around 210km-230km, was: " + distanceMeters,
                distanceMeters > 200000 && distanceMeters < 240000);

        double bearing = dhaka.initialBearingTo(chittagong);
        // Chittagong is south-east of Dhaka (roughly 130-150 degrees)
        assertTrue("Bearing should be south-east (120-160 deg), was: " + bearing,
                bearing > 120.0 && bearing < 160.0);
    }

    @Test
    public void testHazardPolygon_PointInPolygon() {
        // Square polygon around (23.80, 90.40) -> (23.82, 90.40) -> (23.82, 90.42) -> (23.80, 90.42)
        List<GeoCoordinate> vertices = Arrays.asList(
                new GeoCoordinate(23.80, 90.40),
                new GeoCoordinate(23.82, 90.40),
                new GeoCoordinate(23.82, 90.42),
                new GeoCoordinate(23.80, 90.42)
        );

        HazardPolygon floodZone = new HazardPolygon(
                "POLY-01",
                "Turag River Inundation",
                HazardZone.HazardType.FLOOD,
                HazardZone.Severity.CRITICAL,
                vertices,
                true
        );

        // Point inside the polygon
        GeoCoordinate insidePoint = new GeoCoordinate(23.81, 90.41);
        assertTrue("Point should be inside polygon", floodZone.containsPoint(insidePoint));

        // Point outside the polygon
        GeoCoordinate outsidePoint = new GeoCoordinate(23.85, 90.45);
        assertFalse("Point should be outside polygon", floodZone.containsPoint(outsidePoint));

        // Point rejected by O(1) Bounding Box check
        GeoCoordinate farAwayPoint = new GeoCoordinate(20.00, 80.00);
        assertFalse("Far point rejected by bounding box", floodZone.containsPoint(farAwayPoint));
    }

    @Test
    public void testHazardPolygon_SegmentIntersection() {
        List<GeoCoordinate> vertices = Arrays.asList(
                new GeoCoordinate(23.80, 90.40),
                new GeoCoordinate(23.82, 90.40),
                new GeoCoordinate(23.82, 90.42),
                new GeoCoordinate(23.80, 90.42)
        );

        HazardPolygon floodZone = new HazardPolygon(
                "POLY-01",
                "Turag River Inundation",
                HazardZone.HazardType.FLOOD,
                HazardZone.Severity.CRITICAL,
                vertices,
                true
        );

        // Route crossing from West to East right through the polygon
        GeoCoordinate west = new GeoCoordinate(23.81, 90.38);
        GeoCoordinate east = new GeoCoordinate(23.81, 90.44);
        assertTrue("Route segment should intersect flood polygon", floodZone.intersectsSegment(west, east));

        // Safe Route bypassing far to the north
        GeoCoordinate safeStart = new GeoCoordinate(23.85, 90.38);
        GeoCoordinate safeEnd = new GeoCoordinate(23.85, 90.44);
        assertFalse("Route segment to north should not intersect polygon", floodZone.intersectsSegment(safeStart, safeEnd));
    }

    @Test
    public void testLinearHazardObstruction_BufferDistanceAndCrossing() {
        // Collapsed Bridge along latitude 23.81 between longitudes 90.40 and 90.42
        LinearHazardObstruction bridgeCollapse = new LinearHazardObstruction(
                "LIN-01",
                "Kanchpur Bridge Severed",
                HazardZone.HazardType.BRIDGE_COLLAPSE,
                HazardZone.Severity.CRITICAL,
                new GeoCoordinate(23.81, 90.40),
                new GeoCoordinate(23.81, 90.42),
                50.0, // 50 meter buffer
                true
        );

        // Route attempting to cross North to South directly intersecting the bridge line
        GeoCoordinate northPoint = new GeoCoordinate(23.82, 90.41);
        GeoCoordinate southPoint = new GeoCoordinate(23.80, 90.41);
        assertTrue("Route crossing bridge line should detect obstruction",
                bridgeCollapse.intersectsRouteSegment(northPoint, southPoint));

        // Point near bridge within 50m buffer
        GeoCoordinate nearPoint = new GeoCoordinate(23.81005, 90.41); // ~5-6 meters away
        assertTrue("Point within 50m buffer should be contained", bridgeCollapse.containsPoint(nearPoint));

        // Point far away
        GeoCoordinate farPoint = new GeoCoordinate(23.85, 90.50);
        assertFalse("Point far away should not be in obstruction buffer", bridgeCollapse.containsPoint(farPoint));
    }

    @Test
    public void testDisasterRoutingEngine_DirectRouteWhenClear() {
        GeoCoordinate start = new GeoCoordinate(23.70, 90.35);
        GeoCoordinate end = new GeoCoordinate(23.72, 90.37);

        RouteManifest manifest = routingEngine.calculateRoute(start, end);
        assertNotNull("Manifest should not be null", manifest);
        assertFalse("No detour required when route is clear", manifest.isDetourRequired());
        assertEquals("Direct route has exactly 1 segment", 1, manifest.getSegmentCount());
        assertTrue("Warnings should be empty", manifest.getHazardWarnings().isEmpty());
        assertTrue("Total distance should be positive", manifest.getTotalDistanceMeters() > 0);
    }

    @Test
    public void testDisasterRoutingEngine_DetourAroundPolygonHazard() {
        List<GeoCoordinate> vertices = Arrays.asList(
                new GeoCoordinate(23.75, 90.35),
                new GeoCoordinate(23.78, 90.35),
                new GeoCoordinate(23.78, 90.38),
                new GeoCoordinate(23.75, 90.38)
        );

        HazardPolygon flood = new HazardPolygon(
                "POLY-FLOOD",
                "Buriganga Flash Flood Inundation",
                HazardZone.HazardType.FLOOD,
                HazardZone.Severity.CRITICAL,
                vertices,
                true
        );
        routingEngine.addHazardPolygon(flood);

        // Path directly through the flood zone
        GeoCoordinate origin = new GeoCoordinate(23.74, 90.36);
        GeoCoordinate destination = new GeoCoordinate(23.79, 90.36);

        RouteManifest manifest = routingEngine.calculateRoute(origin, destination);
        assertTrue("Detour must be required", manifest.isDetourRequired());
        assertTrue("Should have multiple segments due to detour waypoint", manifest.getSegmentCount() >= 2);
        assertFalse("Should contain hazard warning in manifest", manifest.getHazardWarnings().isEmpty());
        assertTrue("Warning mentions flood polygon", manifest.getHazardWarnings().get(0).contains("HAZARD_POLYGON_BREACH"));
    }

    @Test
    public void testDisasterRoutingEngine_DetourAroundLinearObstruction() {
        LinearHazardObstruction roadblock = new LinearHazardObstruction(
                "LIN-ROADBLOCK",
                "National Highway 1 Mudslide Blockade",
                HazardZone.HazardType.MUDSLIDE,
                HazardZone.Severity.CRITICAL,
                new GeoCoordinate(23.76, 90.30),
                new GeoCoordinate(23.76, 90.40),
                100.0,
                true
        );
        routingEngine.addLinearObstruction(roadblock);

        GeoCoordinate origin = new GeoCoordinate(23.74, 90.35);
        GeoCoordinate destination = new GeoCoordinate(23.78, 90.35);

        RouteManifest manifest = routingEngine.calculateRoute(origin, destination);
        assertTrue("Detour must be required for linear obstruction", manifest.isDetourRequired());
        assertTrue("Should have detour segments", manifest.getSegmentCount() >= 2);
        assertTrue("Warning must mention linear obstruction",
                manifest.getHazardWarnings().get(0).contains("LINEAR_OBSTRUCTION_DETECTED"));
    }

    @Test
    public void testMultiWaypointRouteOptimizer_TourSequencing() {
        MultiWaypointRouteOptimizer optimizer = new MultiWaypointRouteOptimizer(routingEngine);

        GeoCoordinate centralDepot = new GeoCoordinate(23.80, 90.40);
        GeoCoordinate stopA = new GeoCoordinate(23.81, 90.41); // ~1.5 km
        GeoCoordinate stopB = new GeoCoordinate(23.85, 90.45); // ~7 km
        GeoCoordinate stopC = new GeoCoordinate(23.82, 90.42); // ~3 km

        List<GeoCoordinate> stops = Arrays.asList(stopB, stopA, stopC); // intentionally scrambled order
        List<RouteManifest> tour = optimizer.planOptimizedDeliveryTour(centralDepot, stops);

        assertEquals("Tour should contain 3 route legs", 3, tour.size());
        // First visited from depot (23.80, 90.40) should be nearest stopA (23.81, 90.41)
        assertEquals("First stop should be closest stopA", stopA, tour.get(0).getDestination());
        // Next from stopA should be stopC (23.82, 90.42)
        assertEquals("Second stop should be stopC", stopC, tour.get(1).getDestination());
        // Final stop should be furthest stopB (23.85, 90.45)
        assertEquals("Third stop should be stopB", stopB, tour.get(2).getDestination());

        double totalDistance = optimizer.calculateTourTotalDistanceMeters(tour);
        assertTrue("Total tour distance should be positive", totalDistance > 0);
    }
}
