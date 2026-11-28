package com.example.reliefdistribution.data.interop;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Multi-Agency Disaster Relief Dispatch Handoff State Machine & Security Engine.
 * Governs the lifecycle of cross-organizational aid delegation between Relief Distribution System
 * and international / national disaster response agencies (BDRCS, UN WFP, Armed Forces, FSCD).
 */
public final class MultiAgencyDispatchHandoffEngine {

    public enum PartnerAgency {
        BANGLADESH_RED_CRESCENT_SOCIETY("BDRCS", "Bangladesh Red Crescent Society"),
        UN_WORLD_FOOD_PROGRAM("WFP", "United Nations World Food Programme"),
        ARMED_FORCES_DIVISION("AFD", "Armed Forces Division - Disaster Relief Wing"),
        FIRE_SERVICE_CIVIL_DEFENSE("FSCD", "Fire Service and Civil Defence"),
        LOCAL_NGO_ALLIANCE("NGO", "National NGO Disaster Coordination Alliance");

        private final String code;
        private final String displayName;

        PartnerAgency(String code, String displayName) {
            this.code = code;
            this.displayName = displayName;
        }

        @NonNull
        public String getCode() { return code; }
        @NonNull
        public String getDisplayName() { return displayName; }
    }

    public enum HandoffStatus {
        INITIATED,
        TRANSMITTED,
        ACKNOWLEDGED,
        ACCEPTED,
        TRANSFER_COMPLETE,
        REJECTED,
        TIMEOUT_ESCALATED,
        REVERTED
    }

    public static final class HandoffRecord {
        private final String handoffId;
        private final String dispatchRequestId;
        private final PartnerAgency sourceAgency;
        private final PartnerAgency targetAgency;
        private final int beneficiaryCount;
        private final String reliefType;
        private final HandoffStatus status;
        private final long initiatedTimestamp;
        private final long lastUpdatedTimestamp;
        private final String tokenSignature;
        private final String remarks;

        public HandoffRecord(@NonNull String handoffId,
                             @NonNull String dispatchRequestId,
                             @NonNull PartnerAgency sourceAgency,
                             @NonNull PartnerAgency targetAgency,
                             int beneficiaryCount,
                             @NonNull String reliefType,
                             @NonNull HandoffStatus status,
                             long initiatedTimestamp,
                             long lastUpdatedTimestamp,
                             @NonNull String tokenSignature,
                             @Nullable String remarks) {
            this.handoffId = Objects.requireNonNull(handoffId, "handoffId cannot be null");
            this.dispatchRequestId = Objects.requireNonNull(dispatchRequestId, "dispatchRequestId cannot be null");
            this.sourceAgency = Objects.requireNonNull(sourceAgency, "sourceAgency cannot be null");
            this.targetAgency = Objects.requireNonNull(targetAgency, "targetAgency cannot be null");
            this.beneficiaryCount = Math.max(1, beneficiaryCount);
            this.reliefType = Objects.requireNonNull(reliefType, "reliefType cannot be null");
            this.status = Objects.requireNonNull(status, "status cannot be null");
            this.initiatedTimestamp = initiatedTimestamp;
            this.lastUpdatedTimestamp = lastUpdatedTimestamp;
            this.tokenSignature = Objects.requireNonNull(tokenSignature, "tokenSignature cannot be null");
            this.remarks = remarks != null ? remarks : "";
        }

        @NonNull public String getHandoffId() { return handoffId; }
        @NonNull public String getDispatchRequestId() { return dispatchRequestId; }
        @NonNull public PartnerAgency getSourceAgency() { return sourceAgency; }
        @NonNull public PartnerAgency getTargetAgency() { return targetAgency; }
        public int getBeneficiaryCount() { return beneficiaryCount; }
        @NonNull public String getReliefType() { return reliefType; }
        @NonNull public HandoffStatus getStatus() { return status; }
        public long getInitiatedTimestamp() { return initiatedTimestamp; }
        public long getLastUpdatedTimestamp() { return lastUpdatedTimestamp; }
        @NonNull public String getTokenSignature() { return tokenSignature; }
        @NonNull public String getRemarks() { return remarks; }
    }

    private final Map<String, HandoffRecord> handoffRepository = new ConcurrentHashMap<>();
    private final String secretKey;

    public MultiAgencyDispatchHandoffEngine(@NonNull String secretKey) {
        this.secretKey = Objects.requireNonNull(secretKey, "secretKey cannot be null");
    }

