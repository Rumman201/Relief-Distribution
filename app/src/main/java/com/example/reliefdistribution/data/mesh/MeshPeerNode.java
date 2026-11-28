package com.example.reliefdistribution.data.mesh;

import androidx.annotation.NonNull;

import java.util.Objects;

/**
 * Version 2.0 P2P Mesh Peer Node.
 * Represents a nearby disaster response handset discovered via Wi-Fi Direct or BLE beaconing.
 */
public final class MeshPeerNode {

    private final String peerId;
    private final String deviceName;
    private final String deviceAddress;
    private final boolean isDistributor;
    private int signalStrengthDbm;
    private long lastSeenMillis;

    public MeshPeerNode(@NonNull String peerId,
                        @NonNull String deviceName,
                        @NonNull String deviceAddress,
                        boolean isDistributor,
                        int signalStrengthDbm,
                        long lastSeenMillis) {
        this.peerId = Objects.requireNonNull(peerId, "peerId cannot be null");
        this.deviceName = Objects.requireNonNull(deviceName, "deviceName cannot be null");
        this.deviceAddress = Objects.requireNonNull(deviceAddress, "deviceAddress cannot be null");
        this.isDistributor = isDistributor;
        this.signalStrengthDbm = signalStrengthDbm;
        this.lastSeenMillis = lastSeenMillis;
    }

    @NonNull
    public String getPeerId() {
        return peerId;
    }

    @NonNull
    public String getDeviceName() {
        return deviceName;
    }

    @NonNull
    public String getDeviceAddress() {
        return deviceAddress;
    }

    public boolean isDistributor() {
        return isDistributor;
    }

    public int getSignalStrengthDbm() {
        return signalStrengthDbm;
    }

    public void updateSignal(int signalStrengthDbm, long timestamp) {
        this.signalStrengthDbm = signalStrengthDbm;
        this.lastSeenMillis = timestamp;
    }

    public long getLastSeenMillis() {
        return lastSeenMillis;
    }

    public boolean isFresh(long currentTimeMillis, long maxStaleWindowMillis) {
        return (currentTimeMillis - lastSeenMillis) <= maxStaleWindowMillis;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MeshPeerNode that = (MeshPeerNode) o;
        return peerId.equals(that.peerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(peerId);
    }
}
