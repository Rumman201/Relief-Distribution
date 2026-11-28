# 198 — Phase 14: Polygon Hazard Modeling & Spatial Primitives

## 1. Overview
Disaster hazard zones rarely conform to simple circles. Floodplains follow river contours, landslides trace slope fault lines, and wildfire smoke covers irregular polygons.

## 2. Implemented Components
### `GeoCoordinate.java`
- Encapsulates latitude, longitude, and altitude.
- Computes spherical distance using the Haversine formula ($R = 6371000\text{m}$).
- Calculates forward initial azimuth bearing in degrees $[0, 360)$.

### `HazardPolygon.java`
- Arbitrary $N$-vertex polygon boundary with severity rating and active state.
- **Axis-Aligned Bounding Box (AABB)**: Precomputes `minLat`, `maxLat`, `minLng`, `maxLng` for instantaneous $O(1)$ containment rejection.
- **Ray-Casting Algorithm**: Implements Jordan curve theorem (Even-Odd rule) casting an eastward ray from candidate coordinates.
- **Segment Intersection**: Checks CCW orientation of edges to detect whether planned travel vectors intersect the polygon boundary.
- **Centroid Calculation**: Geometric mean calculation for spatial cluster representation.

### `LinearHazardObstruction.java`
- Models collapsed bridges, road cuts, downed power lines, and washed-out causeways.
- Vector projection factor $t = \frac{\vec{AP} \cdot \vec{AB}}{\|\vec{AB}\|^2}$ clamped to $[0, 1]$.
- Configurable safety buffer radius in meters preventing convoys from approaching structurally compromised spans.
