package com.example.reliefdistribution.data.satellite;

import com.example.reliefdistribution.data.spatial.GeoCoordinate;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Version 3.0 Phase 17 Test Suite: Satellite Uplink Protocol & Direct-to-Cell Telemetry Compaction.
 * Verifies:
 * 1. Ultra-compact 23-byte binary serialization and 24-bit coordinate quantization.
 * 2. Direct-to-Cell satellite SMS Base64 encoding (< 32 characters).
 * 3. Sub-2.5 meter ground coordinate decompression precision.
 * 4. Slant distance and Free Space Path Loss (FSPL) link budget calculations.
 * 5. Orbital pass feasibility evaluation (elevation angle thresholding).
 * 6. Store-and-Forward packet priority scheduling (CRITICAL_SOS expedited first).
 * 7. Bounded capacity queue management and lowest-priority eviction.
 */
public class Phase17SatelliteUplinkTest {

    private SatelliteLinkBudgetEstimator estimator;
    private SatelliteStoreAndForwardQueue queue;

    @Before
    public void setUp() {
        estimator = new SatelliteLinkBudgetEstimator(550000.0, 15.0); // 550 km LEO, 15 deg min elevation
        queue = new SatelliteStoreAndForwardQueue(10);
    }

    @Test
    public void testSatelliteMessagePayload_BinaryEncodingAndDecoding() {
        double originalLat = 23.810332;
        double originalLon = 90.412518;

        SatelliteMessagePayload payload = new SatelliteMessagePayload(
                SatelliteMessagePayload.MessageType.EMERGENCY_SOS,
                SatelliteMessagePayload.PriorityLevel.CRITICAL_SOS,
                originalLat,
                originalLon,
                14,   // 14 trapped casualties
                95,   // 95% urgency
                120,  // 120 minutes since disaster epoch
                "TRAPPED!"
        );

        byte[] binary = payload.encodeToBinary();
        assertNotNull(binary);
        assertEquals("Binary payload must be exactly 23 bytes", 23, binary.length);

        SatelliteMessagePayload decoded = SatelliteMessagePayload.decodeFromBinary(binary);
        assertEquals(SatelliteMessagePayload.MessageType.EMERGENCY_SOS, decoded.getMessageType());
        assertEquals(SatelliteMessagePayload.PriorityLevel.CRITICAL_SOS, decoded.getPriorityLevel());
        assertEquals(14, decoded.getQuantityOrCasualties());
        assertEquals(95, decoded.getUrgencyOrBattery());
        assertEquals(120, decoded.getRelativeTimestampMinutes());
        assertEquals("TRAPPED!", decoded.getShortCodeText());

        // Verify sub-2.5 meter quantization precision
        GeoCoordinate originalCoord = new GeoCoordinate(originalLat, originalLon);
        GeoCoordinate decompressedCoord = decoded.getCoordinate();
        double errorMeters = originalCoord.distanceTo(decompressedCoord);
        assertTrue("Quantization ground error must be < 2.5 meters, was: " + errorMeters,
                errorMeters < 2.5);
    }

    @Test
    public void testSatelliteMessagePayload_Base64DirectToCellSms() {
        SatelliteMessagePayload payload = new SatelliteMessagePayload(
                SatelliteMessagePayload.MessageType.AID_REQUEST_BURST,
                SatelliteMessagePayload.PriorityLevel.HIGH_URGENCY,
                22.356851,
                91.783182,
                50,
                80,
                45,
                "MEDICINE"
        );

        String b64 = payload.encodeToBase64();
        assertNotNull(b64);
        assertEquals("Base64 string of 23 bytes without padding must be exactly 31 chars", 31, b64.length());

        SatelliteMessagePayload decoded = SatelliteMessagePayload.decodeFromBase64(b64);
        assertEquals(SatelliteMessagePayload.MessageType.AID_REQUEST_BURST, decoded.getMessageType());
        assertEquals(SatelliteMessagePayload.PriorityLevel.HIGH_URGENCY, decoded.getPriorityLevel());
        assertEquals("MEDICINE", decoded.getShortCodeText());
    }

    @Test
    public void testSatelliteMessagePayload_CoordinatePrecision() {
        // Test multiple coordinates across Bangladesh disaster operational areas
        double[][] testCoordinates = {
                {23.8103, 90.4125}, // Dhaka Central
                {22.3569, 91.7832}, // Chittagong Coast
                {24.8949, 91.8687}, // Sylhet Flood Plain
                {21.4272, 92.0058}  // Cox's Bazar Cyclone Zone
        };

        for (double[] coord : testCoordinates) {
            SatelliteMessagePayload p = new SatelliteMessagePayload(
                    SatelliteMessagePayload.MessageType.EMERGENCY_SOS,
                    SatelliteMessagePayload.PriorityLevel.CRITICAL_SOS,
                    coord[0], coord[1], 1, 99, 10, "SOS"
            );
            SatelliteMessagePayload decoded = SatelliteMessagePayload.decodeFromBinary(p.encodeToBinary());
            double distError = new GeoCoordinate(coord[0], coord[1]).distanceTo(decoded.getCoordinate());
            assertTrue("Quantization error must be under 2.5m for " + coord[0] + ", " + coord[1],
                    distError < 2.5);
        }
    }

