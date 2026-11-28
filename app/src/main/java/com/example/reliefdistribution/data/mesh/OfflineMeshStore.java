package com.example.reliefdistribution.data.mesh;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

/**
 * Version 2.0 Offline Mesh Datastore Contract.
 * Defines persistent storage operations for relief requests captured during cellular blackouts.
 */
public interface OfflineMeshStore {

    /**
     * Inserts or replaces an offline relief record.
     */
    void insertRecord(@NonNull OfflineReliefRecord record);

    /**
     * Retrieves a specific record by its unique requestId.
     */
    @Nullable
    OfflineReliefRecord getRecord(@NonNull String requestId);

    /**
     * Returns all records currently pending mesh or cloud synchronization.
     */
    @NonNull
    List<OfflineReliefRecord> getPendingRecords();

    /**
     * Returns all records stored locally.
     */
    @NonNull
    List<OfflineReliefRecord> getAllRecords();

    /**
     * Updates the sync status of a specific record.
     */
    void updateSyncStatus(@NonNull String requestId, int syncStatus);

    /**
     * Marks a record as successfully synced to the cloud datastore.
     */
    void markSynced(@NonNull String requestId);

    /**
     * Returns the number of records pending synchronization.
     */
    int getPendingCount();

    /**
     * Deletes a record from offline storage.
     */
    boolean deleteRecord(@NonNull String requestId);

    /**
     * Purges all records from storage (test and reset utility).
     */
    void clear();
}
