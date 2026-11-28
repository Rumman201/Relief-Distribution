package com.example.reliefdistribution.data.verification;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Version 2.0 Optical QR Aid Verification Engine.
 * Verifies HMAC-SHA256 tokens scanned from beneficiary screens or paper cards,
 * records audit receipts, and blocks double-redemption replay attempts.
 */
public final class AidVerificationScannerEngine {

    private final ConcurrentHashMap<String, HandoverReceipt> redeemedReceipts = new ConcurrentHashMap<>();
    private final Object lock = new Object();

    /**
     * Verifies scanned QR payload and records handover receipt.
     */
    @NonNull
    public HandoverReceipt processScannedQr(@Nullable String qrPayload,
                                           @NonNull String secretKey,
                                           @NonNull String distributorId,
                                           double handoverLatitude,
                                           double handoverLongitude,
                                           long currentTimeMillis) {
        String receiptId = "RCP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        if (qrPayload == null || !qrPayload.startsWith("TOK_V2|")) {
            return new HandoverReceipt(receiptId, "UNKNOWN", "UNKNOWN", "UNKNOWN", distributorId,
                    "UNKNOWN", 0, currentTimeMillis, handoverLatitude, handoverLongitude,
                    HandoverReceipt.Status.MALFORMED_PAYLOAD);
        }

        // Parse token structure
        String[] parts = qrPayload.split("\\|");
        if (parts.length != 9) {
            return new HandoverReceipt(receiptId, "UNKNOWN", "UNKNOWN", "UNKNOWN", distributorId,
                    "UNKNOWN", 0, currentTimeMillis, handoverLatitude, handoverLongitude,
                    HandoverReceipt.Status.MALFORMED_PAYLOAD);
        }

        String tokenId = parts[1];
        String requestId = parts[2];
        String beneficiaryId = parts[3];
        String reliefType = parts[4];
        int quantity;
        try {
            quantity = Integer.parseInt(parts[5]);
        } catch (NumberFormatException e) {
            return new HandoverReceipt(receiptId, tokenId, requestId, beneficiaryId, distributorId,
                    reliefType, 0, currentTimeMillis, handoverLatitude, handoverLongitude,
                    HandoverReceipt.Status.MALFORMED_PAYLOAD);
        }

        synchronized (lock) {
            // Anti-replay defense: check if already redeemed
            if (redeemedReceipts.containsKey(tokenId)) {
                return new HandoverReceipt(receiptId, tokenId, requestId, beneficiaryId, distributorId,
                        reliefType, quantity, currentTimeMillis, handoverLatitude, handoverLongitude,
                        HandoverReceipt.Status.ALREADY_REDEEMED);
            }

            // Cryptographic validation
            AidHandoverToken verified = AidHandoverToken.parseAndVerify(qrPayload, secretKey, currentTimeMillis);
            if (verified == null) {
                // Determine whether expired or invalid signature
                try {
                    long expiresAt = Long.parseLong(parts[7]);
                    if (currentTimeMillis > expiresAt) {
                        return new HandoverReceipt(receiptId, tokenId, requestId, beneficiaryId, distributorId,
                                reliefType, quantity, currentTimeMillis, handoverLatitude, handoverLongitude,
                                HandoverReceipt.Status.EXPIRED);
                    }
                } catch (Exception ignored) {
                }
                return new HandoverReceipt(receiptId, tokenId, requestId, beneficiaryId, distributorId,
                        reliefType, quantity, currentTimeMillis, handoverLatitude, handoverLongitude,
                        HandoverReceipt.Status.INVALID_SIGNATURE);
            }

            // Successful redemption
            HandoverReceipt successReceipt = new HandoverReceipt(
                    receiptId, tokenId, requestId, beneficiaryId, distributorId,
                    reliefType, quantity, currentTimeMillis, handoverLatitude, handoverLongitude,
                    HandoverReceipt.Status.SUCCESS);

            redeemedReceipts.put(tokenId, successReceipt);
            return successReceipt;
        }
    }

    public boolean isTokenRedeemed(@NonNull String tokenId) {
        return redeemedReceipts.containsKey(tokenId);
    }

    @Nullable
    public HandoverReceipt getReceipt(@NonNull String tokenId) {
        return redeemedReceipts.get(tokenId);
    }

    public int getRedeemedCount() {
        return redeemedReceipts.size();
    }

    public void clear() {
        redeemedReceipts.clear();
    }
}
