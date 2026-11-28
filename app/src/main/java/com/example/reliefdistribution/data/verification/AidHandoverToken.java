package com.example.reliefdistribution.data.verification;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Objects;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Version 2.0 Cryptographic Aid Handover Token.
 * Represents a tamper-evident, cryptographically signed verification token
 * encoded into QR codes to verify humanitarian aid deliveries in disaster zones.
 */
public final class AidHandoverToken {

    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final String DELIMITER = "|";
    private static final String ESCAPED_DELIMITER = "\\|";

    private final String tokenId;
    private final String requestId;
    private final String beneficiaryId;
    private final String reliefType;
    private final int quantity;
    private final long issuedAt;
    private final long expiresAt;
    private final String signature;

    public AidHandoverToken(@NonNull String tokenId,
                            @NonNull String requestId,
                            @NonNull String beneficiaryId,
                            @NonNull String reliefType,
                            int quantity,
                            long issuedAt,
                            long expiresAt,
                            @NonNull String signature) {
        this.tokenId = Objects.requireNonNull(tokenId, "tokenId cannot be null");
        this.requestId = Objects.requireNonNull(requestId, "requestId cannot be null");
        this.beneficiaryId = Objects.requireNonNull(beneficiaryId, "beneficiaryId cannot be null");
        this.reliefType = Objects.requireNonNull(reliefType, "reliefType cannot be null");
        this.quantity = Math.max(1, quantity);
        this.issuedAt = issuedAt;
        this.expiresAt = expiresAt;
        this.signature = Objects.requireNonNull(signature, "signature cannot be null");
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
    public String getReliefType() {
        return reliefType;
    }

    public int getQuantity() {
        return quantity;
    }

    public long getIssuedAt() {
        return issuedAt;
    }

    public long getExpiresAt() {
        return expiresAt;
    }

    @NonNull
    public String getSignature() {
        return signature;
    }

    /**
     * Checks if token has expired past its expiration timestamp.
     */
    public boolean isExpired(long currentTimeMillis) {
        return currentTimeMillis > expiresAt;
    }

    /**
     * Generates canonical string representation for HMAC signing.
     */
    @NonNull
    public static String buildCanonicalString(@NonNull String tokenId,
                                              @NonNull String requestId,
                                              @NonNull String beneficiaryId,
                                              @NonNull String reliefType,
                                              int quantity,
                                              long issuedAt,
                                              long expiresAt) {
        return tokenId + DELIMITER +
                requestId + DELIMITER +
                beneficiaryId + DELIMITER +
                reliefType.trim().toUpperCase() + DELIMITER +
                quantity + DELIMITER +
                issuedAt + DELIMITER +
                expiresAt;
    }

    /**
     * Computes HMAC-SHA256 signature over token payload.
     */
    @NonNull
    public static String computeSignature(@NonNull String canonicalData, @NonNull String secretKey) {
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);
            SecretKeySpec secretKeySpec = new SecretKeySpec(
                    secretKey.getBytes(StandardCharsets.UTF_8), HMAC_SHA256);
            mac.init(secretKeySpec);
            byte[] hmacBytes = mac.doFinal(canonicalData.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hmacBytes);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to compute HMAC-SHA256 token signature", e);
        }
    }

    /**
     * Factory method to issue a new cryptographically signed handover token.
     */
    @NonNull
    public static AidHandoverToken issueToken(@NonNull String tokenId,
                                              @NonNull String requestId,
                                              @NonNull String beneficiaryId,
                                              @NonNull String reliefType,
                                              int quantity,
                                              long issuedAt,
                                              long validityDurationMillis,
                                              @NonNull String secretKey) {
        long expiresAt = issuedAt + Math.max(60000L, validityDurationMillis);
        String canonical = buildCanonicalString(tokenId, requestId, beneficiaryId, reliefType, quantity, issuedAt, expiresAt);
        String signature = computeSignature(canonical, secretKey);
        return new AidHandoverToken(tokenId, requestId, beneficiaryId, reliefType, quantity, issuedAt, expiresAt, signature);
    }

    /**
     * Serializes token into QR-friendly compact string:
     * TOK_V2|tokenId|requestId|beneficiaryId|reliefType|quantity|issuedAt|expiresAt|signature
     */
    @NonNull
    public String toQrPayload() {
        return "TOK_V2" + DELIMITER +
                tokenId + DELIMITER +
                requestId + DELIMITER +
                beneficiaryId + DELIMITER +
                reliefType + DELIMITER +
                quantity + DELIMITER +
                issuedAt + DELIMITER +
                expiresAt + DELIMITER +
                signature;
    }

    /**
     * Parses and verifies QR payload string against secret key.
     * Returns verified token or null if tampered, malformed, or signature invalid.
     */
    @Nullable
    public static AidHandoverToken parseAndVerify(@Nullable String qrPayload,
                                                  @NonNull String secretKey,
                                                  long currentTimeMillis) {
        if (qrPayload == null || !qrPayload.startsWith("TOK_V2|")) {
            return null;
        }

        String[] parts = qrPayload.split(ESCAPED_DELIMITER);
        if (parts.length != 9) {
            return null;
        }

        try {
            String tokenId = parts[1];
            String requestId = parts[2];
            String beneficiaryId = parts[3];
            String reliefType = parts[4];
            int quantity = Integer.parseInt(parts[5]);
            long issuedAt = Long.parseLong(parts[6]);
            long expiresAt = Long.parseLong(parts[7]);
            String presentedSignature = parts[8];

            if (currentTimeMillis > expiresAt) {
                return null; // Expired
            }

            String canonical = buildCanonicalString(tokenId, requestId, beneficiaryId, reliefType, quantity, issuedAt, expiresAt);
            String expectedSignature = computeSignature(canonical, secretKey);

            // Constant-time comparison to prevent timing attacks
            if (!MessageDigest.isEqual(
                    expectedSignature.getBytes(StandardCharsets.UTF_8),
                    presentedSignature.getBytes(StandardCharsets.UTF_8))) {
                return null; // Tampered signature
            }

            return new AidHandoverToken(tokenId, requestId, beneficiaryId, reliefType, quantity, issuedAt, expiresAt, presentedSignature);
        } catch (Exception e) {
            return null;
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
