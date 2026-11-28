package com.example.reliefdistribution.data.drone;

import com.example.reliefdistribution.data.spatial.GeoCoordinate;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Version 3.0 Phase 16 Test Suite: Autonomous UAV Relief Mission Planning & Telemetry.
 * Verifies:
 * 1. 3D Drone Telemetry wire serialization and compact reconstruction.
 * 2. 3D Airspace No-Fly zone vertical and horizontal conflict containment.
 * 3. Autonomous mission feasibility validation (payload limits, battery round-trip reserves).
 * 4. Airspace collision avoidance and trajectory deconfliction.
 * 5. Low-altitude flight corridor safe altitude envelopes.
 */
public class Phase16DroneMissionPlannerTest {

    private DroneMissionPlanner planner;
    private DroneMissionPlanner.DroneCapabilityProfile heavyLifterDrone;

    @Before
    public void setUp() {
        planner = new DroneMissionPlanner();
        // Heavy lifter UAV: max 12 kg payload, 35 km round-trip range, 15 m/s cruise, 2.0% battery per km
        heavyLifterDrone = new DroneMissionPlanner.DroneCapabilityProfile(
                "UAV-HEAVY-01", 12.0, 35.0, 15.0, 2.0
        );
    }

    @Test
    public void testDroneTelemetryPayload_WireSerializationAndDeserialization() {
        GeoCoordinate coord = new GeoCoordinate(23.750123, 90.380456);
        DroneTelemetryPayload payload = new DroneTelemetryPayload(
                "UAV-007",
                "Matrice-350-Disaster",
                coord,
                65.5,
                14.2,
                82,
                4.5,
                145.0,
                DroneTelemetryPayload.FlightMode.EN_ROUTE_DELIVERY,
                1732800000000L
        );

        String wire = payload.serializeToWireFormat();
        assertNotNull(wire);
        assertTrue(wire.startsWith("UAV_V3|UAV-007|Matrice-350-Disaster"));

        DroneTelemetryPayload reconstructed = DroneTelemetryPayload.deserializeFromWireFormat(wire);
        assertEquals("UAV-007", reconstructed.getDroneId());
        assertEquals("Matrice-350-Disaster", reconstructed.getModelType());
        assertEquals(23.750123, reconstructed.getPosition().getLatitude(), 0.0001);
        assertEquals(90.380456, reconstructed.getPosition().getLongitude(), 0.0001);
        assertEquals(65.5, reconstructed.getAltitudeAglMeters(), 0.1);
        assertEquals(14.2, reconstructed.getGroundSpeedMps(), 0.1);
        assertEquals(82, reconstructed.getBatteryPercent());
        assertEquals(4.5, reconstructed.getPayloadKg(), 0.01);
        assertEquals(DroneTelemetryPayload.FlightMode.EN_ROUTE_DELIVERY, reconstructed.getFlightMode());
        assertFalse(reconstructed.isLowBattery());
    }

    @Test
    public void testDroneNoFlyZone_VerticalEnvelopeDeconfliction() {
        // High voltage grid restriction from 0m to 60m AGL with 150m radius
        GeoCoordinate towerLocation = new GeoCoordinate(23.80, 90.40);
        DroneNoFlyZone powerGridZone = new DroneNoFlyZone(
                "NFZ-GRID-01",
                "National Grid High-Voltage Corridor",
                DroneNoFlyZone.RestrictionReason.HIGH_VOLTAGE_TRANSMISSION_GRID,
                towerLocation,
                150.0,
                0.0,
                60.0,
                true
        );

        // Drone directly over tower at 45m AGL -> CONFLICT
        assertTrue("Drone within 60m ceiling must conflict",
                powerGridZone.conflictsWith(towerLocation, 45.0));

        // Drone directly over tower at 100m AGL -> SAFE (above 60m ceiling)
        assertFalse("Drone above 60m ceiling is safe",
                powerGridZone.conflictsWith(towerLocation, 100.0));

        // Drone at 45m AGL but 500m away horizontally -> SAFE
        GeoCoordinate farAway = new GeoCoordinate(23.85, 90.45);
        assertFalse("Drone outside radius is safe",
                powerGridZone.conflictsWith(farAway, 45.0));
    }

    @Test
    public void testDroneMissionPlanner_ApprovedMission() {
        GeoCoordinate depot = new GeoCoordinate(23.80, 90.40);
        GeoCoordinate strandedCamp = new GeoCoordinate(23.82, 90.41); // ~2.5 km away (~5 km round trip)

        // 5 kg payload, 90% battery available
        DroneMissionPlanner.DroneMissionPlan plan = planner.planReliefMission(
                heavyLifterDrone, depot, strandedCamp, 5.0, 90
        );

        assertNotNull(plan);
        assertTrue("Mission should be approved", plan.isApproved());
        assertEquals(DroneMissionPlanner.MissionStatus.APPROVED_FOR_LAUNCH, plan.getStatus());
        assertTrue("Round-trip distance should be around 4-6 km",
                plan.getTotalRoundTripDistanceKm() > 4.0 && plan.getTotalRoundTripDistanceKm() < 6.0);
        assertTrue("Flight duration should be positive", plan.getEstimatedFlightDurationMinutes() > 0);
        assertTrue("Battery required should be safe (< 50%)", plan.getEstimatedBatteryRequiredPercent() < 50);
    }

