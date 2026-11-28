# 188 — Phase 12: Offline-First Local Datastore Architecture

---

## 1. Datastore Architecture & Invariant Guarantees

In cellular dead zones, the **Offline Mesh Store (`OfflineMeshStore`)** serves as the source of truth for all disaster aid requests generated on the client.

```mermaid
flowchart LR
    UI["Survivor Request UI\n(CreateReliefRequestActivity)"] --> FailCheck{"Network / Firebase\nAvailable?"}
    FailCheck -- Yes --> RTDB["Firebase Realtime Database (/ReliefRequests)"]
    FailCheck -- No / Timeout --> LocalStore["OfflineMeshStore\n(STATUS_PENDING_LOCAL)"]
    LocalStore --> P2P_Sync["P2P Mesh Discovery & Relay"]
```

---

## 2. Record Schema & Lifecycle State Machine

Each local record encapsulates:
- `requestId`: Globally unique identifier (`REQ-timestamp-UUID`).
- `userId`: Authenticated survivor Firebase UID.
- `survivorName`: Contact name for aid handover.
- `phone`: Mobile number for SMS / local identification.
- `reliefType`: Category of requested supplies (`Food`, `Water`, `Medicine`, `Shelter`).
- `quantity`: Positive integer representing requested rations.
- `latitude` / `longitude`: Precision geographic coordinates.
- `urgencyScore`: Computed disaster triage priority $[0.0, 100.0]$.
- `syncStatus`:
  - `0`: `STATUS_PENDING_LOCAL` (Saved on survivor handset; not yet transmitted).
  - `1`: `STATUS_QUEUED_MESH` (Transmitted to arriving distributor van or peer relay).
  - `2`: `STATUS_SYNCED_CLOUD` (Confirmed synced to Firebase Realtime Database).
  - `3`: `STATUS_CANCELLED` (Cancelled by survivor prior to physical dispatch).
- `hopCount`: Propagation hop counter.

---

## 3. Concurrency Safety & Query Indexing

- **Urgency Ordering**: `getPendingRecords()` automatically indexes and sorts queued requests by `urgencyScore` descending, ensuring life-critical medical trauma requests are extracted first during brief wireless connection windows.
- **Atomic State Transitions**: Thread-safe updates prevent double-syncing or duplicate cloud mutations.
