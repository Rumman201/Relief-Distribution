# 189 — Phase 12: Opportunistic Sync Protocol & Cloud Backfill

---

## 1. Protocol Overview & Multi-Hop Relay Lifecycle

The **Opportunistic Disaster Sync Engine (`OpportunisticDisasterSyncEngine`)** defines how data flows between disconnected field participants, mobile distribution vans, and the central Firebase cloud repository.

```mermaid
sequenceDiagram
    autonumber
    participant S as Isolated Survivor Handset
    participant T as Distributor Relief Van
    participant C as Firebase Cloud (RTDB)

    Note over S: Cellular Blackout (Zero Internet)
    S->>S: Creates Offline Aid Request (STATUS_PENDING_LOCAL)
    Note over S,T: Distributor Van drives into camp wireless range
    T-->>S: P2P Beacon Announcement (isDistributor=true)
    S->>T: Transmit MeshReliefPayload (toMeshPayload)
    S->>S: Update status to STATUS_QUEUED_MESH
    T->>T: Ingest into Distributor Store & Deduplicate
    Note over T: Distributor drives to area with restored 4G/5G
    T->>C: flushAccumulatedToCloud()
    C-->>T: 200 OK / Mutation Committed
    T->>T: Mark record STATUS_SYNCED_CLOUD
```

---

## 2. Deduplication & Replay Defense

In multi-device disaster mesh topologies, multiple survivor phones or peer relays may broadcast identical distress packets.
- **Seen Packet LRU Cache**: The engine maintains a bounded cache of the last 500 processed `packetId` entries.
- **Duplicate Suppression**: Any packet whose `packetId` already exists in `seenPacketIds` is immediately dropped, preventing broadcast loops and excessive processing.
- **Hop Ceiling**: If a packet reaches `maxHops = 5`, it is stored locally if unfulfilled, but propagation halts, protecting battery and wireless spectrum.

---

## 3. Reconnection Flush & Cloud Backfill

When mobile distributor units return to cellular coverage or central command depots:
1. `setCloudConnected(true)` arms the cloud synchronization pipeline.
2. `flushAccumulatedToCloud(uploader)` iterates over all pending ingested records in order of urgency.
3. Successfully committed cloud records transition immediately to `STATUS_SYNCED_CLOUD`.
4. Zero orphan records; full traceability preserved.
