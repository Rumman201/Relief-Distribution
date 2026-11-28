package com.example.reliefdistribution.data.mesh;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Objects;

/**
 * Version 2.0 Off-Grid Mesh Relay Packet.
 * Represents a disaster relief payload relayed peer-to-peer between devices
 * across zero-connectivity disaster zones using Wi-Fi Direct / BLE beaconing.
 */
public final class MeshReliefPayload {

    private static final int DEFAULT_MAX_HOPS = 5;
    private static final String DELIMITER = "|";
    private static final String ESCAPED_DELIMITER = "\\|";

    private final String packetId;
    private final String senderDeviceId;
    private final String survivorId;
    private final String reliefType;
    private final int quantity;
    private final double latitude;
    private final double longitude;
    private final double urgencyScore;
    private final long timestamp;
    private final int hopCount;
    private final int maxHops;

    public MeshReliefPayload(@NonNull String packetId,
                             @NonNull String senderDeviceId,
                             @NonNull String survivorId,
                             @NonNull String reliefType,
                             int quantity,
                             double latitude,
                             double longitude,
                             double urgencyScore,
                             long timestamp,
                             int hopCount,
                             int maxHops) {
        this.packetId = Objects.requireNonNull(packetId, "packetId cannot be null");
        this.senderDeviceId = Objects.requireNonNull(senderDeviceId, "senderDeviceId cannot be null");
        this.survivorId = Objects.requireNonNull(survivorId, "survivorId cannot be null");
        this.reliefType = Objects.requireNonNull(reliefType, "reliefType cannot be null");
        this.quantity = Math.max(1, quantity);
        this.latitude = latitude;
        this.longitude = longitude;
        this.urgencyScore = Math.max(0.0, Math.min(100.0, urgencyScore));
        this.timestamp = timestamp;
        this.hopCount = Math.max(0, hopCount);
        this.maxHops = maxHops > 0 ? maxHops : DEFAULT_MAX_HOPS;
    }

    @NonNull
    public String getPacketId() {
        return packetId;
    }

    @NonNull
    public String getSenderDeviceId() {
        return senderDeviceId;
    }

    @NonNull
    public String getSurvivorId() {
        return survivorId;
    }

    @NonNull
    public String getReliefType() {
        return reliefType;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public double getUrgencyScore() {
        return urgencyScore;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public int getHopCount() {
        return hopCount;
    }

    public int getMaxHops() {
        return maxHops;
    }

    public boolean canHop() {
        return hopCount < maxHops;
    }

    @NonNull
    public MeshReliefPayload incrementHop(@NonNull String newSenderDeviceId) {
        return new MeshReliefPayload(
                packetId,
                newSenderDeviceId,
                survivorId,
                reliefType,
                quantity,
                latitude,
                longitude,
                urgencyScore,
                timestamp,
                hopCount + 1,
                maxHops
        );
    }

    @NonNull
    public String toWirePayload() {
        return "MESH_V2" + DELIMITER +
                packetId + DELIMITER +
                senderDeviceId + DELIMITER +
                survivorId + DELIMITER +
                reliefType + DELIMITER +
                quantity + DELIMITER +
                latitude + DELIMITER +
                longitude + DELIMITER +
                urgencyScore + DELIMITER +
                timestamp + DELIMITER +
                hopCount + DELIMITER +
                maxHops;
    }

    @Nullable
    public static MeshReliefPayload fromWirePayload(@Nullable String payload) {
        if (payload == null || !payload.startsWith("MESH_V2|")) {
            return null;
        }
        String[] parts = payload.split(ESCAPED_DELIMITER);
        if (parts.length != 12) {
            return null;
        }
        try {
            return new MeshReliefPayload(
                    parts[1],
                    parts[2],
                    parts[3],
                    parts[4],
                    Integer.parseInt(parts[5]),
                    Double.parseDouble(parts[6]),
                    Double.parseDouble(parts[7]),
                    Double.parseDouble(parts[8]),
                    Long.parseLong(parts[9]),
                    Integer.parseInt(parts[10]),
                    Integer.parseInt(parts[11])
            );
        } catch (Exception e) {
            return null;
        }
    }

    @NonNull
    public String toJson() {
        return toWirePayload();
    }

    @Nullable
    public static MeshReliefPayload fromJson(@Nullable String payload) {
        return fromWirePayload(payload);
    }
}