    @Test
    public void testSatelliteLinkBudgetEstimator_ElevationDistanceCalculations() {
        // At zenith (90 degrees), slant distance equals satellite orbital altitude (550 km)
        double zenithDist = estimator.calculateSlantDistanceMeters(90.0);
        assertEquals(550000.0, zenithDist, 100.0);

        // At minimum elevation (15 degrees), slant distance should be ~1300 - 1600 km
        double minElevDist = estimator.calculateSlantDistanceMeters(15.0);
        assertTrue("Slant distance at 15 deg should be between 1300km and 1600km, was: " + minElevDist,
                minElevDist > 1300000.0 && minElevDist < 1600000.0);

        // Path loss should increase with greater slant distance
        double fsplZenith = estimator.calculateFreeSpacePathLossDb(zenithDist);
        double fsplMinElev = estimator.calculateFreeSpacePathLossDb(minElevDist);
        assertTrue("FSPL at horizon must be greater than at zenith", fsplMinElev > fsplZenith);
    }

    @Test
    public void testSatelliteLinkBudgetEstimator_FeasibilityDecision() {
        // 5 degrees elevation is below 15-degree mask -> REJECTED
        assertFalse("Low elevation (5 deg) must be rejected",
                estimator.isUplinkFeasible(5.0, 1.0));

        // High elevation (60 degrees) with minimal atmospheric attenuation -> APPROVED
        assertTrue("High elevation (60 deg) must be approved",
                estimator.isUplinkFeasible(60.0, 1.5));
    }

    @Test
    public void testSatelliteStoreAndForwardQueue_PriorityOrdering() {
        SatelliteMessagePayload routinePacket = new SatelliteMessagePayload(
                SatelliteMessagePayload.MessageType.UAV_TELEMETRY_BURST,
                SatelliteMessagePayload.PriorityLevel.ROUTINE_TELEMETRY,
                23.80, 90.40, 1, 50, 10, "UAV-OK"
        );

        SatelliteMessagePayload normalPacket = new SatelliteMessagePayload(
                SatelliteMessagePayload.MessageType.AID_REQUEST_BURST,
                SatelliteMessagePayload.PriorityLevel.NORMAL_DISPATCH,
                23.81, 90.41, 10, 60, 11, "WATER"
        );

        SatelliteMessagePayload emergencyPacket = new SatelliteMessagePayload(
                SatelliteMessagePayload.MessageType.EMERGENCY_SOS,
                SatelliteMessagePayload.PriorityLevel.CRITICAL_SOS,
                23.82, 90.42, 5, 99, 12, "TRAPPED"
        );

        // Enqueue in reverse priority: routine -> normal -> emergency
        queue.enqueue(routinePacket);
        queue.enqueue(normalPacket);
        queue.enqueue(emergencyPacket);

        assertEquals(3, queue.getPendingCount());

        // Dequeue must return CRITICAL_SOS first regardless of insertion order
        SatelliteMessagePayload firstOut = queue.dequeue();
        assertNotNull(firstOut);
        assertEquals(SatelliteMessagePayload.PriorityLevel.CRITICAL_SOS, firstOut.getPriorityLevel());
        assertEquals("TRAPPED", firstOut.getShortCodeText());

        // Next should be NORMAL_DISPATCH
        SatelliteMessagePayload secondOut = queue.dequeue();
        assertNotNull(secondOut);
        assertEquals(SatelliteMessagePayload.PriorityLevel.NORMAL_DISPATCH, secondOut.getPriorityLevel());

        // Final should be ROUTINE_TELEMETRY
        SatelliteMessagePayload thirdOut = queue.dequeue();
        assertNotNull(thirdOut);
        assertEquals(SatelliteMessagePayload.PriorityLevel.ROUTINE_TELEMETRY, thirdOut.getPriorityLevel());
        assertTrue(queue.isEmpty());
    }

    @Test
    public void testSatelliteStoreAndForwardQueue_CapacityEviction() {
        SatelliteStoreAndForwardQueue smallQueue = new SatelliteStoreAndForwardQueue(2);

        SatelliteMessagePayload p1 = new SatelliteMessagePayload(
                SatelliteMessagePayload.MessageType.UAV_TELEMETRY_BURST,
                SatelliteMessagePayload.PriorityLevel.ROUTINE_TELEMETRY,
                23.80, 90.40, 1, 50, 10, "TEL-1"
        );
        SatelliteMessagePayload p2 = new SatelliteMessagePayload(
                SatelliteMessagePayload.MessageType.AID_REQUEST_BURST,
                SatelliteMessagePayload.PriorityLevel.NORMAL_DISPATCH,
                23.81, 90.41, 5, 60, 11, "AID-1"
        );
        SatelliteMessagePayload pCritical = new SatelliteMessagePayload(
                SatelliteMessagePayload.MessageType.EMERGENCY_SOS,
                SatelliteMessagePayload.PriorityLevel.CRITICAL_SOS,
                23.82, 90.42, 3, 100, 12, "SOS-CRIT"
        );

        smallQueue.enqueue(p1);
        smallQueue.enqueue(p2);
        assertEquals(2, smallQueue.getPendingCount());

        // Enqueuing pCritical should evict the lowest priority p1 (ROUTINE_TELEMETRY)
        boolean accepted = smallQueue.enqueue(pCritical);
        assertTrue("High priority packet must be accepted into full queue", accepted);
        assertEquals(2, smallQueue.getPendingCount());

        SatelliteMessagePayload first = smallQueue.dequeue();
        assertEquals(SatelliteMessagePayload.PriorityLevel.CRITICAL_SOS, first.getPriorityLevel());
        SatelliteMessagePayload second = smallQueue.dequeue();
        assertEquals(SatelliteMessagePayload.PriorityLevel.NORMAL_DISPATCH, second.getPriorityLevel());
    }
}
