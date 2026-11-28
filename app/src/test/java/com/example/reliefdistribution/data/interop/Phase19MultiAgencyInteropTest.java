package com.example.reliefdistribution.data.interop;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Phase 19 Test Suite: UN OCHA & CAP Multi-Agency Interoperability Protocol.
 * Validates OASIS Common Alerting Protocol (CAP v1.2) XML serialization/parsing,
 * UN OCHA HDX HXL dataset synchronization, and multi-agency dispatch handoff lifecycle.
 */
public class Phase19MultiAgencyInteropTest {

    private static final String TEST_SECRET = "TestSecretKeyForMultiAgencyHandoff2026";
    private MultiAgencyDispatchHandoffEngine handoffEngine;

    @Before
    public void setUp() {
        handoffEngine = new MultiAgencyDispatchHandoffEngine(TEST_SECRET);
    }

    @Test
    public void testCapAlertPayload_XmlSerializationAndParsing() {
        CapAlertPayload original = new CapAlertPayload(
                "BGD-CAP-2026-FLOOD-001",
                "disaster-mgmt@gov.bd",
                "2026-11-28T18:00:00Z",
                CapAlertPayload.Status.ACTUAL,
                CapAlertPayload.MsgType.ALERT,
                CapAlertPayload.Scope.PUBLIC,
                CapAlertPayload.Category.MET,
                "Flash Flood Warning",
                CapAlertPayload.Urgency.IMMEDIATE,
                CapAlertPayload.Severity.EXTREME,
                CapAlertPayload.Certainty.OBSERVED,
                "Catastrophic Inundation in Sunamganj",
                "Water levels exceeded 2.5m above danger benchmark in Surma river basin.",
                "Sunamganj Sadar, Sylhet",
                25.0658,
                91.4073,
                15.5
        );

        String xml = original.toCapXml();
        assertNotNull(xml);
        assertTrue(xml.contains("<identifier>BGD-CAP-2026-FLOOD-001</identifier>"));
        assertTrue(xml.contains("<urgency>Immediate</urgency>"));
        assertTrue(xml.contains("<severity>Extreme</severity>"));
        assertTrue(xml.contains("<circle>25.06580,91.40730,15.50</circle>"));

        CapAlertPayload parsed = CapAlertPayload.fromCapXml(xml);
        assertEquals("BGD-CAP-2026-FLOOD-001", parsed.getIdentifier());
        assertEquals("disaster-mgmt@gov.bd", parsed.getSender());
        assertEquals("Flash Flood Warning", parsed.getEvent());
        assertEquals(CapAlertPayload.Urgency.IMMEDIATE, parsed.getUrgency());
        assertEquals(CapAlertPayload.Severity.EXTREME, parsed.getSeverity());
        assertEquals(CapAlertPayload.Certainty.OBSERVED, parsed.getCertainty());
        assertEquals(25.0658, parsed.getLatitude(), 0.0001);
        assertEquals(91.4073, parsed.getLongitude(), 0.0001);
        assertEquals(15.5, parsed.getRadiusKm(), 0.01);
    }

    @Test
    public void testCapAlertPayload_PriorityScoringAndLifeThreatening() {
        CapAlertPayload severeAlert = new CapAlertPayload(
                "ALERT-001", "sender@test.org", "2026-11-28T12:00:00Z",
                CapAlertPayload.Status.ACTUAL, CapAlertPayload.MsgType.ALERT, CapAlertPayload.Scope.PUBLIC,
                CapAlertPayload.Category.RESCUE, "Structural Collapse",
                CapAlertPayload.Urgency.IMMEDIATE, CapAlertPayload.Severity.EXTREME, CapAlertPayload.Certainty.OBSERVED,
                "Building Collapse", "Rescue needed", "Dhaka", 23.8103, 90.4125, 5.0
        );
        assertEquals(100, severeAlert.calculatePriorityScore()); // 40 + 40 + 20
        assertTrue(severeAlert.isLifeThreatening());

        CapAlertPayload minorAlert = new CapAlertPayload(
                "ALERT-002", "sender@test.org", "2026-11-28T12:00:00Z",
                CapAlertPayload.Status.ACTUAL, CapAlertPayload.MsgType.ALERT, CapAlertPayload.Scope.PUBLIC,
                CapAlertPayload.Category.ENV, "Minor Smog",
                CapAlertPayload.Urgency.FUTURE, CapAlertPayload.Severity.MINOR, CapAlertPayload.Certainty.POSSIBLE,
                "Air Quality Advisory", "Advisory", "Dhaka", 23.8103, 90.4125, 10.0
        );
        assertEquals(23, minorAlert.calculatePriorityScore()); // 10 + 5 + 8
        assertFalse(minorAlert.isLifeThreatening());
    }

