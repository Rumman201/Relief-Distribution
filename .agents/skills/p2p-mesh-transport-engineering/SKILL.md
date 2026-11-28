---
name: p2p-mesh-transport-engineering
description: P2P mesh transport adapters, Wi-Fi Direct and BLE service discovery, opportunistic relaying, signal tracking, and battery-aware duty cycles.
---

# P2P Mesh Transport Engineering Skill

## 1. Purpose
Design, implement, test, and maintain peer-to-peer (P2P) wireless transport adapters for disaster relief operations, enabling ad-hoc device discovery, signal monitoring, and opportunistic payload transfer across local wireless interfaces without cellular infrastructure.

## 2. Activation Criteria
Activate this skill when:
- Implementing or modifying P2P wireless transport layers (Wi-Fi Direct, Nearby Connections, BLE).
- Managing peer discovery state transitions (`IDLE`, `DISCOVERING`, `CONNECTING`, `CONNECTED`, `SYNCING`).
- Engineering opportunistic data synchronization protocols between survivor clusters and mobile distributor vehicles.
- Regulating radio duty cycles and battery consumption during extended off-grid relief operations.

## 3. Project Context
- **Target Application**: Relief Distribution System (`com.example.reliefdistribution`) Version 2.0.
- **Key Classes**:
  - `P2pMeshTransport.java`: Wireless state machine, discovery registry, and transmission loop.
  - `MeshPeerNode.java`: Discovered peer metadata with RSSI tracking and distributor role flags.
  - `OpportunisticDisasterSyncEngine.java`: Automated payload offloading, deduplication, and cloud backfill.

## 4. Engineering Standards
- **Zero Radio Flooding**: Scans must be duty-cycled and automatically paused when device battery drops below 25%.
- **Role Scoping**: High-volume distress payloads must be targeted to verified distributor vehicles rather than broadcast indiscriminately to battery-constrained survivor handsets.
- **Fail-Safe Disconnect**: Peer drop-outs or out-of-range events must be handled gracefully without throwing unhandled exceptions.

## 5. Execution Procedure
1. Verify transport state machine transitions.
2. Validate RSSI tracking and stale node eviction.
3. Test payload offload and delivery across simulated peer networks.
4. Measure memory and CPU consumption during sustained peer scans.
