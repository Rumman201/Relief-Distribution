package com.example.reliefdistribution;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.reliefdistribution.data.supplychain.Depot;
import com.example.reliefdistribution.data.supplychain.DepotStockTransfer;
import com.example.reliefdistribution.data.supplychain.MultiDepotAllocationEngine;
import com.example.reliefdistribution.data.verification.AidHandoverToken;
import com.example.reliefdistribution.data.verification.AidVerificationScannerEngine;
import com.example.reliefdistribution.data.verification.BeneficiaryHandoverValidator;
import com.example.reliefdistribution.data.verification.HandoverReceipt;

import org.junit.Before;
import org.junit.Test;

/**
 * Phase 13 Automated Verification Test Suite.
 * Validates multi-depot supply chain routing, inter-depot stock transfers,
 * cryptographic QR aid verification, anti-replay defense, and fallback OTPs.
 */
public class Phase13SupplyChainQrVerificationTest {

    private static final String SECRET_KEY = "relief_v2_supply_chain_hmac_secret_key";
    private MultiDepotAllocationEngine allocationEngine;
    private AidVerificationScannerEngine scannerEngine;
    private BeneficiaryHandoverValidator otpValidator;

    @Before
    public void setUp() {
        allocationEngine = new MultiDepotAllocationEngine();
        scannerEngine = new AidVerificationScannerEngine();
        otpValidator = new BeneficiaryHandoverValidator();
    }

    // =========================================================================
    // 1. MULTI-DEPOT DISTANCE & ALLOCATION TESTS
    // =========================================================================

    @Test
    public void testDepot_DistanceAndCapacityCalculations() {
        Depot dhakaDepot = new Depot("DEP-DHK", "Dhaka Central Hub", "Tejgaon", 23.76, 90.38, 50000.0, 10000.0, true);
        Depot ctgDepot = new Depot("DEP-CTG", "Chittagong Port Depot", "Agrabad", 22.33, 91.81, 100000.0, 5000.0, true);

        // Distance Dhaka to Chittagong ~200-250 km
        double distance = dhakaDepot.distanceTo(ctgDepot.getLatitude(), ctgDepot.getLongitude());
        assertTrue("Distance between Dhaka and CTG should exceed 200km", distance > 200000.0);
        assertTrue("Distance between Dhaka and CTG should be under 300km", distance < 300000.0);

        assertTrue(dhakaDepot.hasAvailableCapacity(20000.0));
        assertFalse(dhakaDepot.hasAvailableCapacity(45000.0)); // 10k + 45k > 50k
    }

    @Test
    public void testMultiDepotAllocation_FindsClosestDepotWithSufficientStock() {
        // Depot 1: Dhaka (23.76, 90.38)
        Depot dhaka = new Depot("D-1", "Dhaka Central", "Dhaka", 23.76, 90.38, 50000, 0, true);
        // Depot 2: Comilla (23.46, 91.18) - Closer to Feni
        Depot comilla = new Depot("D-2", "Comilla Regional", "Comilla", 23.46, 91.18, 20000, 0, true);
        // Depot 3: Feni Staging (23.01, 91.40) - Closest to Feni disaster zone
        Depot feni = new Depot("D-3", "Feni Field Staging", "Feni", 23.01, 91.40, 10000, 0, true);

        allocationEngine.registerDepot(dhaka);
        allocationEngine.registerDepot(comilla);
        allocationEngine.registerDepot(feni);

        // Target: Disaster in Feni (23.02, 91.39)
        double disasterLat = 23.02;
        double disasterLng = 91.39;

        // Stock: Dhaka has 1000, Comilla has 500, Feni has only 10
        allocationEngine.addStock("D-1", "RICE_10KG", 1000);
        allocationEngine.addStock("D-2", "RICE_10KG", 500);
        allocationEngine.addStock("D-3", "RICE_10KG", 10);

        // Request 1: 5 sacks -> Feni depot is closest and has 10 available
        Depot optimalForSmall = allocationEngine.findOptimalDepot("RICE_10KG", 5, disasterLat, disasterLng);
        assertNotNull(optimalForSmall);
        assertEquals("D-3", optimalForSmall.getDepotId());

        // Request 2: 100 sacks -> Feni only has 10, Comilla has 500 -> Engine selects Comilla!
        Depot optimalForLarge = allocationEngine.findOptimalDepot("RICE_10KG", 100, disasterLat, disasterLng);
        assertNotNull(optimalForLarge);
        assertEquals("D-2", optimalForLarge.getDepotId());

        // Request 3: 800 sacks -> Only Dhaka has enough -> Engine selects Dhaka!
        Depot optimalForBulk = allocationEngine.findOptimalDepot("RICE_10KG", 800, disasterLat, disasterLng);
        assertNotNull(optimalForBulk);
        assertEquals("D-1", optimalForBulk.getDepotId());
    }