    @Test
    public void testHdxDataSyncAdapter_GenerateAndParseHxlCsv() {
        List<HdxDisasterDataSyncAdapter.HdxReliefRecord> records = new ArrayList<>();
        records.add(new HdxDisasterDataSyncAdapter.HdxReliefRecord(
                "REC-001", "Sylhet", 24.8949, 91.8687, 450, "FOOD", "DELIVERED", "BDRCS", "2026-11-28T10:00:00Z"
        ));
        records.add(new HdxDisasterDataSyncAdapter.HdxReliefRecord(
                "REC-002", "Sunamganj", 25.0658, 91.4073, 1200, "WATER", "DISPATCHED", "WFP", "2026-11-28T11:30:00Z"
        ));

        String hxlCsv = HdxDisasterDataSyncAdapter.generateHxlCsv(records);
        assertTrue(hxlCsv.contains("#affected+id"));
        assertTrue(hxlCsv.contains("#loc+district"));
        assertTrue(hxlCsv.contains("REC-001,Sylhet"));
        assertTrue(hxlCsv.contains("REC-002,Sunamganj"));

        List<HdxDisasterDataSyncAdapter.HdxReliefRecord> parsed = HdxDisasterDataSyncAdapter.parseHxlCsv(hxlCsv);
        assertEquals(2, parsed.size());
        assertEquals("REC-001", parsed.get(0).getRecordId());
        assertEquals("Sylhet", parsed.get(0).getDistrict());
        assertEquals(450, parsed.get(0).getBeneficiaryCount());
        assertEquals("WFP", parsed.get(1).getLeadAgency());
        assertEquals(1200, parsed.get(1).getBeneficiaryCount());
    }

    @Test
    public void testHdxDataSyncAdapter_DatasetDigestAndAggregation() {
        List<HdxDisasterDataSyncAdapter.HdxReliefRecord> records = new ArrayList<>();
        records.add(new HdxDisasterDataSyncAdapter.HdxReliefRecord(
                "REC-101", "Kurigram", 25.8054, 89.6362, 300, "SHELTER", "PENDING", "RDS", "2026-11-28T09:00:00Z"
        ));
        records.add(new HdxDisasterDataSyncAdapter.HdxReliefRecord(
                "REC-102", "Kurigram", 25.8150, 89.6450, 500, "MEDICAL", "DISPATCHED", "FSCD", "2026-11-28T09:30:00Z"
        ));
        records.add(new HdxDisasterDataSyncAdapter.HdxReliefRecord(
                "REC-103", "Gaibandha", 25.3288, 89.5430, 200, "FOOD", "DELIVERED", "NGO", "2026-11-28T10:00:00Z"
        ));

        assertEquals(1000, HdxDisasterDataSyncAdapter.calculateTotalBeneficiaries(records));

        List<HdxDisasterDataSyncAdapter.HdxReliefRecord> kurigram = HdxDisasterDataSyncAdapter.filterByDistrict(records, "Kurigram");
        assertEquals(2, kurigram.size());
        assertEquals(800, HdxDisasterDataSyncAdapter.calculateTotalBeneficiaries(kurigram));

        String digest1 = HdxDisasterDataSyncAdapter.computeDatasetDigest(records);
        String digest2 = HdxDisasterDataSyncAdapter.computeDatasetDigest(records);
        assertNotNull(digest1);
        assertEquals(64, digest1.length()); // SHA-256 hex string
        assertEquals(digest1, digest2);
    }

