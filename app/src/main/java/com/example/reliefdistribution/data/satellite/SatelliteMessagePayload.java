package com.example.reliefdistribution.data.satellite;

import androidx.annotation.NonNull;

import com.example.reliefdistribution.data.spatial.GeoCoordinate;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Objects;

/**
 * Version 3.0 Ultra-Compact Satellite Message Payload.
 * Compresses emergency disaster reports and telemetry into a compact binary format (< 32 bytes)
 * suitable for 3GPP Non-Terrestrial Networks (NTN), Direct-to-Cell satellite links,
 * and satellite Short Burst Data (SBD) services.
 * Features 24-bit fixed-point geographic coordinate quantization (~1.2m precision).
 */
public final class SatelliteMessagePayload {

    public enum MessageType {
        EMERGENCY_SOS(1),
        AID_REQUEST_BURST(2),
        UAV_TELEMETRY_BURST(3),
        DEPOT_STOCK_STATUS(4);

        private final int typeCode;

        MessageType(int typeCode) {
            this.typeCode = typeCode;
        }

        public int getTypeCode() {
            return typeCode;
        }

        public static MessageType fromCode(int code) {
            for (MessageType t : values()) {
                if (t.typeCode == code) return t;
            }
            return AID_REQUEST_BURST;
        }
    }

    public enum PriorityLevel {
        CRITICAL_SOS(1),
        HIGH_URGENCY(2),
        NORMAL_DISPATCH(3),
        ROUTINE_TELEMETRY(4);

        private final int priorityCode;

        PriorityLevel(int priorityCode) {
            this.priorityCode = priorityCode;
        }

        public int getPriorityCode() {
            return priorityCode;
        }

        public static PriorityLevel fromCode(int code) {
            for (PriorityLevel p : values()) {
                if (p.priorityCode == code) return p;
            }
            return NORMAL_DISPATCH;
        }
    }

    private static final int MAX_24_BIT = 0xFFFFFF; // 16,777,215
    private static final long DISASTER_EPOCH_MS = 1732800000000L; // Nov 28, 2026 baseline epoch

    private final MessageType messageType;
    private final PriorityLevel priorityLevel;
    private final double latitude;
    private final double longitude;
    private final int quantityOrCasualties;
    private final int urgencyOrBattery; // 0 - 100
    private final int relativeTimestampMinutes;
    private final String shortCodeText; // max 8 ASCII chars

    public SatelliteMessagePayload(@NonNull MessageType messageType,
                                   @NonNull PriorityLevel priorityLevel,
                                   double latitude,
                                   double longitude,
                                   int quantityOrCasualties,
                                   int urgencyOrBattery,
                                   int relativeTimestampMinutes,
                                   @NonNull String shortCodeText) {
        this.messageType = Objects.requireNonNull(messageType, "messageType cannot be null");
        this.priorityLevel = Objects.requireNonNull(priorityLevel, "priorityLevel cannot be null");
        this.latitude = Math.max(-90.0, Math.min(90.0, latitude));
        this.longitude = Math.max(-180.0, Math.min(180.0, longitude));
        this.quantityOrCasualties = Math.max(0, Math.min(65535, quantityOrCasualties));
        this.urgencyOrBattery = Math.max(0, Math.min(100, urgencyOrBattery));
        this.relativeTimestampMinutes = Math.max(0, Math.min(65535, relativeTimestampMinutes));
        Objects.requireNonNull(shortCodeText, "shortCodeText cannot be null");
        this.shortCodeText = shortCodeText.length() > 8 ? shortCodeText.substring(0, 8) : shortCodeText;
    }

    @NonNull
    public MessageType getMessageType() {
        return messageType;
    }

