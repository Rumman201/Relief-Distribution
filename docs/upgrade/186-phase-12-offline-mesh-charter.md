# 186 — Phase 12: Offline-First Peer-to-Peer Mesh & Disaster Sync Charter

---

## 1. Executive Program Mission & Humanitarian Context

In major disaster scenarios (severe tropical cyclones, earthquake damage, flash flooding), cellular transmission towers frequently lose grid power, suffer physical damage, or encounter massive backhaul severance. Under these catastrophic conditions, traditional cloud-dependent mobile applications become completely inoperative.

**Phase 12** introduces the **Offline-First Peer-to-Peer Mesh Networking & Local Disaster Sync Protocol** to the Relief Distribution System (`com.example.reliefdistribution`).

```mermaid
flowchart TD
    subgraph DisasterZone["Zero-Connectivity Disaster Camp"]
        S1["Survivor Handset A\n(Creates Offline Aid Request)"] --> Store1["OfflineMeshStore\n(Persisted on Handset)"]
        S2["Survivor Handset B\n(Medical Distress Beacon)"] --> Store2["OfflineMeshStore\n(Persisted on Handset)"]
    end
    Store1 & Store2 --> P2P["P2pMeshTransport\n(Wi-Fi Direct / BLE Local Beaconing)"]
    P2P --> Truck["Mobile Distributor Relief Van\n(Arrives in Disaster Camp)"]
    Truck --> SyncEngine["OpportunisticDisasterSyncEngine\n(Ingests, Deduplicates, Urgency-Sorts)"]
    Truck -. Transit to Base Depot .-> Online["Cellular Tower Restored / Base Depot"]
    Online --> Flush["Cloud Flush:\nAtomic Batch Sync to Firebase RTDB (/ReliefRequests)"]
```

---

## 2. Core Architectural Components Delivered in Phase 12

1. **Offline Datastore Contract & Engine (`OfflineReliefRecord.java`, `OfflineMeshStore.java`, `InMemoryOfflineMeshStore.java`)**:
   - Captures relief requests when disconnected, ensuring zero data loss during app restart or power outage.
   - Bounded in-memory and persisted storage supporting urgency-prioritized sorting.
2. **P2P Mesh Transport & Node Representation (`MeshPeerNode.java`, `P2pMeshTransport.java`)**:
   - Discovers nearby survivor and distributor devices over local ad-hoc wireless links without internet.
   - Tracks signal strength (RSSI in dBm), freshness timestamps, and peer role differentiation.
3. **Opportunistic Disaster Sync Engine (`OpportunisticDisasterSyncEngine.java`)**:
   - Manages automatic payload offload from isolated survivors to arriving relief vehicles.
   - Bounded deduplication and hop limiting preventing broadcast storms.
   - Automated cloud backfill upon reconnecting to cellular networks.
   - Battery-aware throttling conserving handset endurance during prolonged rescue operations.
