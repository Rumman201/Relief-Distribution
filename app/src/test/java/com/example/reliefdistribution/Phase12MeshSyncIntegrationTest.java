package com.example.reliefdistribution;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.example.reliefdistribution.data.mesh.InMemoryOfflineMeshStore;
import com.example.reliefdistribution.data.mesh.MeshPeerNode;
import com.example.reliefdistribution.data.mesh.MeshReliefPayload;
import com.example.reliefdistribution.data.mesh.MeshSyncManager;
import com.example.reliefdistribution.data.mesh.OfflineReliefRecord;
import com.example.reliefdistribution.data.mesh.OpportunisticDisasterSyncEngine;
import com.example.reliefdistribution.data.mesh.P2pMeshTransport;

import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Phase 12 Automated Integration Test Suite.
 * Validates offline-first local datastore operations, P2P mesh transport,
 * opportunistic sync protocols, and cloud backfill on reconnection.
 */
public class Phase12MeshSyncIntegrationTest {

    private InMemoryOfflineMeshStore survivorStore;
    private InMemoryOfflineMeshStore distributorStore;
    private MeshSyncManager survivorSyncManager;
    private MeshSyncManager distributorSyncManager;
    private P2pMeshTransport survivorTransport;
    private P2pMeshTransport distributorTransport;
    private OpportunisticDisasterSyncEngine survivorEngine;
    private OpportunisticDisasterSyncEngine distributorEngine;

    @Before
    public void setUp() {
        survivorStore = new InMemoryOfflineMeshStore();
        distributorStore = new InMemoryOfflineMeshStore();

        survivorSyncManager = new MeshSyncManager();
        distributorSyncManager = new MeshSyncManager();

        survivorTransport = new P2pMeshTransport("DEV-SURVIVOR-01", false);
        distributorTransport = new P2pMeshTransport("DEV-DISTRIBUTOR-VAN", true);

        survivorEngine = new OpportunisticDisasterSyncEngine(survivorStore, survivorSyncManager, survivorTransport);
        distributorEngine = new OpportunisticDisasterSyncEngine(distributorStore, distributorSyncManager, distributorTransport);
    }

    // =========================================================================
    // 1. OFFLINE DATASTORE OPERATIONS
    // =========================================================================

    @Test
    public void testOfflineMeshStore_CrudAndUrgencySorting() {
        long now = 1700000000000L;
        OfflineReliefRecord routine = new OfflineReliefRecord(
                "REQ-001", "usr_01", "Rahim", "+8801700000001", "Rice", 5,
                23.81, 90.41, 35.0, OfflineReliefRecord.STATUS_PENDING_LOCAL, 0, now, now);
        OfflineReliefRecord critical = new OfflineReliefRecord(
                "REQ-002", "usr_02", "Fatima", "+8801700000002", "Trauma Medicine", 2,
                23.82, 90.42, 95.0, OfflineReliefRecord.STATUS_PENDING_LOCAL, 0, now, now);

        survivorStore.insertRecord(routine);
        survivorStore.insertRecord(critical);

        assertEquals(2, survivorStore.getPendingCount());

        // Pending records must be sorted by urgency score descending (critical first)
        List<OfflineReliefRecord> pending = survivorStore.getPendingRecords();
        assertEquals(2, pending.size());
        assertEquals("REQ-002", pending.get(0).getRequestId());
        assertEquals("REQ-001", pending.get(1).getRequestId());

        // Mark critical record as synced
        survivorStore.markSynced("REQ-002");
        assertEquals(1, survivorStore.getPendingCount());
        assertEquals(OfflineReliefRecord.STATUS_SYNCED_CLOUD, survivorStore.getRecord("REQ-002").getSyncStatus());
    }

    // =========================================================================
    // 2. MESH PEER NODE & SIGNAL STABILITY
    // =========================================================================

