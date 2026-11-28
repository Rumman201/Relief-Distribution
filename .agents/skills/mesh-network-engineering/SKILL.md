---
name: mesh-network-engineering
description: Peer-to-peer off-grid disaster mesh synchronization, BLE and Wi-Fi Direct relay protocols, hop limits, and packet deduplication.
---

# Mesh Network Engineering Skill

## 1. Purpose
Design, implement, verify, and maintain zero-connectivity peer-to-peer mesh synchronization mechanisms, allowing mobile devices in disaster blackouts to relay critical relief requests and alerts across opportunistic ad-hoc connections.

## 2. Activation Criteria
Activate this skill when:
- Engineering or debugging off-grid communication protocols (Wi-Fi Direct, Nearby Connections, BLE beaconing).
- Implementing packet serialization, hop limiting, and TTL management for relay payloads.
- Managing in-memory deduplication caches and urgency-based packet priority queues.
- Hardening mobile battery consumption and radio duty cycles during continuous mesh discovery.

## 3. Project Context
- **Target Application**: Relief Distribution System (`com.example.reliefdistribution`) Version 2.0.
- **Key Classes**:
  - `MeshReliefPayload.java`: Immutable relay packet with coordinate, urgency, and hop counter metadata.
  - `MeshSyncManager.java`: Thread-safe deduplication cache (LRU 500) and priority-queue dispatcher.

## 4. Engineering Standards
- **Broadcast Storm Prevention**: Every mesh packet must have a unique immutable `packetId` and a hard ceiling on propagation (`maxHops <= 5`).
- **Urgency Prioritization**: Packets with higher urgency scores (trauma medical aid, infant nutrition) must be dispatched ahead of routine supplies.
- **Zero Memory Leaks**: In-memory seen packet caches must be strictly bounded using LRU eviction.

## 5. Execution Procedure
1. Verify payload wire format compatibility.
2. Validate hop incrementation and terminal state upon reaching `maxHops`.
3. Test deduplication against simulated replay bursts.
4. Measure memory footprint and ensure zero thread starvation.
