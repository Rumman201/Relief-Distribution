package com.example.reliefdistribution.data.mesh;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Version 2.0 Opportunistic Disaster Sync Engine.
 * Orchestrates local offline storage, P2P mesh relaying, and cloud backfill
 * when mobile field relief teams transit between blackouts and connected areas.
 */
public final class OpportunisticDisasterSyncEngine implements P2pMeshTransport.P2pTransportListener {

    public interface CloudUploadHandler {
        boolean uploadRecordToCloud(@NonNull OfflineReliefRecord record);
    }

    private final OfflineMeshStore localStore;
    private final MeshSyncManager syncManager;
    private final P2pMeshTransport transport;
    private final AtomicBoolean isBatterySaverActive = new AtomicBoolean(false);
    private final AtomicBoolean isCloudConnected = new AtomicBoolean(false);

    public OpportunisticDisasterSyncEngine(@NonNull OfflineMeshStore localStore,
                                          @NonNull MeshSyncManager syncManager,
                                          @NonNull P2pMeshTransport transport) {
        this.localStore = Objects.requireNonNull(localStore, "localStore cannot be null");
        this.syncManager = Objects.requireNonNull(syncManager, "syncManager cannot be null");
        this.transport = Objects.requireNonNull(transport, "transport cannot be null");

        // Register engine as transport listener
        this.transport.addListener(this);
    }

    public void setBatterySaverActive(boolean active) {
        isBatterySaverActive.set(active);
        if (active && transport.getCurrentState() == P2pMeshTransport.P2pState.DISCOVERING) {
            transport.stopDiscovery(); // Conserve radio power
        }
    }

    public boolean isBatterySaverActive() {
        return isBatterySaverActive.get();
    }

    public void setCloudConnected(boolean connected) {
        isCloudConnected.set(connected);
    }

    public boolean isCloudConnected() {
        return isCloudConnected.get();
    }

    /**
     * Captures a survivor's relief request created while completely offline.
     */
    public void submitOfflineRequest(@NonNull OfflineReliefRecord record) {
        localStore.insertRecord(record);

        // If transport has active distributor peers, transmit immediately
        List<MeshPeerNode> distributors = transport.getDistributorPeers();
        if (!distributors.isEmpty()) {
            MeshReliefPayload payload = record.toMeshPayload(transport.getLocalDeviceId());
            for (MeshPeerNode dist : distributors) {
                transport.sendPayload(dist.getPeerId(), payload);
            }
            localStore.updateSyncStatus(record.getRequestId(), OfflineReliefRecord.STATUS_QUEUED_MESH);
        }
    }

    /**
     * Called when a nearby peer device is discovered.
     * If the peer is a distributor, survivor flushes pending local requests.
     */
    @Override
    public void onPeerDiscovered(@NonNull MeshPeerNode peer) {
        if (peer.isDistributor() && !transport.isLocalDistributor()) {
            // Survivor automatically offloads pending requests to the arriving distributor van
            List<OfflineReliefRecord> pending = localStore.getPendingRecords();
            for (OfflineReliefRecord record : pending) {
                MeshReliefPayload payload = record.toMeshPayload(transport.getLocalDeviceId());
                if (transport.sendPayload(peer.getPeerId(), payload)) {
                    localStore.updateSyncStatus(record.getRequestId(), OfflineReliefRecord.STATUS_QUEUED_MESH);
                }
            }
        }
    }

    @Override
    public void onPeerLost(@NonNull String peerId) {
        // Handled gracefully; discovery loop continues
    }

    /**
     * Ingestion point when a packet arrives over mesh from another handset.
     */
    @Override
    public void onPayloadReceived(@NonNull MeshPeerNode fromPeer, @NonNull MeshReliefPayload payload) {
        // Enqueue into sync manager with deduplication check
        boolean accepted = syncManager.receivePacket(payload);
        if (!accepted) {
            return; // Duplicate or max-hops exceeded
        }

        // Ingest into local store if not present
        String reqId = payload.getPacketId().startsWith("PKT-")
                ? payload.getPacketId().substring(4)
                : payload.getPacketId();

        if (localStore.getRecord(reqId) == null) {
            OfflineReliefRecord ingested = OfflineReliefRecord.fromMeshPayload(
                    payload, "Survivor via Mesh", "N/A");
            localStore.insertRecord(ingested);
        }

        // If local node is distributor and packet can hop further, relay to other peers
        if (transport.isLocalDistributor() && payload.canHop()) {
            MeshReliefPayload relayed = payload.incrementHop(transport.getLocalDeviceId());
            transport.broadcastPayload(relayed);
        }
    }

    @Override
    public void onStateChanged(@NonNull P2pMeshTransport.P2pState newState) {
        // Observability state hook
    }

    /**
     * Flushes all accumulated mesh records to Firebase cloud datastore
     * once the distributor device restores cellular connectivity.
     */
    public int flushAccumulatedToCloud(@NonNull CloudUploadHandler uploader) {
        if (!isCloudConnected.get()) {
            return 0;
        }

        List<OfflineReliefRecord> pending = localStore.getPendingRecords();
        int uploadedCount = 0;

        for (OfflineReliefRecord record : pending) {
            boolean success = uploader.uploadRecordToCloud(record);
            if (success) {
                localStore.markSynced(record.getRequestId());
                uploadedCount++;
            }
        }

        return uploadedCount;
    }
}
