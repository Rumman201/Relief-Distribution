package com.example.reliefdistribution.data.mesh;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * Version 2.0 In-Memory Mesh Packet Sync Manager.
 * Handles deduplication, hop-limiting, and urgency-based prioritization of off-grid relief packets.
 */
public final class MeshSyncManager {

    private static final int MAX_SEEN_CACHE_SIZE = 500;

    // Bounded LRU cache of recently processed packet IDs to eliminate broadcast storms
    private final Set<String> seenPacketIds = Collections.newSetFromMap(
            new LinkedHashMap<String, Boolean>(MAX_SEEN_CACHE_SIZE, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
                    return size() > MAX_SEEN_CACHE_SIZE;
                }
            }
    );

    // Priority queue ordering packets by urgency score (highest first), then by timestamp
    private final PriorityQueue<MeshReliefPayload> pendingQueue = new PriorityQueue<>(
            Comparator.comparingDouble(MeshReliefPayload::getUrgencyScore).reversed()
                    .thenComparingLong(MeshReliefPayload::getTimestamp)
    );

    private final Object lock = new Object();

    /**
     * Processes an incoming mesh packet from a nearby device.
     * Returns true if packet was accepted and queued; false if duplicate or expired.
     */
    public boolean receivePacket(@NonNull MeshReliefPayload payload) {
        synchronized (lock) {
            String packetId = payload.getPacketId();
            if (seenPacketIds.contains(packetId)) {
                return false; // Duplicate packet dropped
            }

            if (!payload.canHop()) {
                seenPacketIds.add(packetId);
                return false; // Max hop limit reached
            }

            seenPacketIds.add(packetId);
            pendingQueue.offer(payload);
            return true;
        }
    }

    public int getPendingQueueSize() {
        synchronized (lock) {
            return pendingQueue.size();
        }
    }

    public int getSeenPacketCount() {
        synchronized (lock) {
            return seenPacketIds.size();
        }
    }

    public boolean hasSeenPacket(@NonNull String packetId) {
        synchronized (lock) {
            return seenPacketIds.contains(packetId);
        }
    }

    @Nullable
    public MeshReliefPayload pollHighestPriorityPacket() {
        synchronized (lock) {
            return pendingQueue.poll();
        }
    }

    public void clear() {
        synchronized (lock) {
            seenPacketIds.clear();
            pendingQueue.clear();
        }
    }
}
