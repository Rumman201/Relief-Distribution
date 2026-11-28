# 193 — Phase 13: Multi-Depot Supply Chain & Inventory Routing Architecture

---

## 1. Multi-Depot Logistics Modeling

Humanitarian operations coordinate relief supplies across a hierarchy of staging hubs:
- **Central Strategic Hubs**: High-capacity warehouses storing bulk supplies (e.g. 50,000+ kg).
- **Regional Distribution Centers**: Intermediate staging depots along transportation arteries.
- **Field Staging Depots**: Rapid-deployment depots in close proximity to disaster camps.

```mermaid
flowchart TD
    Req["Incoming Aid Request\n(targetLat, targetLng, quantity)"] --> Engine["MultiDepotAllocationEngine"]
    Engine --> Query["Find Active Depots with Stock >= Quantity"]
    Query --> Calc["Calculate Haversine Distance to Each Candidate Depot"]
    Calc --> Optimal["Select Closest Depot with Sufficient Stock"]
    Optimal --> Deduct["Atomic Allocation (allocateStock)"]
```

---

## 2. Dynamic Inventory Balancing & Inter-Depot Transfers

When a field depot's inventory drops below safety thresholds:
1. `createTransfer`: Initiates an inter-depot manifest from a surplus source depot to the depleted field depot. Source stock is immediately reserved to prevent over-allocation.
2. `dispatchTransfer`: Changes state to `IN_TRANSIT` as trucks depart.
3. `receiveTransfer`: Marks status `RECEIVED` upon arrival, automatically incrementing destination depot stock.
4. Full audit logging tracks which coordinator initiated and completed each supply transfer.
