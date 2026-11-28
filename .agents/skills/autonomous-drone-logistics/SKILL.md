---
name: autonomous-drone-logistics
description: Autonomous aerial drone (UAV) delivery telemetry, 3D airspace deconfliction, low-altitude safe transit corridors, and mission feasibility planning for disaster relief operations.
---

# Autonomous Drone Logistics

## Overview
The `autonomous-drone-logistics` skill governs the modeling, 3D airspace deconfliction, battery feasibility analysis, and live telemetry serialization for uncrewed aerial vehicles (UAVs) deployed in humanitarian disaster relief operations.

## Core Responsibilities
1. **3D Telemetry Processing**: Maintain `DroneTelemetryPayload` with altitude AGL, airspeed, heading, battery, and compact wire-format uplink encoding.
2. **3D Geofence Deconfliction**: Implement `DroneNoFlyZone` with vertical ceiling/floor limits and horizontal cylindrical boundary checking for airports, high-voltage grids, and wildfire columns.
3. **Low-Altitude Transit Airways**: Model `LowAltitudeFlightCorridor` ensuring UAVs transit within designated safe altitude bands (60m - 120m AGL).
4. **Feasibility Mission Planning**: Orchestrate `DroneMissionPlanner` to validate payload capacity, round-trip battery endurance (including 25% RTH safety margin), and 3D flight trajectory clearance.

## Verification Standards
- Zero unmocked Android framework dependencies on JVM unit tests.
- Battery calculation must strictly enforce round-trip range plus 25% reserve margin.
- Trajectory clearance must evaluate 3D cylindrical intersection with all active no-fly cylinders.