    @NonNull
    public PriorityLevel getPriorityLevel() {
        return priorityLevel;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    @NonNull
    public GeoCoordinate getCoordinate() {
        return new GeoCoordinate(latitude, longitude);
    }

    public int getQuantityOrCasualties() {
        return quantityOrCasualties;
    }

    public int getUrgencyOrBattery() {
        return urgencyOrBattery;
    }

    public int getRelativeTimestampMinutes() {
        return relativeTimestampMinutes;
    }

    @NonNull
    public String getShortCodeText() {
        return shortCodeText;
    }

    /**
     * Serializes this payload into an ultra-compact binary byte array (exactly 23 bytes).
     * Structure:
     * - Byte 0: [MessageType: 4 bits][PriorityLevel: 4 bits]
     * - Bytes 1-3: Quantized Latitude (24 bits)
     * - Bytes 4-6: Quantized Longitude (24 bits)
     * - Bytes 7-8: Quantity or Casualties (16-bit unsigned)
     * - Byte 9: Urgency or Battery (8-bit unsigned)
     * - Bytes 10-11: Relative Timestamp Minutes (16-bit unsigned)
     * - Bytes 12-19: Short Code Text (8 bytes ASCII, null padded)
     * - Bytes 20-22: Checksum (CRC-24 or Simple 3-byte parity)
     */
    @NonNull
    public byte[] encodeToBinary() {
        ByteBuffer buffer = ByteBuffer.allocate(23);

        // Byte 0: Header
        byte header = (byte) (((messageType.getTypeCode() & 0x0F) << 4) | (priorityLevel.getPriorityCode() & 0x0F));
        buffer.put(header);

        // Bytes 1-3: Quantized Latitude (24 bits)
        int quantLat = (int) Math.round(((latitude + 90.0) / 180.0) * MAX_24_BIT);
        buffer.put((byte) ((quantLat >> 16) & 0xFF));
        buffer.put((byte) ((quantLat >> 8) & 0xFF));
        buffer.put((byte) (quantLat & 0xFF));

        // Bytes 4-6: Quantized Longitude (24 bits)
        int quantLon = (int) Math.round(((longitude + 180.0) / 360.0) * MAX_24_BIT);
        buffer.put((byte) ((quantLon >> 16) & 0xFF));
        buffer.put((byte) ((quantLon >> 8) & 0xFF));
        buffer.put((byte) (quantLon & 0xFF));

        // Bytes 7-8: Quantity
        buffer.putShort((short) quantityOrCasualties);

        // Byte 9: Urgency / Battery
        buffer.put((byte) (urgencyOrBattery & 0xFF));

        // Bytes 10-11: Relative Timestamp Minutes
        buffer.putShort((short) relativeTimestampMinutes);

        // Bytes 12-19: Short Code Text (8 bytes padded)
        byte[] textBytes = new byte[8];
        byte[] rawText = shortCodeText.getBytes(StandardCharsets.US_ASCII);
        System.arraycopy(rawText, 0, textBytes, 0, Math.min(rawText.length, 8));
        buffer.put(textBytes);

        // Bytes 20-22: 3-byte simple checksum
        byte[] content = buffer.array();
        int sum = 0;
        for (int i = 0; i < 20; i++) {
            sum += (content[i] & 0xFF);
        }
        buffer.put((byte) ((sum >> 16) & 0xFF));
        buffer.put((byte) ((sum >> 8) & 0xFF));
        buffer.put((byte) (sum & 0xFF));

        return buffer.array();
    }

    /**
     * Decodes a 23-byte binary satellite payload back into SatelliteMessagePayload.
     */
    @NonNull
    public static SatelliteMessagePayload decodeFromBinary(@NonNull byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes cannot be null");
        if (bytes.length < 23) {
            throw new IllegalArgumentException("Invalid binary satellite payload length: " + bytes.length);
        }

        ByteBuffer buffer = ByteBuffer.wrap(bytes);

        // Byte 0: Header
        byte header = buffer.get();
        int typeCode = (header >> 4) & 0x0F;
        int priorityCode = header & 0x0F;
        MessageType type = MessageType.fromCode(typeCode);
        PriorityLevel priority = PriorityLevel.fromCode(priorityCode);

        // Bytes 1-3: Quantized Latitude
        int b1 = buffer.get() & 0xFF;
        int b2 = buffer.get() & 0xFF;
        int b3 = buffer.get() & 0xFF;
        int quantLat = (b1 << 16) | (b2 << 8) | b3;
        double lat = ((double) quantLat / MAX_24_BIT) * 180.0 - 90.0;

        // Bytes 4-6: Quantized Longitude
        int b4 = buffer.get() & 0xFF;
        int b5 = buffer.get() & 0xFF;
        int b6 = buffer.get() & 0xFF;
        int quantLon = (b4 << 16) | (b5 << 8) | b6;
        double lon = ((double) quantLon / MAX_24_BIT) * 360.0 - 180.0;

        // Bytes 7-8: Quantity
        int quantity = buffer.getShort() & 0xFFFF;

        // Byte 9: Urgency
        int urgency = buffer.get() & 0xFF;

        // Bytes 10-11: Relative Minutes
        int minutes = buffer.getShort() & 0xFFFF;

        // Bytes 12-19: Short Code Text
        byte[] textBytes = new byte[8];
        buffer.get(textBytes);
        int textLen = 0;
        while (textLen < 8 && textBytes[textLen] != 0) {
            textLen++;
        }
        String text = new String(textBytes, 0, textLen, StandardCharsets.US_ASCII);

        return new SatelliteMessagePayload(type, priority, lat, lon, quantity, urgency, minutes, text);
    }

    private static final char[] URL_SAFE_CHARS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_".toCharArray();
    private static final byte[] URL_SAFE_LOOKUP = new byte[128];
    static {
        Arrays.fill(URL_SAFE_LOOKUP, (byte) -1);
        for (int i = 0; i < URL_SAFE_CHARS.length; i++) {
            URL_SAFE_LOOKUP[URL_SAFE_CHARS[i]] = (byte) i;
        }
    }

    /**
     * Compact URL-safe Base64 representation (31 characters) for direct satellite SMS transmission.
     */
    @NonNull
    public String encodeToBase64() {
        return toUrlSafeBase64(encodeToBinary());
    }

    @NonNull
    public static SatelliteMessagePayload decodeFromBase64(@NonNull String base64) {
        Objects.requireNonNull(base64, "base64 cannot be null");
        byte[] bytes = fromUrlSafeBase64(base64);
        return decodeFromBinary(bytes);
    }

    @NonNull
    private static String toUrlSafeBase64(@NonNull byte[] data) {
        StringBuilder sb = new StringBuilder(((data.length + 2) / 3) * 4);
        int i = 0;
        int len = data.length;
        while (i < len) {
            int b0 = data[i++] & 0xFF;
            sb.append(URL_SAFE_CHARS[b0 >> 2]);
            if (i < len) {
                int b1 = data[i++] & 0xFF;
                sb.append(URL_SAFE_CHARS[((b0 & 0x03) << 4) | (b1 >> 4)]);
                if (i < len) {
                    int b2 = data[i++] & 0xFF;
                    sb.append(URL_SAFE_CHARS[((b1 & 0x0F) << 2) | (b2 >> 6)]);
                    sb.append(URL_SAFE_CHARS[b2 & 0x3F]);
                } else {
                    sb.append(URL_SAFE_CHARS[(b1 & 0x0F) << 2]);
                }
            } else {
                sb.append(URL_SAFE_CHARS[(b0 & 0x03) << 4]);
            }
        }
        return sb.toString();
    }

    @NonNull
    private static byte[] fromUrlSafeBase64(@NonNull String s) {
        int len = s.length();
        int byteLen = (len * 3) / 4;
        byte[] result = new byte[byteLen];
        int rIdx = 0;
        int i = 0;
        while (i < len) {
            int c0 = charValue(s.charAt(i++));
            if (i >= len) break;
            int c1 = charValue(s.charAt(i++));
            result[rIdx++] = (byte) ((c0 << 2) | (c1 >> 4));
            if (i >= len) break;
            int c2 = charValue(s.charAt(i++));
            result[rIdx++] = (byte) (((c1 & 0x0F) << 4) | (c2 >> 2));
            if (i >= len) break;
            int c3 = charValue(s.charAt(i++));
            result[rIdx++] = (byte) (((c2 & 0x03) << 6) | c3);
        }
        if (rIdx == result.length) {
            return result;
        }
        return Arrays.copyOf(result, rIdx);
    }

    private static int charValue(char c) {
        if (c < 128 && URL_SAFE_LOOKUP[c] != -1) {
            return URL_SAFE_LOOKUP[c] & 0xFF;
        }
        throw new IllegalArgumentException("Illegal character in URL-safe base64: " + c);
    }
}
