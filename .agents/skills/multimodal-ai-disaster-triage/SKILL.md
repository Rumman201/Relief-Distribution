---
name: multimodal-ai-disaster-triage
description: Multi-lingual audio voice distress transcription processing, multi-criteria casualty severity scoring, spatial hazard fusion, prompt injection defense, and Version 2.0 release certification.
---

# Multimodal AI Disaster Triage

## Overview
The `multimodal-ai-disaster-triage` skill governs the AI evaluation of multimodal emergency distress signals, dialect-aware voice note parsing, and composite spatial triage scoring for the Relief Distribution System Android application.

## Core Responsibilities
1. **Dialect & Multi-Lingual NLP**: Implement `MultimodalVoiceDistressAnalyzer` for English, Native Bengali script, and Romanized Bengali emergency lexicon matching.
2. **Vulnerability & Casualty Scoring**: Extract life-threat indicators (entrapment under debris, asphyxiation, trauma, childbirth, infant dehydration).
3. **Composite Spatial AI Fusion**: Orchestrate `MultimodalEmergencyTriageEngine` combining structured data, audio transcripts, and spatial hazard proximity (`HazardPolygon`).
4. **Adversarial Guardrails**: Neutralize prompt-injection strings and text-bombs to protect triage priority rankings.
5. **Release Gate Governance**: Validate the 30 Master Release Gates for production release qualification.

## Verification Standards
- Sub-millisecond evaluation latency.
- Deterministic, bounded scoring $[0, 100]$ with explicit explainability summaries.
- Zero fabricated test results; 100% JVM pass rate.
