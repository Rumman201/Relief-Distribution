package com.example.reliefdistribution;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.reliefdistribution.data.mesh.MeshReliefPayload;
import com.example.reliefdistribution.data.mesh.MeshSyncManager;
import com.example.reliefdistribution.data.spatial.HazardSpatialIndex;
import com.example.reliefdistribution.data.spatial.HazardZone;
import com.example.reliefdistribution.data.verification.AidHandoverToken;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

/**
 * Phase 11 / Version 2.0 Foundation Architecture Verification Test Suite.
 * Rigorously validates QR handover tokens, spatial hazard zones, and mesh packet synchronization.
 */
public class Phase11Version2UpgradeTest {

    private static final String TEST_SECRET_KEY = "relief_v2_disaster_secret_key_999";
    private HazardSpatialIndex hazardIndex;
    private MeshSyncManager meshSyncManager;

    @Before
    public void setUp() {
        hazardIndex = new HazardSpatialIndex();
        meshSyncManager = new MeshSyncManager();
    }

    // =========================================================================
    // 1. AID HANDOVER TOKEN & QR VERIFICATION TESTS
    // =========================================================================

    @Test
    public void testAidHandoverToken_IssueAndVerify_Success() {
        long now = 1700000000000L;
        AidHandoverToken token = AidHandoverToken.issueToken(
                "TOK-001",
                "REQ-101",
                "BEN-888",
                "Food",
                10,
                now,
                3600000L, // 1 hour validity
                TEST_SECRET_KEY
        );

        assertNotNull(token);
        assertEquals("TOK-001", token.getTokenId());
        assertEquals("REQ-101", token.getRequestId());
        assertEquals("BEN-888", token.getBeneficiaryId());
        assertEquals("Food", token.getReliefType());
        assertEquals(10, token.getQuantity());
        assertFalse(token.isExpired(now + 1000));
        assertTrue(token.isExpired(now + 4000000));

        String qrPayload = token.toQrPayload();
        assertNotNull(qrPayload);
        assertTrue(qrPayload.startsWith("TOK_V2|TOK-001|"));

        // Parse and verify against correct secret key
        AidHandoverToken verified = AidHandoverToken.parseAndVerify(qrPayload, TEST_SECRET_KEY, now + 5000);
        assertNotNull("Verified token must not be null", verified);
        assertEquals(token.getTokenId(), verified.getTokenId());
        assertEquals(token.getSignature(), verified.getSignature());
    }

    @Test
    public void testAidHandoverToken_TamperedPayload_Rejected() {
        long now = 1700000000000L;
        AidHandoverToken token = AidHandoverToken.issueToken(
                "TOK-002",
                "REQ-102",
                "BEN-999",
                "Medicine",
                5,
                now,
                3600000L,
                TEST_SECRET_KEY
        );

        String legitimateQr = token.toQrPayload();

        // Attacker attempts to change quantity from 5 to 50
        String tamperedQr = legitimateQr.replace("|5|", "|50|");
        AidHandoverToken tamperedResult = AidHandoverToken.parseAndVerify(tamperedQr, TEST_SECRET_KEY, now + 1000);
        assertNull("Tampered payload must fail cryptographic verification", tamperedResult);

        // Attacker attempts to forge signature with wrong key
        AidHandoverToken wrongKeyResult = AidHandoverToken.parseAndVerify(legitimateQr, "wrong_secret_key", now + 1000);
        assertNull("Verification with incorrect secret key must fail", wrongKeyResult);
    }

    @Test
    public void testAidHandoverToken_ExpiredToken_Rejected() {
        long now = 1700000000000L;
        AidHandoverToken token = AidHandoverToken.issueToken(
                "TOK-003",
                "REQ-103",
                "BEN-777",
                "Water",
                20,
                now,
                60000L, // 1 minute validity
                TEST_SECRET_KEY
        );

        String qr = token.toQrPayload();
        // Verify after 2 minutes
        AidHandoverToken expiredResult = AidHandoverToken.parseAndVerify(qr, TEST_SECRET_KEY, now + 120000L);
        assertNull("Expired token must be rejected upon parsing", expiredResult);
    }

    // =========================================================================
    // 2. DISASTER HAZARD ZONE & SPATIAL INDEX TESTS
    // =========================================================================

    @Test
    public void testHazardZone_HaversineContainment_Success() {
        // Center: Dhaka University (23.7337, 90.3928) with 500m radius
        HazardZone floodZone = new HazardZone(
                "HAZ-001",
                "Dhaka University Inundation",
                HazardZone.HazardType.FLOOD,
                HazardZone.Severity.HIGH,
                23.7337,
                90.3928,
                500.0,
                true,
                System.currentTimeMillis()
        );

        // Coordinate ~100m away (inside)
        assertTrue(floodZone.containsCoordinate(23.7340, 90.3930));

        // Coordinate ~5km away (outside)
        assertFalse(floodZone.containsCoordinate(23.7800, 90.4100));

        // Inactive zone should return false even when point is inside
        HazardZone inactiveZone = new HazardZone(
                "HAZ-002",
                "Cleared Mudslide",
                HazardZone.HazardType.MUDSLIDE,
                HazardZone.Severity.LOW,
                23.7337,
                90.3928,
                500.0,
                false,
                System.currentTimeMillis()
        );
        assertFalse("Inactive hazard must not contain coordinates",
                inactiveZone.containsCoordinate(23.7340, 90.3930));
    }

