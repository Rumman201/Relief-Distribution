# 187 — Phase 12: P2P Transport & Discovery Architecture

---

## 1. P2P Transport Protocol & Operational Layers

The **P2P Mesh Transport Adapter (`P2pMeshTransport`)** provides the physical abstraction layer connecting the mobile device to nearby disaster response handsets and vehicles.

```mermaid
flowchart TD
    App["Relief App Logic\n(Survivor / Distributor)"] --> Engine["OpportunisticDisasterSyncEngine"]
    Engine --> Transport["P2pMeshTransport Layer"]
    Transport --> StateMachine{"Transport State Machine\nIDLE <-> DISCOVERING <-> CONNECTING <-> CONNECTED"}
    StateMachine --> WiDi["Wi-Fi Direct (High Bandwidth / Long Range)"]
    StateMachine --> BLE["BLE Beaconing (Low Power / Continuous Discovery)"]
    WiDi & BLE --> Peer["Discovered MeshPeerNode\n(peerId, RSSI, isDistributor, lastSeen)"]
```

---

## 2. State Machine & Event Lifecycle

The transport cycles through 5 deterministic states:
1. `IDLE`: Radio inactive; no active background scans.
2. `DISCOVERING`: Scanning for peer beacons or Wi-Fi Direct service announcements.
3. `CONNECTING`: Establishing cryptographic and wireless channel handshake with discovered peer.
4. `CONNECTED`: Bidirectional socket/channel established; ready for packet exchange.
5. `SYNCING`: Actively streaming offline relief payloads.

---

## 3. Radio Power & Duty Cycle Conservation

Continuous wireless discovery exhausts handset battery. In disaster scenarios where access to electrical power is severed:
- **Active Scanning Window**: 30 seconds every 2 minutes.
- **Battery-Aware Suppression**: When handset battery falls below $25\%$, `setBatterySaverActive(true)` halts background discovery and transitions the transport to `IDLE` state until explicitly awakened.
- **Signal Tracking**: RSSI values are tracked per peer node to prioritize nearby, high-signal distributors (e.g. RSSI $> -65 \text{ dBm}$).