    @Test
    public void testMultiDepotAllocation_InterDepotStockTransfer() {
        Depot central = new Depot("D-CENTRAL", "Central", "DHK", 23.76, 90.38, 50000, 0, true);
        Depot field = new Depot("D-FIELD", "Field", "CTG", 22.33, 91.81, 10000, 0, true);

        allocationEngine.registerDepot(central);
        allocationEngine.registerDepot(field);

        allocationEngine.addStock("D-CENTRAL", "WATER_PACK", 500);
        assertEquals(500, allocationEngine.getStock("D-CENTRAL", "WATER_PACK"));
        assertEquals(0, allocationEngine.getStock("D-FIELD", "WATER_PACK"));

        // Create transfer of 200 packs
        DepotStockTransfer transfer = allocationEngine.createTransfer(
                "D-CENTRAL", "D-FIELD", "WATER_PACK", "Drinking Water 5L", 200, "Coord-Admin");

        assertNotNull(transfer);
        assertEquals(DepotStockTransfer.TransferStatus.REQUESTED, transfer.getStatus());
        // Source stock should be reserved (deducted) immediately
        assertEquals(300, allocationEngine.getStock("D-CENTRAL", "WATER_PACK"));

        // Dispatch transfer
        assertTrue(allocationEngine.dispatchTransfer(transfer.getTransferId()));
        assertEquals(DepotStockTransfer.TransferStatus.IN_TRANSIT, transfer.getStatus());

        // Receive transfer at field depot
        assertTrue(allocationEngine.receiveTransfer(transfer.getTransferId()));
        assertEquals(DepotStockTransfer.TransferStatus.RECEIVED, transfer.getStatus());
        // Destination depot now has the 200 packs!
        assertEquals(200, allocationEngine.getStock("D-FIELD", "WATER_PACK"));
    }

    // =========================================================================
    // 2. CRYPTOGRAPHIC QR AID HANDOVER TESTS
    // =========================================================================

    @Test
    public void testAidVerificationScanner_LegitimateQrScan_Success() {
        long now = 1700000000000L;
        AidHandoverToken token = AidHandoverToken.issueToken(
                "TOK-QR-100", "REQ-100", "BEN-100", "Rice", 5, now, 3600000L, SECRET_KEY);

        String qrPayload = token.toQrPayload();

        HandoverReceipt receipt = scannerEngine.processScannedQr(
                qrPayload, SECRET_KEY, "DIST-TRUCK-01", 23.81, 90.41, now + 5000);

        assertNotNull(receipt);
        assertEquals(HandoverReceipt.Status.SUCCESS, receipt.getStatus());
        assertTrue(receipt.isVerified());
        assertEquals("TOK-QR-100", receipt.getTokenId());
        assertEquals("BEN-100", receipt.getBeneficiaryId());
        assertEquals(5, receipt.getQuantity());
        assertTrue(scannerEngine.isTokenRedeemed("TOK-QR-100"));
    }