    @Test
    public void testHazardSpatialIndex_RouteSafetyCheck() {
        HazardZone criticalBridge = new HazardZone(
                "HAZ-003",
                "Buriganga Bridge Collapse",
                HazardZone.HazardType.BRIDGE_COLLAPSE,
                HazardZone.Severity.CRITICAL,
                23.7050,
                90.4100,
                300.0,
                true,
                System.currentTimeMillis()
        );
        hazardIndex.addHazardZone(criticalBridge);

        assertEquals(1, hazardIndex.getActiveHazardCount());

        // Point near collapsed bridge is unsafe
        assertFalse("Point inside critical hazard must be unsafe",
                hazardIndex.isSafeCoordinate(23.7051, 90.4101));

        // Point distant from collapsed bridge is safe
        assertTrue("Point far from hazard must be safe",
                hazardIndex.isSafeCoordinate(23.7500, 90.4000));

        List<HazardZone> intersecting = hazardIndex.findIntersectingHazards(23.7051, 90.4101);
        assertEquals(1, intersecting.size());
        assertEquals("HAZ-003", intersecting.get(0).getZoneId());
    }

    // =========================================================================
    // 3. MESH RELIEF RELAY & SYNC MANAGER TESTS
    // =========================================================================

    @Test
    public void testMeshReliefPayload_SerializationAndHop() {
        MeshReliefPayload payload = new MeshReliefPayload(
                "PKT-1001",
                "DEV-A",
                "SURV-01",
                "Water",
                15,
                23.8103,
                90.4125,
                85.0,
                1700000000000L,
                0,
                3
        );

        assertTrue(payload.canHop());
        String json = payload.toJson();
        assertNotNull(json);

        MeshReliefPayload deserialized = MeshReliefPayload.fromJson(json);
        assertNotNull(deserialized);
        assertEquals(payload.getPacketId(), deserialized.getPacketId());
        assertEquals(payload.getUrgencyScore(), deserialized.getUrgencyScore(), 0.001);

        MeshReliefPayload hop1 = payload.incrementHop("DEV-B");
        assertEquals(1, hop1.getHopCount());
        assertEquals("DEV-B", hop1.getSenderDeviceId());
        assertTrue(hop1.canHop());

        MeshReliefPayload hop3 = hop1.incrementHop("DEV-C").incrementHop("DEV-D");
        assertEquals(3, hop3.getHopCount());
        assertFalse("Packet reaching max hops must not hop further", hop3.canHop());
    }

    @Test
    public void testMeshSyncManager_DeduplicationAndUrgencyPriority() {
        MeshReliefPayload lowUrgency = new MeshReliefPayload(
                "PKT-LOW", "DEV-1", "S1", "Food", 5, 23.0, 90.0, 30.0, 1000L, 0, 5);
        MeshReliefPayload criticalUrgency = new MeshReliefPayload(
                "PKT-CRIT", "DEV-2", "S2", "Medicine", 2, 23.0, 90.0, 95.0, 2000L, 0, 5);
        MeshReliefPayload mediumUrgency = new MeshReliefPayload(
                "PKT-MED", "DEV-3", "S3", "Water", 10, 23.0, 90.0, 60.0, 1500L, 0, 5);

        // Receive low first, then critical, then medium
        assertTrue(meshSyncManager.receivePacket(lowUrgency));
        assertTrue(meshSyncManager.receivePacket(criticalUrgency));
        assertTrue(meshSyncManager.receivePacket(mediumUrgency));

        // Duplicate transmission of critical should be rejected
        assertFalse("Duplicate packet must be dropped", meshSyncManager.receivePacket(criticalUrgency));
        assertEquals(3, meshSyncManager.getPendingQueueSize());
        assertEquals(3, meshSyncManager.getSeenPacketCount());

        // Polling queue must retrieve highest urgency first
        MeshReliefPayload first = meshSyncManager.pollHighestPriorityPacket();
        assertNotNull(first);
        assertEquals("PKT-CRIT", first.getPacketId());

        MeshReliefPayload second = meshSyncManager.pollHighestPriorityPacket();
        assertNotNull(second);
        assertEquals("PKT-MED", second.getPacketId());

        MeshReliefPayload third = meshSyncManager.pollHighestPriorityPacket();
        assertNotNull(third);
        assertEquals("PKT-LOW", third.getPacketId());

        assertEquals(0, meshSyncManager.getPendingQueueSize());
    }
}
