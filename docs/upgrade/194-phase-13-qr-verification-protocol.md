# 194 — Phase 13: Cryptographic QR Handover Verification Protocol

---

## 1. Handover Protocol & Anti-Replay Defense

The **Aid Verification Scanner Engine (`AidVerificationScannerEngine`)** ensures humanitarian rations reach intended recipients while eliminating duplicate claims and fraud.

```mermaid
sequenceDiagram
    autonumber
    participant B as Beneficiary (Handset / Paper QR)
    participant D as Field Distributor Scanner
    participant R as RedeemedTokenRegistry (Anti-Replay)

    B->>D: Presents Optical QR Payload (TOK_V2|tokenId|requestId|...)
    D->>D: Validate Format & Extract Token Fields
    D->>R: isTokenRedeemed(tokenId)?
    alt Token Already In Registry
        R-->>D: Token Already Redeemed!
        D-->>B: REJECT (ALREADY_REDEEMED)
    else First Time Redemption
        D->>D: Verify HMAC-SHA256 Signature (Constant-Time)
        alt Signature Valid & Not Expired
            D->>R: Register HandoverReceipt(receiptId, tokenId, coords, time)
            D-->>B: HANDOVER APPROVED (SUCCESS)
        else Signature Mismatch
            D-->>B: REJECT (INVALID_SIGNATURE)
        else Token Expired
            D-->>B: REJECT (EXPIRED)
        end
    end
```

---

## 2. Replay Defense Mechanics

To prevent duplicate relief claims:
- **Redeemed Token Registry**: Thread-safe registry stores all redeemed `tokenId`s paired with their generated `HandoverReceipt`.
- **Replay Protection**: If an identical QR code is presented to another distributor van (or scanned a second time at the same van), the registry immediately halts redemption with status `ALREADY_REDEEMED`.
- **Audit Receipt**: Contains GPS coordinates of the handover, distributor identifier, and timestamp.

---

## 3. Optical Scanner Fallback: 6-Digit OTP

When adverse weather (heavy rain, mud) coats camera lenses:
- `BeneficiaryHandoverValidator` issues a 6-digit cryptographic confirmation code with a 15-minute TTL.
- Beneficiary provides the verbal code to the distributor, who enters it manually into the field UI.
- Once validated, the OTP is marked `redeemed = true`, preventing re-use.
