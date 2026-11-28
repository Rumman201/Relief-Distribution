# 223 — Phase 19: OASIS Common Alerting Protocol (CAP v1.2) Architecture

## 1. Standard Protocol Compliance
The OASIS Common Alerting Protocol (CAP v1.2 / ITU-T X.1303) is the internationally recognized digital format for exchanging public emergency alerts, disaster warnings, and incident status notifications across multiple communication systems.

`CapAlertPayload` strictly enforces CAP v1.2 structure:
- **Mandatory Root Elements**: `<identifier>`, `<sender>`, `<sent>`, `<status>`, `<msgType>`, `<scope>`.
- **Mandatory Information Elements**: `<category>`, `<event>`, `<urgency>`, `<severity>`, `<certainty>`, `<headline>`, `<description>`.
- **Target Area Definition**: `<areaDesc>`, `<circle>` formatted as `latitude,longitude,radius_km`.

## 2. Multi-Criteria Triage Priority Scoring
To translate raw CAP alert metadata into actionable resource dispatching priorities, `CapAlertPayload` computes a composite priority score $P \in [0, 100]$:
$$P = W_{\text{urgency}} + W_{\text{severity}} + W_{\text{certainty}}$$

| Attribute | Level | Weight | Description |
| :--- | :--- | :--- | :--- |
| **Urgency** | `Immediate` | 40 | Responsive action should be taken immediately |
| | `Expected` | 25 | Responsive action should be taken soon ($\le 1\text{ hour}$) |
| | `Future` | 10 | Responsive action should be taken in the near future |
| | `Past` / `Unknown` | 0 | Action is no longer required or unknown |
| **Severity** | `Extreme` | 40 | Extraordinary threat to life or property |
| | `Severe` | 30 | Significant threat to life or property |
| | `Moderate` | 15 | Possible threat to life or property |
| | `Minor` | 5 | Minimal threat to life or property |
| **Certainty** | `Observed` | 20 | Determined to have occurred or to be occurring |
| | `Likely` | 15 | Probability $\ge \sim 50\%$ |
| | `Possible` | 8 | Possible but not likely ($< 50\%$) |

Alerts with $P \ge 85$ or those evaluated as `isLifeThreatening()` trigger instant prioritization in the relief dispatch queue.
