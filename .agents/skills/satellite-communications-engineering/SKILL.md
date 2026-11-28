---
name: satellite-communications-engineering
description: 3GPP Non-Terrestrial Network (NTN) direct-to-cell telemetry compaction, 24-bit fixed-point coordinate quantization, orbital link budget estimation, and resilient store-and-forward satellite packet queuing.
---

# Satellite Communications Engineering

## Overview
The `satellite-communications-engineering` skill governs low-bandwidth satellite data compaction, Free Space Path Loss (FSPL) link budget evaluation, and orbital pass store-and-forward queuing for zero-cellular disaster relief communications.

## Core Responsibilities
1. **Ultra-Compact Binary Compaction**: Implement `SatelliteMessagePayload` packing 24-bit fixed-point coordinates (~1.2m precision) into 23-byte binary packets / 31-character URL-safe Base64 SMS strings.
2. **RF Link Budget Calculation**: Model `SatelliteLinkBudgetEstimator` computing slant distance, FSPL, and received power margins for L-band Low Earth Orbit (LEO) satellite constellations.
3. **Orbital Window Feasibility**: Enforce minimum elevation angle thresholding ($\ge 15^\circ$) and positive link margin requirements ($\ge +3.0\text{ dB}$).
4. **Resilient Store-and-Forward Queuing**: Orchestrate `SatelliteStoreAndForwardQueue` ensuring `CRITICAL_SOS` packets prioritize outbound satellite bursts during orbital pass windows.

## Verification Standards
- Binary payload size must not exceed 24 bytes.
- Geographic quantization error must be bounded under 2.5 meters.
- Pure Java implementation; zero Android stub dependencies on local JVM test runners.