    @Test
    public void testMeshPeerNode_SignalAndFreshness() {
        long now = 1700000000000L;
        MeshPeerNode peer = new MeshPeerNode(
                "PEER-VAN-01", "Distributor Relief Truck 4", "192.168.49.1",
                true, -65, now);

        assertTrue(peer.isDistributor());
        assertEquals(-65, peer.getSignalStrengthDbm());
        assertTrue(peer.isFresh(now + 10000, 30000));
        assertFalse(peer.isFresh(now + 45000, 30000));

        peer.updateSignal(-52, now + 5000);
        assertEquals(-52, peer.getSignalStrengthDbm());
    }

    // =========================================================================
    // 3. P2P TRANSPORT & DISCOVERY LIFECYCLE
    // =========================================================================

    @Test
    public void testP2pMeshTransport_DiscoveryAndPeerFiltering() {
        assertEquals(P2pMeshTransport.P2pState.IDLE, survivorTransport.getCurrentState());

        survivorTransport.startDiscovery();
        assertEquals(P2pMeshTransport.P2pState.DISCOVERING, survivorTransport.getCurrentState());

        MeshPeerNode peerSurvivor = new MeshPeerNode(
                "PEER-S1", "Neighbor Phone", "192.168.49.2", false, -70, System.currentTimeMillis());
        MeshPeerNode peerDistributor = new MeshPeerNode(
                "PEER-D1", "Red Crescent Van", "192.168.49.3", true, -60, System.currentTimeMillis());

        survivorTransport.registerDiscoveredPeer(peerSurvivor);
        survivorTransport.registerDiscoveredPeer(peerDistributor);

        assertEquals(2, survivorTransport.getDiscoveredPeers().size());
        List<MeshPeerNode> distributors = survivorTransport.getDistributorPeers();
        assertEquals(1, distributors.size());
        assertEquals("PEER-D1", distributors.get(0).getPeerId());

        assertTrue(survivorTransport.connectToPeer("PEER-D1"));
        assertEquals(P2pMeshTransport.P2pState.CONNECTED, survivorTransport.getCurrentState());
        assertEquals("PEER-D1", survivorTransport.getConnectedPeer().getPeerId());

        survivorTransport.disconnect();
        assertEquals(P2pMeshTransport.P2pState.IDLE, survivorTransport.getCurrentState());
    }

    // =========================================================================
    // 4. OPPORTUNISTIC SURVIVOR -> DISTRIBUTOR OFFLOAD
    // =========================================================================

    @Test
    public void testOpportunisticSyncEngine_SurvivorOffloadsToArrivingDistributor() {
        long now = 1700000000000L;
        OfflineReliefRecord record = new OfflineReliefRecord(
                "REQ-OFFLINE-99", "surv_123", "Karim", "+8801800000000", "Infant Milk", 3,
                23.75, 90.38, 88.0, OfflineReliefRecord.STATUS_PENDING_LOCAL, 0, now, now);

        // Survivor creates offline request while isolated
        survivorEngine.submitOfflineRequest(record);
        assertEquals(OfflineReliefRecord.STATUS_PENDING_LOCAL, record.getSyncStatus());
        assertEquals(1, survivorStore.getPendingCount());

        // Distributor van arrives into local wireless range
        MeshPeerNode distributorVan = new MeshPeerNode(
                "DIST-VAN-01", "Distributor Mobile Unit", "192.168.49.10",
                true, -58, now);

        survivorTransport.registerDiscoveredPeer(distributorVan);

        // Survivor offload hook transitions record status to QUEUED_MESH
        assertEquals(OfflineReliefRecord.STATUS_QUEUED_MESH, survivorStore.getRecord("REQ-OFFLINE-99").getSyncStatus());
    }

    // =========================================================================
    // 5. DISTRIBUTOR INGESTION & DEDUPLICATION
    // =========================================================================

