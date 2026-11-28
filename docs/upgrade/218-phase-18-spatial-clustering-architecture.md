# 218 — Phase 18: Spatial Clustering & Decentralized Centroid Architecture

## 1. Algorithmic Design
In humanitarian crises, survivor distress requests cluster naturally around geography (e.g., collapsed buildings, flooded neighborhoods). Transmitting individual coordinates to cloud or telemetry channels exposes vulnerable civilians.

`DecentralizedCasualtyClusterer` processes incoming raw coordinates locally on field devices:
- **Haversine Distance Metric**: Accurately computes great-circle distance between two geographic coordinates:
  $$d = 2R \arcsin\left(\sqrt{\sin^2\left(\frac{\Delta\phi}{2}\right) + \cos\phi_1\cos\phi_2\sin^2\left(\frac{\Delta\lambda}{2}\right)}\right)$$
- **Neighborhood Radius ($500\text{m}$)**: Points within $500\text{m}$ of an existing cluster centroid are merged into that cluster.
- **Iterative Centroid Update**: When a new coordinate $(\phi_{\text{new}}, \lambda_{\text{new}})$ is assigned to a cluster with $N$ members and centroid $(\bar{\phi}, \bar{\lambda})$, the updated centroid is:
  $$\bar{\phi}_{N+1} = \frac{N \bar{\phi} + \phi_{\text{new}}}{N + 1}, \quad \bar{\lambda}_{N+1} = \frac{N \bar{\lambda} + \lambda_{\text{new}}}{N + 1}$$
- **Disaster Triage Aggregation**: The highest casualty severity (e.g., `CRITICAL_RED`) and cumulative survivor headcount are preserved at the cluster level.

## 2. Zero Coordinate Leakage Guarantee
Centroid clusters expose only aggregate cluster center $(\bar{\phi}, \bar{\lambda})$, radius, total survivor count, and max triage severity. Individual tracking logs are discarded from heap memory following clustering.
