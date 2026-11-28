package com.example.reliefdistribution.data.mesh;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Version 2.0 In-Memory Implementation of OfflineMeshStore.
 * Thread-safe, bounded memory storage used for high-speed indexing,
 * offline test harnesses, and ephemeral mesh staging.
 */
public final class InMemoryOfflineMeshStore implements OfflineMeshStore {

    private final ConcurrentHashMap<String, OfflineReliefRecord> records = new ConcurrentHashMap<>();

    @Override
    public void insertRecord(@NonNull OfflineReliefRecord record) {
        records.put(record.getRequestId(), record);
    }

    @Nullable
    @Override
    public OfflineReliefRecord getRecord(@NonNull String requestId) {
        return records.get(requestId);
    }

    @NonNull
    @Override
    public List<OfflineReliefRecord> getPendingRecords() {
        List<OfflineReliefRecord> pending = new ArrayList<>();
        for (OfflineReliefRecord record : records.values()) {
            if (record.isPendingSync()) {
                pending.add(record);
            }
        }
        // Sort pending records by urgency score descending (highest priority first)
        pending.sort(Comparator.comparingDouble(OfflineReliefRecord::getUrgencyScore).reversed()
                .thenComparingLong(OfflineReliefRecord::getCreatedAt));
        return Collections.unmodifiableList(pending);
    }

    @NonNull
    @Override
    public List<OfflineReliefRecord> getAllRecords() {
        List<OfflineReliefRecord> all = new ArrayList<>(records.values());
        all.sort(Comparator.comparingLong(OfflineReliefRecord::getCreatedAt).reversed());
        return Collections.unmodifiableList(all);
    }

    @Override
    public void updateSyncStatus(@NonNull String requestId, int syncStatus) {
        OfflineReliefRecord record = records.get(requestId);
        if (record != null) {
            record.setSyncStatus(syncStatus);
        }
    }

    @Override
    public void markSynced(@NonNull String requestId) {
        updateSyncStatus(requestId, OfflineReliefRecord.STATUS_SYNCED_CLOUD);
    }

    @Override
    public int getPendingCount() {
        int count = 0;
        for (OfflineReliefRecord record : records.values()) {
            if (record.isPendingSync()) {
                count++;
            }
        }
        return count;
    }

    @Override
    public boolean deleteRecord(@NonNull String requestId) {
        return records.remove(requestId) != null;
    }

    @Override
    public void clear() {
        records.clear();
    }
}
