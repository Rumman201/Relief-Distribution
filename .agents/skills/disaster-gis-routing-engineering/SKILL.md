---
name: disaster-gis-routing-engineering
description: Spatial GIS analytics, Ray-Casting polygon hazard containment, linear obstruction buffer projection, dynamic detour waypoint generation, and multi-stop relief delivery tour optimization for disaster zones.
---

# Disaster GIS Routing Engineering

## Overview
The `disaster-gis-routing-engineering` skill governs the spatial computation, hazard boundary containment, and autonomous dynamic detour navigation protocols within the Relief Distribution System Android application.

## Core Responsibilities
1. **Precision Geodesics**: Maintain `GeoCoordinate` spherical Haversine ground distances and azimuth bearing calculations.
2. **Polygonal Hazard Modeling**: Implement `HazardPolygon` with Axis-Aligned Bounding Box (AABB) pre-rejection and Jordan curve theorem / Ray-Casting Point-in-Polygon (PIP) containment.
3. **Linear Hazard Modeling**: Implement `LinearHazardObstruction` with orthogonal vector projection and safety buffer collision detection for collapsed bridges and washed-out roads.
4. **Autonomous Detour Routing**: Orchestrate `DisasterRoutingEngine` to detect planned route encroachments and generate safe tangential detour waypoints.
5. **Multi-Stop Logistics Sequencing**: Leverage `MultiWaypointRouteOptimizer` to sequence multi-camp delivery routes using hazard-constrained greedy TSP heuristics.

## Verification Standards
- Zero unmocked Android dependencies; spatial algorithms must execute hermetically on JVM.
- Containment checks must execute in sub-millisecond timeframes.
- Segments must undergo bidirectional CCW orientation intersection testing.
