# 192 — Phase 13: Cryptographic QR Aid Handover & Multi-Depot Supply Chain Charter

---

## 1. Executive Program Mission & Logistics Context

In large-scale humanitarian relief operations, chaos at distribution camps frequently leads to **aid diversion, double-claiming, and inventory leakage**. Without cryptographic verification, bad actors can claim supplies multiple times at different relief trucks, leaving genuine victims stranded without food or medicine. Furthermore, relief organizations operate across **multiple regional depots**, requiring intelligent stock allocation to dispatch aid from the nearest warehouse with adequate stock.

**Phase 13** delivers the **Cryptographic QR Aid Handover & Multi-Depot Supply Chain Verification Subsystem** for the Relief Distribution System (`com.example.reliefdistribution`).

```mermaid
flowchart TD
    Beneficiary["Survivor / Beneficiary\n(Presents Cryptographic QR Code)"] --> Truck["Distributor Field Vehicle\n(Scans Optical QR Payload)"]
    Truck --> Scanner["AidVerificationScannerEngine\n(HMAC-SHA256 Signature Verification)"]
    Scanner --> ReplayCheck{"RedeemedTokenStore\nToken Already Redeemed?"}
    ReplayCheck -- Yes --> Reject["REJECT: ALREADY_REDEEMED\n(Replay Attack Blocked)"]
    ReplayCheck -- No --> Accept["VERIFY & REDEEM:\nGenerate HandoverReceipt"]
    Accept --> DepotEngine["MultiDepotAllocationEngine\n(Deduct Stock from Nearest Active Depot)"]
```

---

## 2. Core Architectural Subsystems Delivered in Phase 13

1. **Multi-Depot Logistics Engine (`Depot.java`, `DepotStockTransfer.java`, `MultiDepotAllocationEngine.java`)**:
   - Geographically aware depot modeling with Haversine distance calculations.
   - Proximity-based inventory matching: automatically identifies the nearest active depot holding $\ge$ the requested quantity.
   - Inter-depot stock transfer manifests with state machine transitions (`REQUESTED` -> `IN_TRANSIT` -> `RECEIVED`).
2. **Cryptographic QR Verification Engine (`HandoverReceipt.java`, `AidVerificationScannerEngine.java`)**:
   - Optical QR verification validating HMAC-SHA256 signatures, timestamps, and payload bounds.
   - Anti-replay defense: single-use redemption tracking preventing double-claiming across different distributor vans.
   - Generates immutable audit receipts with GPS coordinates and timestamps.
3. **Beneficiary Fallback OTP Validator (`BeneficiaryHandoverValidator.java`)**:
   - Secure 6-digit numeric OTP generator and validator with 15-minute expiration as an optical fallback when camera lenses are muddy or damaged in flood conditions.
