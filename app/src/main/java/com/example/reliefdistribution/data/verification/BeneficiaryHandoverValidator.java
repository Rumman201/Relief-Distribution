package com.example.reliefdistribution.data.verification;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.security.SecureRandom;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Version 2.0 Beneficiary Fallback Handover Validator.
 * Generates and validates secure 6-digit confirmation codes (OTP)
 * as an optical fallback when camera lenses are smudged or damaged in disaster environments.
 */
public final class BeneficiaryHandoverValidator {

    private static final long DEFAULT_OTP_TTL_MILLIS = 15 * 60 * 1000L; // 15 minutes
    private static final SecureRandom RANDOM = new SecureRandom();

    public static final class OtpEntry {
        private final String requestId;
        private final String beneficiaryId;
        private final String otpCode;
        private final long expiresAt;
        private boolean redeemed;

        public OtpEntry(@NonNull String requestId,
                        @NonNull String beneficiaryId,
                        @NonNull String otpCode,
                        long expiresAt) {
            this.requestId = requestId;
            this.beneficiaryId = beneficiaryId;
            this.otpCode = otpCode;
            this.expiresAt = expiresAt;
            this.redeemed = false;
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
        public String getOtpCode() {
            return otpCode;
        }

        public boolean isExpired(long currentTimeMillis) {
            return currentTimeMillis > expiresAt;
        }

        public boolean isRedeemed() {
            return redeemed;
        }
    }

    private final ConcurrentHashMap<String, OtpEntry> activeOtps = new ConcurrentHashMap<>();
    private final Object lock = new Object();

    /**
     * Generates a 6-digit numeric confirmation code for a given request.
     */
    @NonNull
    public String generateOtp(@NonNull String requestId,
                              @NonNull String beneficiaryId,
                              long currentTimeMillis) {
        int code = 100000 + RANDOM.nextInt(900000);
        String otpCode = String.valueOf(code);
        long expiresAt = currentTimeMillis + DEFAULT_OTP_TTL_MILLIS;

        activeOtps.put(requestId, new OtpEntry(requestId, beneficiaryId, otpCode, expiresAt));
        return otpCode;
    }

    /**
     * Verifies the presented OTP code.
     * Returns true if valid, unexpired, and matching; false otherwise.
     */
    public boolean verifyAndRedeemOtp(@NonNull String requestId,
                                      @NonNull String enteredOtp,
                                      long currentTimeMillis) {
        synchronized (lock) {
            OtpEntry entry = activeOtps.get(requestId);
            if (entry == null) {
                return false;
            }

            if (entry.isRedeemed() || entry.isExpired(currentTimeMillis)) {
                return false;
            }

            if (entry.getOtpCode().equals(enteredOtp.trim())) {
                entry.redeemed = true;
                return true;
            }

            return false;
        }
    }

    @Nullable
    public OtpEntry getOtpEntry(@NonNull String requestId) {
        return activeOtps.get(requestId);
    }

    public void clear() {
        activeOtps.clear();
    }
}
