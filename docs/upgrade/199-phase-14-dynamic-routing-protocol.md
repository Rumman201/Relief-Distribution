# 199 — Phase 14: Dynamic Routing Protocol & Tour Optimization

## 1. Routing Engine Architecture
`DisasterRoutingEngine` processes origin and destination coordinates, cross-referencing all three spatial hazard layers:
1. Circular Hazard Zones (`HazardZone` via `HazardSpatialIndex`).
2. Polygonal Hazard Perimeters (`HazardPolygon`).
3. Linear Hazard Obstructions (`LinearHazardObstruction`).

## 2. Autonomous Detour Generation
When a route leg encroaches upon a hazard:
- A detour waypoint is calculated outside the obstacle's bounding envelope plus a 550m safety margin.
- The route is decomposed into sequential `RouteSegment` legs with computed bearings, distances, and travel times.
- The resulting `RouteManifest` is tagged with `isDetourRequired() == true` and explicit hazard warnings.

## 3. Multi-Waypoint Route Optimizer
`MultiWaypointRouteOptimizer` solves multi-camp relief deliveries:
- Accepts a base depot origin and an arbitrary list of survivor delivery coordinates.
- Applies a greedy Nearest-Neighbor Travelling Salesperson heuristic.
- Evaluates each leg through the `DisasterRoutingEngine` to guarantee zero hazard breaches.
