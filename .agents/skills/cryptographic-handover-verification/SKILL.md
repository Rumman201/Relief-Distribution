---
name: cryptographic-handover-verification
description: Cryptographic QR token scanning, HMAC-SHA256 signature verification, anti-replay defenses, and multi-depot allocation.
---

# Cryptographic Handover Verification Skill

## 1. Purpose
Design, implement, audit, and maintain cryptographic verification protocols for humanitarian aid distribution, eliminating aid diversion, ghost deliveries, and duplicate claims in disaster relief camps.

## 2. Activation Criteria
Activate this skill when:
- Engineering QR code or token-based aid verification workflows.
- Implementing HMAC-SHA256 signature calculation and constant-time validation.
- Enforcing anti-replay registries and single-use token redemption guards.
- Connecting handover receipts to multi-depot inventory stock deductions.

## 3. Project Context
- **Target Application**: Relief Distribution System (`com.example.reliefdistribution`) Version 2.0.
- **Key Classes**:
  - `AidHandoverToken.java`: Token generator and HMAC-SHA256 signature engine.
  - `AidVerificationScannerEngine.java`: Scanned QR processor and anti-replay registry.
  - `HandoverReceipt.java`: Immutable verification receipt with GPS and timestamp.
  - `BeneficiaryHandoverValidator.java`: 6-digit numeric OTP fallback validator.
  - `MultiDepotAllocationEngine.java`: Geographically aware depot inventory allocator.

## 4. Engineering Standards
- **Constant-Time Comparison**: Signatures must always be compared via `MessageDigest.isEqual` to prevent timing attacks.
- **Strict Anti-Replay**: Any token presented more than once must be rejected with `ALREADY_REDEEMED`.
- **Location & Time Auditing**: Every successful handover must record precision coordinates and timestamps in the receipt.

## 5. Execution Procedure
1. Verify token structure and expiration timestamps.
2. Validate HMAC-SHA256 signature against secret key.
3. Check token against the redeemed token registry.
4. Record receipt and decrement corresponding depot stock atomically.
