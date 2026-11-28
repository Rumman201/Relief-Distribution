package com.example.reliefdistribution.data.mesh;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Objects;

/**
 * Version 2.0 Offline Relief Record.
 * Represents an emergency aid request captured in an offline disaster zone,
 * queued for opportunistic mesh relay and eventual cloud synchronization.
 */
public final class OfflineReliefRecord {

    public static final int STATUS_PENDING_LOCAL = 0;
    public static final int STATUS_QUEUED_MESH = 1;
    public static final int STATUS_SYNCED_CLOUD = 2;
    public static final int STATUS_CANCELLED = 3;

    private final String requestId;
    private final String userId;
    private final String survivorName;
    private final String phone;
    private final String reliefType;
    private final int quantity;
    private final double latitude;
    private final double longitude;
    private final double urgencyScore;
    private int syncStatus;
    private int hopCount;
    private final long createdAt;
    private long updatedAt;

    public OfflineReliefRecord(@NonNull String requestId,
                               @NonNull String userId,
                               @NonNull String survivorName,
                               @NonNull String phone,
                               @NonNull String reliefType,
                               int quantity,
                               double latitude,
                               double longitude,
                               double urgencyScore,
                               int syncStatus,
                               int hopCount,
                               long createdAt,
                               long updatedAt) {
        this.requestId = Objects.requireNonNull(requestId, "requestId cannot be null");
        this.userId = Objects.requireNonNull(userId, "userId cannot be null");
        this.survivorName = Objects.requireNonNull(survivorName, "survivorName cannot be null");
        this.phone = Objects.requireNonNull(phone, "phone cannot be null");
        this.reliefType = Objects.requireNonNull(reliefType, "reliefType cannot be null");
        this.quantity = Math.max(1, quantity);
        this.latitude = latitude;
        this.longitude = longitude;
        this.urgencyScore = Math.max(0.0, Math.min(100.0, urgencyScore));
        this.syncStatus = syncStatus;
        this.hopCount = Math.max(0, hopCount);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @NonNull
    public String getRequestId() {
        return requestId;
    }

    @NonNull
    public String getUserId() {
        return userId;
    }

    @NonNull
    public String getSurvivorName() {
        return survivorName;
    }

    @NonNull
    public String getPhone() {
        return phone;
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

    public int getSyncStatus() {
        return syncStatus;
    }

    public void setSyncStatus(int syncStatus) {
        this.syncStatus = syncStatus;
        this.updatedAt = System.currentTimeMillis();
    }

    public int getHopCount() {
        return hopCount;
    }

    public void setHopCount(int hopCount) {
        this.hopCount = hopCount;
        this.updatedAt = System.currentTimeMillis();
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public boolean isPendingSync() {
        return syncStatus == STATUS_PENDING_LOCAL || syncStatus == STATUS_QUEUED_MESH;
    }

    /**
     * Converts this local record into a lightweight mesh relay packet.
     */
    @NonNull
    public MeshReliefPayload toMeshPayload(@NonNull String currentDeviceId) {
        return new MeshReliefPayload(
                "PKT-" + requestId,
                currentDeviceId,
                userId,
                reliefType,
                quantity,
                latitude,
                longitude,
                urgencyScore,
                createdAt,
                hopCount,
                5 // max 5 hops
        );
    }

    /**
     * Creates an offline record from an incoming mesh relay packet.
     */
    @NonNull
    public static OfflineReliefRecord fromMeshPayload(@NonNull MeshReliefPayload payload,
                                                      @NonNull String survivorName,
                                                      @NonNull String phone) {
        long now = System.currentTimeMillis();
        String reqId = payload.getPacketId().startsWith("PKT-")
                ? payload.getPacketId().substring(4)
                : payload.getPacketId();

        return new OfflineReliefRecord(
                reqId,
                payload.getSurvivorId(),
                survivorName,
                phone,
                payload.getReliefType(),
                payload.getQuantity(),
                payload.getLatitude(),
                payload.getLongitude(),
                payload.getUrgencyScore(),
                STATUS_QUEUED_MESH,
                payload.getHopCount(),
                payload.getTimestamp(),
                now
        );
    }
}
