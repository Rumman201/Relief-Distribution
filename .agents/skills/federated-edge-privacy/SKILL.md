---
name: federated-edge-privacy
description: Decentralized on-device spatial casualty clustering, epsilon-differential privacy (ε-DP) Laplace perturbation, privacy budget accounting, and Federated Averaging (FedAvg) with L2-norm gradient clipping.
---

# Federated Edge Privacy

## Overview
The `federated-edge-privacy` skill governs decentralized edge intelligence, spatial casualty clustering, mathematical differential privacy guarantees, and federated model weight aggregation across field disaster relief mobile nodes.

## Core Responsibilities
1. **Decentralized Spatial Clustering**: Implement `DecentralizedCasualtyClusterer` grouping confidential survivor reports into spatial distribution centroids without leaking individual GPS coordinates.
2. **Differential Privacy Guarantee**: Implement `DifferentialPrivacyEngine` injecting calibrated Laplace noise $\text{Lap}(0, \Delta f / \epsilon)$ into aggregate metrics to protect against membership inference attacks.
3. **Privacy Budget Accounting**: Maintain cumulative epsilon consumption tracking and enforce mathematical budget ceilings preventing query re-identification leakage.
4. **Federated Learning Aggregation**: Implement `FederatedGradientAggregator` using Federated Averaging (FedAvg) with strict L2-norm gradient clipping to prevent model poisoning attacks.

## Verification Standards
- Zero unmocked Android dependencies; spatial clustering and noise generation must execute on JVM.
- Privatized count queries must be clamped to non-negative bounds ($\ge 0$).
- L2-norm gradient clipping must strictly bound updates to maximum norm threshold $C$.