    @Test
    public void testMultiAgencyDispatchHandoff_SuccessfulLifecycle() {
        long t0 = 1764350000000L;

        // 1. Initiate
        MultiAgencyDispatchHandoffEngine.HandoffRecord r1 = handoffEngine.initiateHandoff(
                "HANDOFF-001",
                "DISPATCH-99",
                MultiAgencyDispatchHandoffEngine.PartnerAgency.LOCAL_NGO_ALLIANCE,
                MultiAgencyDispatchHandoffEngine.PartnerAgency.BANGLADESH_RED_CRESCENT_SOCIETY,
                350,
                "HIGH_ENERGY_BISCUITS",
                t0
        );
        assertEquals(MultiAgencyDispatchHandoffEngine.HandoffStatus.INITIATED, r1.getStatus());
        assertNotNull(r1.getTokenSignature());

        // 2. Transmit
        MultiAgencyDispatchHandoffEngine.HandoffRecord r2 = handoffEngine.markTransmitted("HANDOFF-001", t0 + 1000);
        assertEquals(MultiAgencyDispatchHandoffEngine.HandoffStatus.TRANSMITTED, r2.getStatus());

        // 3. Acknowledge
        MultiAgencyDispatchHandoffEngine.HandoffRecord r3 = handoffEngine.acknowledgeHandoff("HANDOFF-001", t0 + 5000);
        assertEquals(MultiAgencyDispatchHandoffEngine.HandoffStatus.ACKNOWLEDGED, r3.getStatus());

        // 4. Accept with valid signature
        MultiAgencyDispatchHandoffEngine.HandoffRecord r4 = handoffEngine.acceptHandoff("HANDOFF-001", r1.getTokenSignature(), t0 + 10000);
        assertEquals(MultiAgencyDispatchHandoffEngine.HandoffStatus.ACCEPTED, r4.getStatus());

        // 5. Complete
        MultiAgencyDispatchHandoffEngine.HandoffRecord r5 = handoffEngine.completeHandoff("HANDOFF-001", t0 + 60000);
        assertEquals(MultiAgencyDispatchHandoffEngine.HandoffStatus.TRANSFER_COMPLETE, r5.getStatus());
    }

    @Test(expected = SecurityException.class)
    public void testMultiAgencyDispatchHandoff_RejectsInvalidSignature() {
        long t0 = 1764350000000L;
        handoffEngine.initiateHandoff(
                "HANDOFF-SEC", "DISPATCH-1",
                MultiAgencyDispatchHandoffEngine.PartnerAgency.LOCAL_NGO_ALLIANCE,
                MultiAgencyDispatchHandoffEngine.PartnerAgency.UN_WORLD_FOOD_PROGRAM,
                100, "WATER", t0
        );
        handoffEngine.markTransmitted("HANDOFF-SEC", t0 + 1000);
        handoffEngine.acknowledgeHandoff("HANDOFF-SEC", t0 + 2000);

        // Attempt accept with forged signature
        handoffEngine.acceptHandoff("HANDOFF-SEC", "invalid_forged_hmac_token", t0 + 3000);
    }

    @Test
    public void testMultiAgencyDispatchHandoff_AutoEscalationOnTimeout() {
        long t0 = 1764350000000L;
        handoffEngine.initiateHandoff(
                "HANDOFF-TIMEOUT", "DISPATCH-TO",
                MultiAgencyDispatchHandoffEngine.PartnerAgency.LOCAL_NGO_ALLIANCE,
                MultiAgencyDispatchHandoffEngine.PartnerAgency.LOCAL_NGO_ALLIANCE,
                500, "MEDICAL_KITS", t0
        );
        handoffEngine.markTransmitted("HANDOFF-TIMEOUT", t0 + 1000);

        // Within SLA (30 min = 1,800,000 ms)
        MultiAgencyDispatchHandoffEngine.HandoffRecord stillPending = handoffEngine.evaluateTimeoutAndEscalate(
                "HANDOFF-TIMEOUT", t0 + 60000, 1800000L
        );
        assertEquals(MultiAgencyDispatchHandoffEngine.HandoffStatus.TRANSMITTED, stillPending.getStatus());

        // Past SLA (35 min elapsed)
        MultiAgencyDispatchHandoffEngine.HandoffRecord escalated = handoffEngine.evaluateTimeoutAndEscalate(
                "HANDOFF-TIMEOUT", t0 + 2100000L, 1800000L
        );
        assertEquals(MultiAgencyDispatchHandoffEngine.HandoffStatus.TIMEOUT_ESCALATED, escalated.getStatus());
        assertEquals(MultiAgencyDispatchHandoffEngine.PartnerAgency.ARMED_FORCES_DIVISION, escalated.getTargetAgency());
        assertTrue(escalated.getRemarks().contains("Auto-escalated to Armed Forces Division"));
    }
}