    @Test
    public void testOpportunisticSyncEngine_DistributorIngestionAndDeduplication() {
        MeshPeerNode senderPeer = new MeshPeerNode(
                "SURV-PHONE", "Survivor Handset", "192.168.49.20", false, -72, System.currentTimeMillis());

        MeshReliefPayload incomingPayload = new MeshReliefPayload(
                "PKT-REQ-700", "SURV-PHONE", "usr_700", "Emergency Water", 10,
                23.80, 90.40, 80.0, System.currentTimeMillis(), 0, 5);

        // First delivery: distributor ingests into localStore and queues in syncManager
        distributorEngine.onPayloadReceived(senderPeer, incomingPayload);

        assertEquals(1, distributorStore.getAllRecords().size());
        assertNotNull(distributorStore.getRecord("REQ-700"));
        assertEquals(1, distributorSyncManager.getSeenPacketCount());

        // Duplicate delivery from re-transmission: must be dropped without duplicate records
        distributorEngine.onPayloadReceived(senderPeer, incomingPayload);
        assertEquals(1, distributorStore.getAllRecords().size());
        assertEquals(1, distributorSyncManager.getSeenPacketCount());
    }

    // =========================================================================
    // 6. CLOUD FLUSH ON RECONNECTION
    // =========================================================================

    @Test
    public void testOpportunisticSyncEngine_CloudFlushOnReconnection() {
        long now = 1700000000000L;
        OfflineReliefRecord rec1 = new OfflineReliefRecord(
                "REQ-ACC-1", "u1", "Survivor 1", "017", "Food", 5, 23.0, 90.0, 50.0,
                OfflineReliefRecord.STATUS_QUEUED_MESH, 1, now, now);
        OfflineReliefRecord rec2 = new OfflineReliefRecord(
                "REQ-ACC-2", "u2", "Survivor 2", "018", "Medicine", 2, 23.0, 90.0, 90.0,
                OfflineReliefRecord.STATUS_QUEUED_MESH, 1, now, now);

        distributorStore.insertRecord(rec1);
        distributorStore.insertRecord(rec2);
        assertEquals(2, distributorStore.getPendingCount());

        AtomicInteger uploadCount = new AtomicInteger(0);
        OpportunisticDisasterSyncEngine.CloudUploadHandler mockUploader = record -> {
            uploadCount.incrementAndGet();
            return true; // Upload simulated success
        };

        // When offline, flush does nothing
        distributorEngine.setCloudConnected(false);
        int uploadedOffline = distributorEngine.flushAccumulatedToCloud(mockUploader);
        assertEquals(0, uploadedOffline);
        assertEquals(2, distributorStore.getPendingCount());

        // When mobile unit returns to base depot with cellular connectivity:
        distributorEngine.setCloudConnected(true);
        int uploadedOnline = distributorEngine.flushAccumulatedToCloud(mockUploader);
        assertEquals(2, uploadedOnline);
        assertEquals(2, uploadCount.get());
        assertEquals(0, distributorStore.getPendingCount());
        assertEquals(OfflineReliefRecord.STATUS_SYNCED_CLOUD, distributorStore.getRecord("REQ-ACC-1").getSyncStatus());
        assertEquals(OfflineReliefRecord.STATUS_SYNCED_CLOUD, distributorStore.getRecord("REQ-ACC-2").getSyncStatus());
    }

    // =========================================================================
    // 7. BATTERY SAVER MODE INTEGRATION
    // =========================================================================

    @Test
    public void testOpportunisticSyncEngine_BatterySaverThrottlesDiscovery() {
        survivorTransport.startDiscovery();
        assertEquals(P2pMeshTransport.P2pState.DISCOVERING, survivorTransport.getCurrentState());

        // Low battery event (< 25%) triggers power conservation
        survivorEngine.setBatterySaverActive(true);
        assertTrue(survivorEngine.isBatterySaverActive());
        assertEquals(P2pMeshTransport.P2pState.IDLE, survivorTransport.getCurrentState());
    }
}
