package com.example.reliefdistribution.data.verification;

import androidx.annotation.NonNull;

import java.util.Objects;

/**
 * Version 2.0 Cryptographic Handover Receipt.
 * Immutable audit receipt generated upon successful cryptographic QR or OTP verification.
 */
public final class HandoverReceipt {

    public enum Status {
        SUCCESS,
        INVALID_SIGNATURE,
        EXPIRED,
        ALREADY_REDEEMED,
        MALFORMED_PAYLOAD,
        QUANTITY_MISMATCH
    }

    private final String receiptId;
    private final String tokenId;
    private final String requestId;
    private final String beneficiaryId;
    private final String distributorId;
    private final String reliefType;
    private final int quantity;
    private final long redeemedAt;
    private final double handoverLatitude;
    private final double handoverLongitude;
    private final Status status;

    public HandoverReceipt(@NonNull String receiptId,
                           @NonNull String tokenId,
                           @NonNull String requestId,
                           @NonNull String beneficiaryId,
                           @NonNull String distributorId,
                           @NonNull String reliefType,
                           int quantity,
                           long redeemedAt,
                           double handoverLatitude,
                           double handoverLongitude,
                           @NonNull Status status) {
        this.receiptId = Objects.requireNonNull(receiptId, "receiptId cannot be null");
        this.tokenId = Objects.requireNonNull(tokenId, "tokenId cannot be null");
        this.requestId = Objects.requireNonNull(requestId, "requestId cannot be null");
        this.beneficiaryId = Objects.requireNonNull(beneficiaryId, "beneficiaryId cannot be null");
        this.distributorId = Objects.requireNonNull(distributorId, "distributorId cannot be null");
        this.reliefType = Objects.requireNonNull(reliefType, "reliefType cannot be null");
        this.quantity = quantity;
        this.redeemedAt = redeemedAt;
        this.handoverLatitude = handoverLatitude;
        this.handoverLongitude = handoverLongitude;
        this.status = Objects.requireNonNull(status, "status cannot be null");
    }

    @NonNull
    public String getReceiptId() {
        return receiptId;
    }

    @NonNull
    public String getTokenId() {
        return tokenId;
    }

    @NonNull
    public String getRequestId() {
        return requestId;
    }

    @NonNull
    public String getBeneficiaryId() {
        return beneficiaryId;
    }

    @NonNull
    public String getDistributorId() {
        return distributorId;
    }

    @NonNull
    public String getReliefType() {
        return reliefType;
    }

    public int getQuantity() {
        return quantity;
    }

    public long getRedeemedAt() {
        return redeemedAt;
    }

    public double getHandoverLatitude() {
        return handoverLatitude;
    }

    public double getHandoverLongitude() {
        return handoverLongitude;
    }

    @NonNull
    public Status getStatus() {
        return status;
    }

    public boolean isVerified() {
        return status == Status.SUCCESS;
    }
}
