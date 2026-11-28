---
name: multi-agency-interoperability
description: Multi-agency disaster relief interoperability, OASIS Common Alerting Protocol (CAP v1.2), UN OCHA Humanitarian Data Exchange (HDX/HXL) schema synchronization, and cross-organizational dispatch handoff state machine.
---

# Multi-Agency Interoperability Engineering Skill

## 1. Domain Overview
In large-scale humanitarian crises (cyclones, mega-floods, earthquakes), disaster relief requires tight collaboration across heterogeneous national and international entities (Red Cross/Red Crescent, UN agencies, military relief wings, civil defense, and local NGOs). Proprietary data silos prevent resource sharing and duplicate aid dispatches.

This skill equips agents with engineering protocols for:
1. **OASIS Common Alerting Protocol (CAP v1.2)**: Ingesting and formatting standardized XML/JSON emergency alert broadcasts across all responding agencies.
2. **UN OCHA Humanitarian Data Exchange (HDX) / Humanitarian Exchange Language (HXL)**: Standardizing casualty counts, relief categories, and depot balances using HXL hashtags (`#affected+id`, `#loc+district`, `#item+relief+needed`, `#status+distribution`, `#org+lead`).
3. **Cross-Agency Dispatch Handoff State Machine**: Managing end-to-end aid handoff lifecycles with cryptographic HMAC-SHA256 authorization tokens, SLA timeouts, and automatic military/secondary escalation.

## 2. Invariants & Implementation Rules
- **CAP v1.2 Compliance**: Every emergency alert must define `identifier`, `sender`, `sent`, `status`, `msgType`, `scope`, `category`, `event`, `urgency`, `severity`, and `certainty`.
- **HXL 2-Row Header Standard**: HDX data exports must present human-readable column headers in row 1 followed by standard HXL hashtags in row 2.
- **Cryptographic Handoff Integrity**: Handoff transfers must be signed with HMAC-SHA256 and verified using constant-time comparison (`MessageDigest.isEqual`) before state mutation to `ACCEPTED`.
- **SLA Fallback Escalation**: Unacknowledged or unaccepted dispatches exceeding SLA timeout windows must be safely escalated to higher-tier disaster wings (such as Armed Forces Division) with full audit logging.
