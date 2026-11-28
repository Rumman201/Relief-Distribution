package com.example.reliefdistribution.data.satellite;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Version 3.0 Resilient Satellite Store-and-Forward Packet Queue.
 * Persists and sequences outbound disaster satellite bursts during orbital pass blackouts.
 * Enforces strict priority dispatch: CRITICAL_SOS packets transmit first upon satellite window opening.
 * Features bounded capacity (max 200 packets) with automatic low-priority eviction.
 */
public final class SatelliteStoreAndForwardQueue {

    private static final int DEFAULT_CAPACITY = 200;

    private final int maxCapacity;
    private final PriorityQueue<QueuedPacket> priorityQueue;
    private final Object lock = new Object();

    private static final class QueuedPacket {
        private final SatelliteMessagePayload payload;
        private final long enqueuedTimestamp;

        private QueuedPacket(SatelliteMessagePayload payload) {
            this.payload = payload;
            this.enqueuedTimestamp = System.currentTimeMillis();
        }
    }

    // Comparator: CRITICAL_SOS (1) before ROUTINE_TELEMETRY (4), then FIFO by enqueued timestamp
    private static final Comparator<QueuedPacket> PACKET_COMPARATOR = (p1, p2) -> {
        int priorityDiff = Integer.compare(
                p1.payload.getPriorityLevel().getPriorityCode(),
                p2.payload.getPriorityLevel().getPriorityCode()
        );
        if (priorityDiff != 0) {
            return priorityDiff;
        }
        return Long.compare(p1.enqueuedTimestamp, p2.enqueuedTimestamp);
    };

    public SatelliteStoreAndForwardQueue() {
        this(DEFAULT_CAPACITY);
    }

    public SatelliteStoreAndForwardQueue(int maxCapacity) {
        this.maxCapacity = Math.max(1, maxCapacity);
        this.priorityQueue = new PriorityQueue<>(this.maxCapacity, PACKET_COMPARATOR);
    }

    /**
     * Enqueues a satellite packet. If queue is full, evicts lowest-priority packet to accommodate new traffic.
     */
    public boolean enqueue(@NonNull SatelliteMessagePayload payload) {
        synchronized (lock) {
            if (priorityQueue.size() >= maxCapacity) {
                // If new packet is lower priority than lowest in queue, reject
                QueuedPacket lowest = findLowestPriorityPacket();
                if (lowest != null && payload.getPriorityLevel().getPriorityCode() >= lowest.payload.getPriorityLevel().getPriorityCode()) {
                    return false; // Queue full of equal or higher priority packets
                }
                // Evict lowest priority packet
                priorityQueue.remove(lowest);
            }
            return priorityQueue.offer(new QueuedPacket(payload));
        }
    }

    @Nullable
    public SatelliteMessagePayload peekNextPacket() {
        synchronized (lock) {
            QueuedPacket next = priorityQueue.peek();
            return next != null ? next.payload : null;
        }
    }

    @Nullable
    public SatelliteMessagePayload dequeue() {
        synchronized (lock) {
            QueuedPacket next = priorityQueue.poll();
            return next != null ? next.payload : null;
        }
    }

    public int getPendingCount() {
        synchronized (lock) {
            return priorityQueue.size();
        }
    }

    public boolean isEmpty() {
        synchronized (lock) {
            return priorityQueue.isEmpty();
        }
    }

    public void clear() {
        synchronized (lock) {
            priorityQueue.clear();
        }
    }

    @NonNull
    public List<SatelliteMessagePayload> getAllPendingPackets() {
        synchronized (lock) {
            List<SatelliteMessagePayload> list = new ArrayList<>();
            for (QueuedPacket qp : priorityQueue) {
                list.add(qp.payload);
            }
            return Collections.unmodifiableList(list);
        }
    }

    private QueuedPacket findLowestPriorityPacket() {
        QueuedPacket lowest = null;
        for (QueuedPacket qp : priorityQueue) {
            if (lowest == null || qp.payload.getPriorityLevel().getPriorityCode() > lowest.payload.getPriorityLevel().getPriorityCode()) {
                lowest = qp;
            }
        }
        return lowest;
    }
}