    @Test
    public void testAidVerificationScanner_ReplayAttackDefense_Rejected() {
        long now = 1700000000000L;
        AidHandoverToken token = AidHandoverToken.issueToken(
                "TOK-QR-200", "REQ-200", "BEN-200", "Medicine", 2, now, 3600000L, SECRET_KEY);

        String qrPayload = token.toQrPayload();

        // First scan at Distributor Van A -> SUCCESS
        HandoverReceipt firstScan = scannerEngine.processScannedQr(
                qrPayload, SECRET_KEY, "DIST-VAN-A", 23.81, 90.41, now + 1000);
        assertEquals(HandoverReceipt.Status.SUCCESS, firstScan.getStatus());

        // Second scan (replay attack at Distributor Van B) -> ALREADY_REDEEMED
        HandoverReceipt secondScan = scannerEngine.processScannedQr(
                qrPayload, SECRET_KEY, "DIST-VAN-B", 23.85, 90.45, now + 2000);
        assertEquals(HandoverReceipt.Status.ALREADY_REDEEMED, secondScan.getStatus());
        assertFalse(secondScan.isVerified());
    }

    @Test
    public void testAidVerificationScanner_TamperedAndExpiredQr_Rejected() {
        long now = 1700000000000L;
        AidHandoverToken token = AidHandoverToken.issueToken(
                "TOK-QR-300", "REQ-300", "BEN-300", "Water", 10, now, 60000L, SECRET_KEY);

        String legitimateQr = token.toQrPayload();

        // Tamper with beneficiary ID
        String tampered = legitimateQr.replace("BEN-300", "BEN-HACKER");
        HandoverReceipt tamperedReceipt = scannerEngine.processScannedQr(
                tampered, SECRET_KEY, "DIST-01", 23.0, 90.0, now + 1000);
        assertEquals(HandoverReceipt.Status.INVALID_SIGNATURE, tamperedReceipt.getStatus());

        // Expired QR verification (tested 2 minutes after issue; TTL was 1 min)
        HandoverReceipt expiredReceipt = scannerEngine.processScannedQr(
                legitimateQr, SECRET_KEY, "DIST-01", 23.0, 90.0, now + 120000L);
        assertEquals(HandoverReceipt.Status.EXPIRED, expiredReceipt.getStatus());

        // Malformed string
        HandoverReceipt malformedReceipt = scannerEngine.processScannedQr(
                "GARBAGE_PAYLOAD", SECRET_KEY, "DIST-01", 23.0, 90.0, now);
        assertEquals(HandoverReceipt.Status.MALFORMED_PAYLOAD, malformedReceipt.getStatus());
    }

    // =========================================================================
    // 3. BENEFICIARY FALLBACK OTP VALIDATION
    // =========================================================================

    @Test
    public void testBeneficiaryHandoverValidator_OtpLifecycle() {
        long now = 1700000000000L;
        String otp = otpValidator.generateOtp("REQ-OTP-1", "BEN-OTP-1", now);

        assertNotNull(otp);
        assertEquals(6, otp.length());
        assertTrue(otp.matches("^\\d{6}$"));

        // Wrong code fails
        assertFalse(otpValidator.verifyAndRedeemOtp("REQ-OTP-1", "000000", now + 1000));

        // Correct code succeeds
        assertTrue(otpValidator.verifyAndRedeemOtp("REQ-OTP-1", otp, now + 2000));

        // Second redemption attempt fails (single use)
        assertFalse(otpValidator.verifyAndRedeemOtp("REQ-OTP-1", otp, now + 3000));

        // Expired OTP fails
        String expiredOtp = otpValidator.generateOtp("REQ-OTP-2", "BEN-OTP-2", now);
        // Verify after 20 minutes (TTL is 15 minutes)
        assertFalse(otpValidator.verifyAndRedeemOtp("REQ-OTP-2", expiredOtp, now + (20 * 60 * 1000L)));
    }
}