    /**
     * Initiates a new multi-agency dispatch handoff with cryptographic signature.
     */
    @NonNull
    public HandoffRecord initiateHandoff(@NonNull String handoffId,
                                        @NonNull String dispatchRequestId,
                                        @NonNull PartnerAgency sourceAgency,
                                        @NonNull PartnerAgency targetAgency,
                                        int beneficiaryCount,
                                        @NonNull String reliefType,
                                        long nowMillis) {
        String signature = generateSignature(handoffId, dispatchRequestId, targetAgency.getCode(), nowMillis, secretKey);
        HandoffRecord record = new HandoffRecord(
                handoffId,
                dispatchRequestId,
                sourceAgency,
                targetAgency,
                beneficiaryCount,
                reliefType,
                HandoffStatus.INITIATED,
                nowMillis,
                nowMillis,
                signature,
                "Handoff initiated"
        );
        handoffRepository.put(handoffId, record);
        return record;
    }

    /**
     * Marks handoff as transmitted across external API/satellite mesh.
     */
    @NonNull
    public HandoffRecord markTransmitted(@NonNull String handoffId, long nowMillis) {
        HandoffRecord existing = getRecordOrThrow(handoffId);
        if (existing.getStatus() != HandoffStatus.INITIATED) {
            throw new IllegalStateException("Handoff cannot be marked transmitted from status: " + existing.getStatus());
        }
        HandoffRecord updated = new HandoffRecord(
                existing.getHandoffId(), existing.getDispatchRequestId(), existing.getSourceAgency(), existing.getTargetAgency(),
                existing.getBeneficiaryCount(), existing.getReliefType(), HandoffStatus.TRANSMITTED,
                existing.getInitiatedTimestamp(), nowMillis, existing.getTokenSignature(), "Transmitted to " + existing.getTargetAgency().getCode()
        );
        handoffRepository.put(handoffId, updated);
        return updated;
    }

    /**
     * Acknowledges receipt by target agency.
     */
    @NonNull
    public HandoffRecord acknowledgeHandoff(@NonNull String handoffId, long nowMillis) {
        HandoffRecord existing = getRecordOrThrow(handoffId);
        if (existing.getStatus() != HandoffStatus.TRANSMITTED) {
            throw new IllegalStateException("Handoff cannot be acknowledged from status: " + existing.getStatus());
        }
        HandoffRecord updated = new HandoffRecord(
                existing.getHandoffId(), existing.getDispatchRequestId(), existing.getSourceAgency(), existing.getTargetAgency(),
                existing.getBeneficiaryCount(), existing.getReliefType(), HandoffStatus.ACKNOWLEDGED,
                existing.getInitiatedTimestamp(), nowMillis, existing.getTokenSignature(), "Acknowledged by " + existing.getTargetAgency().getCode()
        );
        handoffRepository.put(handoffId, updated);
        return updated;
    }

    /**
     * Accepts handoff with token verification.
     */
    @NonNull
    public HandoffRecord acceptHandoff(@NonNull String handoffId, @NonNull String signatureToken, long nowMillis) {
        HandoffRecord existing = getRecordOrThrow(handoffId);
        if (existing.getStatus() != HandoffStatus.ACKNOWLEDGED && existing.getStatus() != HandoffStatus.TRANSMITTED) {
            throw new IllegalStateException("Handoff cannot be accepted from status: " + existing.getStatus());
        }
        if (!verifySignature(existing.getHandoffId(), existing.getDispatchRequestId(), existing.getTargetAgency().getCode(), existing.getInitiatedTimestamp(), secretKey, signatureToken)) {
            throw new SecurityException("Cryptographic signature verification failed for handoff: " + handoffId);
        }
        HandoffRecord updated = new HandoffRecord(
                existing.getHandoffId(), existing.getDispatchRequestId(), existing.getSourceAgency(), existing.getTargetAgency(),
                existing.getBeneficiaryCount(), existing.getReliefType(), HandoffStatus.ACCEPTED,
                existing.getInitiatedTimestamp(), nowMillis, existing.getTokenSignature(), "Accepted by " + existing.getTargetAgency().getCode()
        );
        handoffRepository.put(handoffId, updated);
        return updated;
    }