    @Test
    public void testDroneMissionPlanner_PayloadExceeded() {
        GeoCoordinate depot = new GeoCoordinate(23.80, 90.40);
        GeoCoordinate strandedCamp = new GeoCoordinate(23.82, 90.41);

        // Requested payload 18 kg exceeds drone max lift (12 kg)
        DroneMissionPlanner.DroneMissionPlan plan = planner.planReliefMission(
                heavyLifterDrone, depot, strandedCamp, 18.0, 95
        );

        assertFalse("Mission must not be approved", plan.isApproved());
        assertEquals(DroneMissionPlanner.MissionStatus.REJECTED_EXCEEDS_PAYLOAD_CAPACITY, plan.getStatus());
        assertTrue("Notes must record payload rejection reason",
                plan.getPlanningNotes().get(0).contains("exceeds drone capacity"));
    }

    @Test
    public void testDroneMissionPlanner_InsufficientBattery() {
        GeoCoordinate depot = new GeoCoordinate(23.80, 90.40);
        GeoCoordinate farCamp = new GeoCoordinate(23.88, 90.48); // ~12 km one way (~24 km round trip)

        // Only 30% battery remaining, but ~24 km * 2%/km + 25% buffer = ~73% required
        DroneMissionPlanner.DroneMissionPlan plan = planner.planReliefMission(
                heavyLifterDrone, depot, farCamp, 5.0, 30
        );

        assertFalse("Mission must be rejected due to battery", plan.isApproved());
        assertEquals(DroneMissionPlanner.MissionStatus.REJECTED_INSUFFICIENT_BATTERY_ENDURANCE, plan.getStatus());
        assertTrue("Notes must record battery deficit",
                plan.getPlanningNotes().get(0).contains("Insufficient battery endurance"));
    }

    @Test
    public void testDroneMissionPlanner_NoFlyZoneIntersection() {
        GeoCoordinate depot = new GeoCoordinate(23.70, 90.35);
        GeoCoordinate destination = new GeoCoordinate(23.78, 90.35);

        // Active Airport Surface zone directly between depot and destination
        GeoCoordinate airportCenter = new GeoCoordinate(23.74, 90.35);
        DroneNoFlyZone airportNFZ = new DroneNoFlyZone(
                "NFZ-AIRPORT-DAC",
                "Tejgaon Runway Approach Surface Zone",
                DroneNoFlyZone.RestrictionReason.AIRPORT_SURFACE_ZONE,
                airportCenter,
                1500.0, // 1.5 km exclusion radius
                0.0,
                150.0,  // Up to 150m AGL
                true
        );
        planner.registerNoFlyZone(airportNFZ);

        DroneMissionPlanner.DroneMissionPlan plan = planner.planReliefMission(
                heavyLifterDrone, depot, destination, 3.0, 90
        );

        assertFalse("Mission crossing airport NFZ must be rejected", plan.isApproved());
        assertEquals(DroneMissionPlanner.MissionStatus.REJECTED_NO_FLY_ZONE_CONFLICT, plan.getStatus());
        assertTrue("Notes must mention restricted airspace",
                plan.getPlanningNotes().get(0).contains("restricted airspace"));
    }

    @Test
    public void testLowAltitudeFlightCorridor_Metrics() {
        GeoCoordinate start = new GeoCoordinate(23.75, 90.38);
        GeoCoordinate end = new GeoCoordinate(23.78, 90.42);

        LowAltitudeFlightCorridor corridor = new LowAltitudeFlightCorridor(
                "CORRIDOR-ALPHA",
                "Buriganga Relief Aerial Highway",
                start,
                end,
                50.0,  // 50m width
                60.0,  // min safe 60m AGL
                120.0, // max safe 120m AGL
                true
        );

        assertEquals("CORRIDOR-ALPHA", corridor.getCorridorId());
        assertEquals(50.0, corridor.getCorridorWidthMeters(), 0.1);
        assertEquals(60.0, corridor.getMinSafeAltitudeAglMeters(), 0.1);
        assertEquals(120.0, corridor.getMaxSafeAltitudeAglMeters(), 0.1);
        assertTrue("Corridor length must be positive", corridor.getCorridorLengthMeters() > 0);
        assertTrue(corridor.isBidirectional());
    }
}