    /**
     * Completes handoff when aid delivery is executed.
     */
    @NonNull
    public HandoffRecord completeHandoff(@NonNull String handoffId, long nowMillis) {
        HandoffRecord existing = getRecordOrThrow(handoffId);
        if (existing.getStatus() != HandoffStatus.ACCEPTED) {
            throw new IllegalStateException("Handoff cannot be completed from status: " + existing.getStatus());
        }
        HandoffRecord updated = new HandoffRecord(
                existing.getHandoffId(), existing.getDispatchRequestId(), existing.getSourceAgency(), existing.getTargetAgency(),
                existing.getBeneficiaryCount(), existing.getReliefType(), HandoffStatus.TRANSFER_COMPLETE,
                existing.getInitiatedTimestamp(), nowMillis, existing.getTokenSignature(), "Transfer successfully completed"
        );
        handoffRepository.put(handoffId, updated);
        return updated;
    }

    /**
     * Rejects handoff by target agency.
     */
    @NonNull
    public HandoffRecord rejectHandoff(@NonNull String handoffId, @NonNull String reason, long nowMillis) {
        HandoffRecord existing = getRecordOrThrow(handoffId);
        HandoffRecord updated = new HandoffRecord(
                existing.getHandoffId(), existing.getDispatchRequestId(), existing.getSourceAgency(), existing.getTargetAgency(),
                existing.getBeneficiaryCount(), existing.getReliefType(), HandoffStatus.REJECTED,
                existing.getInitiatedTimestamp(), nowMillis, existing.getTokenSignature(), "Rejected: " + reason
        );
        handoffRepository.put(handoffId, updated);
        return updated;
    }

    /**
     * Evaluates SLA timeout for pending handoffs and escalates to Armed Forces Division if unacknowledged.
     */
    @Nullable
    public HandoffRecord evaluateTimeoutAndEscalate(@NonNull String handoffId, long nowMillis, long timeoutWindowMillis) {
        HandoffRecord existing = getRecordOrThrow(handoffId);
        if (existing.getStatus() == HandoffStatus.TRANSMITTED || existing.getStatus() == HandoffStatus.ACKNOWLEDGED) {
            long elapsed = nowMillis - existing.getLastUpdatedTimestamp();
            if (elapsed > timeoutWindowMillis) {
                // Escalate to Armed Forces Division
                HandoffRecord escalated = new HandoffRecord(
                        existing.getHandoffId(), existing.getDispatchRequestId(), existing.getSourceAgency(),
                        PartnerAgency.ARMED_FORCES_DIVISION,
                        existing.getBeneficiaryCount(), existing.getReliefType(),
                        HandoffStatus.TIMEOUT_ESCALATED,
                        existing.getInitiatedTimestamp(), nowMillis, existing.getTokenSignature(),
                        "SLA timeout (" + elapsed + "ms) exceeded. Auto-escalated to Armed Forces Division."
                );
                handoffRepository.put(handoffId, escalated);
                return escalated;
            }
        }
        return existing;
    }

    @NonNull
    public Map<String, HandoffRecord> getHandoffRepository() {
        return Collections.unmodifiableMap(handoffRepository);
    }

    @NonNull
    private HandoffRecord getRecordOrThrow(@NonNull String handoffId) {
        HandoffRecord record = handoffRepository.get(handoffId);
        if (record == null) {
            throw new IllegalArgumentException("Handoff record not found: " + handoffId);
        }
        return record;
    }

    @NonNull
    public static String generateSignature(@NonNull String handoffId,
                                           @NonNull String requestId,
                                           @NonNull String agencyCode,
                                           long timestamp,
                                           @NonNull String secretKey) {
        try {
            String raw = handoffId + ":" + requestId + ":" + agencyCode + ":" + timestamp;
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] signatureBytes = mac.doFinal(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(signatureBytes.length * 2);
            for (byte b : signatureBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("HMAC computation failed", e);
        }
    }

    public static boolean verifySignature(@NonNull String handoffId,
                                          @NonNull String requestId,
                                          @NonNull String agencyCode,
                                          long timestamp,
                                          @NonNull String secretKey,
                                          @NonNull String expectedSignature) {
        String computed = generateSignature(handoffId, requestId, agencyCode, timestamp, secretKey);
        return MessageDigest.isEqual(
                computed.getBytes(StandardCharsets.UTF_8),
                expectedSignature.getBytes(StandardCharsets.UTF_8)
        );
    }
}
