# Specialist Engineering Skill Registry

This registry documents all active Antigravity engineering skills created and configured for the Relief Distribution System transformation program.

| Skill Name | Purpose | Activation Criteria | Relevant Area | Reusability in Phases 2–10 |
| :--- | :--- | :--- | :--- | :--- |
| `project-intelligence-audit` | Complete codebase exploration, dependency mapping, risk discovery | Starting any phase or auditing unknown code | Workspace & Architecture | Reused in Phase 2, 5, 10 for re-audits |
| `system-architecture-review` | Clean Architecture, MVVM/MVI design, modularization, ADRs | Refactoring God-Activities to ViewModels | Architecture & Refactoring | Core skill for Phase 2 (Architecture Modernization) |
| `backend-engineering` | Firebase Auth, Realtime Database, cloud resilience, offline data | Backend integration, data transactions | Backend & Cloud | Core skill for Phase 3 (Backend & Data Engineering) |
| `frontend-experience-engineering` | Material Design 3, ViewBinding, responsive layouts, accessibility | Designing or editing XML layouts, styles, themes | Presentation / UI | Core skill for Phase 4 (Frontend Transformation) |
| `security-hardening` | Secrets protection, OWASP MASVS, permission boundaries | Handling API keys, auth tokens, permissions | Security & Privacy | Core skill for Phase 6 (Security Hardening) |
| `database-engineering` | Schema design, indexing, data consistency, caching | Modifying data trees, indexing, SQLite/Room | Persistence & Caching | Core skill for Phase 3 & 7 (Data & Performance) |
| `performance-optimization` | Battery optimization, GPS throttling, memory leaks, R8 | Profiling CPU, battery, RAM, APK size | Performance & Runtime | Core skill for Phase 7 (Performance & Scalability) |
| `qa-verification` | Unit testing, Mockito, Espresso, quality gates | Writing/running tests, verifying bug fixes | Testing & QA | Core skill for all phases (Phase 1–10) |
| `devops-reliability` | Gradle automation, CI/CD pipelines, reproducible builds | Modifying build scripts, GitHub Actions | DevOps & CI/CD | Core skill for Phase 8 (DevOps & Reliability) |
| `technical-documentation` | Architecture documentation, ADRs, handoffs | Updating docs/upgrade, authoring ADRs | Documentation & DX | Reused continuously across all phases |
| `mobile-device-qa` | Multi-screen responsiveness, touch testing, permissions | Verifying UI on small/large screens, keyboard | Mobile UX & QA | Reused in Phase 4, 9, 10 |
| `architecture-modernization` | Boundary definition, Clean Architecture/MVVM design | Refactoring monoliths and God-Activities | Architecture & Modernization | Core skill for Phase 2 |
| `safe-large-scale-refactoring` | Strangler Fig pattern, characterization testing, risk isolation | Restructuring and renaming core components | Refactoring & Safety | Core skill for Phase 2–4 |
| `modular-codebase-engineering` | Package structure design, encapsulation, dependency validation | Organizing packages, modules, and boundaries | Code Structure | Core skill for Phase 2–3 |
| `type-safety-and-contracts` | Type safety enforcement, ViewBinding, contract validation | Replacing unsafe casts and view lookups | Type Safety | Core skill for Phase 2 |
| `technical-debt-reduction` | Systematic debt reduction, dead-code removal, de-duplication | Pruning unused files, resolving shadowing | Technical Debt | Core skill for Phase 2 |
| `architecture-regression-testing` | Invariant checks, ViewModel unit testing, Mockito | Testing ViewModels and architectural seams | Testing & Verification | Core skill for Phase 2–10 |
| `backend-api-engineering` | API contract discovery, endpoint validation, structured errors | Designing and testing backend interfaces | API Engineering | Core skill for Phase 3 |
| `database-integrity-engineering` | Schema constraints, Firebase security rules, transactions | Authoring security rules, offline persistence | Database & Security | Core skill for Phase 3 |
| `domain-logic-verification` | Business invariant testing, state transitions, domain rules | Validating relief operations and user workflows | Domain Modeling | Core skill for Phase 3 |
| `distributed-processing-reliability` | Idempotent mutations, backoff retries, disconnect cleanup | Asynchronous jobs, queue processing | Distributed Systems | Core skill for Phase 3 |
| `backend-resilience-and-observability` | PII-safe logging, connection monitoring, health diagnostics | Monitoring connectivity and error recovery | Reliability & SRE | Core skill for Phase 3 |
| `integration-contract-engineering` | External SDK encapsulation, error translation, key protection | Integrating third-party platforms safely | Integration & Cloud | Core skill for Phase 3 |
| `iot-cloud-backend-engineering` | Edge GPS telemetry, rate limiting, disconnect teardown | Mobile edge tracking in disaster zones | IoT & Edge Telemetry | Core skill for Phase 3 |
| `creative-frontend-direction` | Art direction, visual hierarchy, layout composition, typography | Designing and directing mobile UI aesthetics | Creative Direction | Core skill for Phase 4 |
| `advanced-motion-engineering` | Motion architecture, interpolators, ripple feedback, transitions | Adding fluid, performance-aware animations | Motion Engineering | Core skill for Phase 4 |
| `frontend-design-system` | Three-layer design tokens, color palette, typography scales | Building systematic, reusable UI foundations | Design Systems | Core skill for Phase 4 |
| `responsive-experience-engineering` | Multi-screen adaptation, ScrollView containment, soft keyboard | Ensuring UI adapts across device sizes | Responsive UX | Core skill for Phase 4 |
| `accessibility-and-inclusive-ux` | 48dp touch targets, contentDescription, WCAG 2.2 AA contrast | Ensuring inclusive, accessible interactions | Accessibility | Core skill for Phase 4 |
| `premium-interaction-design` | Tactile feedback, floating labels, state indicators, dialogs | Crafting high-quality interactive components | Interaction Design | Core skill for Phase 4 |
| `frontend-performance-profiling` | Hierarchy flattening, overdraw elimination, ViewBinding speed | Optimizing layout rendering and frame rates | UI Performance | Core skill for Phase 4 |
| `visual-regression-and-browser-qa` | Multi-device layout verification, resource linting, UI QA | Auditing visual rendering and regression safety | Visual QA | Core skill for Phase 4 |
| `iot-dashboard-experience` | Telemetry visualization, GPS tracking state, live badges | Building operational maps and edge dashboards | IoT Experience | Core skill for Phase 4 |
| `advanced-feature-engineering` | End-to-end feature discovery, value assessment, vertical slice execution | Building user journeys for Survivors & Distributors | Feature Engineering | Core skill for Phase 5 |
| `production-ai-integration` | AI triage architecture, model evaluation, structured schemas, guardrails | Designing relief prioritization & urgency inference | Artificial Intelligence | Core skill for Phase 5 |
| `agentic-workflow-engineering` | Bounded tool-using agent systems, approval boundaries, dispatch loops | Multi-step aid routing and dispatch orchestration | Agentic Workflows | Core skill for Phase 5 |
| `intelligent-automation-engineering` | Event-driven automation, lifecycle state triggers, stock reservation | Automating request status and notification dispatch | Automation & Workflows | Core skill for Phase 5 |
| `ai-evaluation-and-guardrails` | Quality evaluation datasets, adversarial test cases, latency benchmarks | Validating AI outputs, groundedness & prompt safety | AI Evaluation & QA | Core skill for Phase 5 |
| `third-party-integration-engineering` | Google Maps API, external navigation intents, telecom dialer contracts | Integrating external mapping, geocoding and routing | Integrations & Telephony | Core skill for Phase 5 |
| `iot-feature-engineering` | Mobile edge IoT telemetry, offline breadcrumbs, GPS power throttling | Real-time tracking and offline breadcrumb store | IoT & Edge Telemetry | Core skill for Phase 5 |
| `feature-rollout-and-observability` | Feature flags, circuit breakers, structured logging, rollback controls | Safeguarding runtime feature releases | Observability & SRE | Core skill for Phase 5 |
| `full-stack-feature-qa` | End-to-end testing, domain test coverage, AI quality benchmarks | Comprehensive testing across UI, domain, data tiers | Full-Stack QA | Core skill for Phase 5 |
| `principal-security-audit` | Threat modeling, attack-surface enumeration, trust boundary analysis | Reviewing architecture, threat actors, and CVSS scoring | Security Architecture | Core skill for Phase 6 |
| `zero-trust-access-engineering` | Role-based access control (RBAC), least privilege, microsegmentation | Defining security rules, user isolation, role boundaries | Zero Trust & Auth | Core skill for Phase 6 |
| `authentication-authorization-hardening` | Auth flow hardening, session security, Play Integrity verification | Reviewing login/signup, session lifecycle, token safety | Identity & Auth | Core skill for Phase 6 |
| `secure-api-and-backend` | Secure backend integration, payload validation, TLS 1.3 | Reviewing network config, input validation, transport safety | API & Network Security | Core skill for Phase 6 |
| `ai-agentic-security` | AI guardrails, prompt-injection defense, deterministic bounds | Testing AI triage models, state machine invariants | AI Safety & Security | Core skill for Phase 6 |
| `database-privacy-security` | Data privacy, PII minimization, backup exclusion, rule hardening | Auditing PII in logs, backup rules, RTDB validation | Privacy & Data Security | Core skill for Phase 6 |
| `cloud-infrastructure-hardening` | Firebase rules hardening, API key scoping, App Check integration | Hardening cloud configuration, RTDB rules, API restrictions | Cloud Security | Core skill for Phase 6 |
| `software-supply-chain-security` | Dependency risks, R8/ProGuard code hardening, CI/CD pipeline | Reviewing dependencies, R8 rules, build integrity | Supply Chain & DevSecOps | Core skill for Phase 6 |
| `authorized-security-testing` | Security test automation, boundary fuzzing, negative auth tests | Writing/running security regression tests, negative tests | Security QA & Testing | Core skill for Phase 6 |
| `iot-firmware-security` | Edge telemetry anti-spoofing, replay mitigation, disconnect cleanup | Validating GPS coordinates, buffer bounds, freshness | IoT & Edge Security | Core skill for Phase 6 |
| `security-observability-response` | Security telemetry, PII-safe audit logging, incident response | Designing security audit logs, incident playbooks | SecOps & Observability | Core skill for Phase 6 |
| `security-regression-engineering` | Continuous security verification, invariant testing, fitness gates | Enforcing security invariants in CI/CD and refactorings | Security Verification | Core skill for Phase 6 |
| `end-to-end-performance-engineering` | Baseline collection, critical path profiling, optimization ranking | Establishing performance baselines, bottleneck analysis | Performance Architecture | Core skill for Phase 7 |
| `frontend-runtime-optimization` | Layout flattening, ViewBinding speed, RecyclerView efficiency | Eliminating frame jank, 60/120 FPS optimization | UI / Presentation | Core skill for Phase 7 |
| `backend-throughput-optimization` | Async I/O, bounded thread executors, payload compaction | Optimizing network dispatch and throughput | Backend & Async | Core skill for Phase 7 |
| `database-query-performance` | Query optimization, index verification, transaction tuning | Accelerating RTDB queries and atomic claims | Database & Storage | Core skill for Phase 7 |
| `intelligent-caching-engineering` | Multi-tier LRU cache, tenant-isolated keys, TTL invalidation | In-memory caching for profiles, alerts, inventory | Caching Architecture | Core skill for Phase 7 |
| `scalable-concurrency-engineering` | Bounded thread pools, backpressure, queue capacity limits | Managing background workers, race condition prevention | Concurrency & Queues | Core skill for Phase 7 |
| `resilience-fault-tolerance` | Circuit breakers, exponential backoff with jitter, fallbacks | Handling connection flapping, offline graceful degradation | Resilience & SRE | Core skill for Phase 7 |
| `load-stress-soak-testing` | Controlled load testing, benchmark reproducibility, soak testing | Measuring throughput, tail latencies, memory leaks | Performance QA | Core skill for Phase 7 |
| `production-slo-engineering` | User-centric SLIs, SLO design, error budgets, alert design | Establishing reliability targets and error budgets | SRE & Operations | Core skill for Phase 7 |
| `ai-inference-efficiency` | Triage heuristic optimization, assessment memoization cache | Sub-millisecond AI triage, regex pre-compilation | AI Performance | Core skill for Phase 7 |
| `iot-edge-performance` | Adaptive GPS polling throttling, battery-aware power scaling | Throttling GPS polling by velocity/battery state | IoT & Edge Telemetry | Core skill for Phase 7 |
| `performance-security-regression` | Performance vs security validation, invariant preservation | Verifying zero security regressions from optimizations | Security Verification | Core skill for Phase 7 |
| `principal-devops-engineering` | Platform architecture, operational reliability, release automation | Designing or auditing end-to-end delivery lifecycle | DevOps & Platform | Core skill for Phase 8 |
| `secure-cicd-pipelines` | Secure GitHub Actions, branch protection, artifact provenance | Authoring or modifying CI/CD workflows and actions | CI/CD & Pipeline Security | Core skill for Phase 8 |
| `infrastructure-as-code-engineering` | Declarative cloud datastores, Firebase rules, index automation | Defining or managing declarative cloud configs | Infrastructure as Code | Core skill for Phase 8 |
| `cloud-platform-architecture` | Multi-region failover, cloud resource boundaries, serverless RTDB | Evaluating cloud topology, quotas, and limits | Cloud Architecture | Core skill for Phase 8 |
| `container-kubernetes-operations` | Containerized builds, ephemeral test runners, hermetic testing | Designing Dockerfiles, ephemeral runners, toolchains | Containers & Emulation | Core skill for Phase 8 |
| `production-observability-engineering` | OpenTelemetry, structured JSON logging, trace correlation | Designing logging, metrics capture, trace propagation | Observability & Telemetry | Core skill for Phase 8 |
| `slo-alerting-and-incident-response` | Multi-window burn-rate alerts, pager triggers, incident playbooks | Establishing alert rules, severity triage, postmortems | SRE & Incident Response | Core skill for Phase 8 |
| `progressive-delivery-engineering` | Phased release rings, staged rollouts, automated rollbacks | Managing staged deployment tracks and feature flags | Release Engineering | Core skill for Phase 8 |
| `disaster-recovery-engineering` | Backup export automation, cold/warm recovery, RPO/RTO enforcement | Automating backups, restoration drills, disaster recovery | Disaster Recovery & BCP | Core skill for Phase 8 |
| `mlops-llmops-engineering` | Triage model versioning, inference latency tracking, fallbacks | Deploying/updating triage models, tracking inference | MLOps & AI Operations | Core skill for Phase 8 |
| `iot-fleet-operations` | Distributor GPS tracker fleet management, adaptive sampling | Managing edge trackers, compaction, stale cleanup | IoT Fleet Operations | Core skill for Phase 8 |
| `operational-release-verification` | Release gate validation, pre-flight checks, checksum attestation | Evaluating release readiness, checksums, sign-offs | Release QA & Verification | Core skill for Phase 8 |
| `principal-qa-orchestration` | Risk-based test strategy, verification matrices, quality gates | Orchestrating end-to-end full-system QA | QA Architecture & Leadership | Core skill for Phase 9 |
| `comprehensive-browser-e2e` | End-to-end screen navigation, user journeys, form validation | Testing multi-screen navigation and journeys | UI & E2E Testing | Core skill for Phase 9 |
| `visual-motion-regression` | Visual consistency, Material 3 tokens, layout scaling, motion QA | Reviewing visual rendering and animation smoothness | Visual & Motion QA | Core skill for Phase 9 |
| `accessibility-verification` | WCAG 2.2 AA compliance, TalkBack, 48dp touch targets, contrast | Barrier-free inclusive user interface testing | Accessibility & Inclusive UX | Core skill for Phase 9 |
| `backend-api-contract-qa` | Firebase backend API contracts, schema serialization, errors | Testing data exchange contracts and schemas | API & Data Contract QA | Core skill for Phase 9 |
| `database-integrity-qa` | RTDB schema constraints, atomic transactions, migrations | Verifying data integrity and concurrency safety | Database & Storage QA | Core skill for Phase 9 |
| `adversarial-ai-evaluation` | Adversarial AI triage evaluation, prompt injection defense | Stress-testing AI models and scoring bounds | AI Red Teaming & Quality | Core skill for Phase 9 |
| `workflow-distributed-qa` | Event-driven automations, lifecycle state transitions, retries | Testing automations, queues, and idempotency | Distributed Systems QA | Core skill for Phase 9 |
| `iot-firmware-verification` | Distributor GPS tracker simulation, edge buffer limits, teardown | Simulating edge IoT streams and buffer bounds | IoT & Edge QA | Core skill for Phase 9 |
| `chaos-resilience-verification` | Controlled fault injection, network partition, stress recovery | Verifying failure modes and system recovery | Chaos & Resilience QA | Core skill for Phase 9 |
| `autonomous-defect-remediation` | Automated bug reproduction, root-cause analysis, minimal fixes | Isolating, patching, and testing defects | Defect Remediation & SRE | Core skill for Phase 9 |
| `release-candidate-certification` | Release qualification, checksum attestation, Go/No-Go decision | Independent release candidate assessment | Release Certification | Core skill for Phase 9 |
| `final-system-reconciliation` | Cross-phase findings reconciliation, decision resolution, backlog | Consolidating findings and canonical issues | Chief Software Architecture | Core skill for Phase 10.1 |
| `principal-full-stack-overhaul` | Cross-layer diagnosis, architecture constraints, data contracts | Deep full-stack system refactoring and integration | Principal Full-Stack Engineering | Core skill for Phase 10.1 |
| `final-frontend-polish` | Route inspection, visual design-system, responsive polish, UX | Polishing all 12 Android Activity interfaces | Executive Frontend & UX | Core skill for Phase 10.1 |
| `release-blocker-remediation` | P0/P1 defect verification, root-cause, minimal safe patches | Resolving critical release blockers | Defect Engineering & SRE | Core skill for Phase 10.1 |
| `cross-system-regression-engineering` | Cross-system automated testing, invariant checks, build verification | Running full-system regression protection | Principal QA Architecture | Core skill for Phase 10.1 |
| `final-ai-agentic-hardening` | AI triage guardrails, text-bomb containment, temporal skew defense | Hardening disaster AI scoring and automation | Principal AI & Agentic Systems | Core skill for Phase 10.1 |
| `final-iot-firmware-hardening` | GPS telemetry anti-spoofing, stationary compaction, ring buffer | Hardening mobile edge IoT tracking | Principal IoT & Edge Engineering | Core skill for Phase 10.1 |
| `final-architecture-and-risk-review` | Clean architecture verification, risk registers, ADR governance | Evaluating technical debt and residual risk | Chief Architecture & Risk | Core skill for Phase 10.1 |
| `release-candidate-preparation` | Candidate versioning, SHA-256 attestation, scope freeze, handoff | Preparing verified candidate for Phase 10.2 | Principal Release Engineering | Core skill for Phase 10.1 |
| `independent-release-assessment` | Adversarial quality evaluation, cross-phase verification, release challenge | Independent verification of candidate builds | Independent QA & Certification | Core skill for Phase 10.2 |
| `immutable-artifact-verification` | Cryptographic digest calculation, binary provenance, immutability | Verifying candidate binary checksums and integrity | Release Provenance & Artifact QA | Core skill for Phase 10.2 |
| `production-readiness-review` | Production readiness assessment, non-functional requirements | Auditing architecture, scalability, and operations | Production Engineering & SRE | Core skill for Phase 10.2 |
| `final-security-assurance` | OWASP MASVS compliance, zero-trust invariants, vulnerability defense | Pre-release security qualification and auditing | Cybersecurity & DevSecOps | Core skill for Phase 10.2 |
| `final-reliability-certification` | Resilience validation, offline mode auditing, chaos fault recovery | Certifying reliability under extreme stress | Reliability Engineering | Core skill for Phase 10.2 |
| `release-gate-governance` | Formal quality gate evaluation, release blocker tracking, Go/No-Go | Adjudicating the 30 Master Release Gates | Release Governance & Quality | Core skill for Phase 10.2 |
| `operational-handoff-engineering` | Operational readiness transfer, deployment runbooks, alert playbooks | Formulating operational handoff and deployment | DevOps & Site Reliability | Core skill for Phase 10.2 |
| `final-audit-evidence-packaging` | Audit trail compilation, evidence package indexing, RTM reconciliation | Assembling the regulatory engineering audit dossier | Compliance & Audit Engineering | Core skill for Phase 10.2 |
| `mesh-network-engineering` | P2P off-grid disaster mesh sync, BLE and Wi-Fi Direct relay protocols, hop limits | Engineering peer-to-peer zero-connectivity disaster mesh | Mesh & Off-Grid Systems | Core skill for Phase 11 |
| `p2p-mesh-transport-engineering` | P2P transport adapters, Wi-Fi Direct/BLE discovery, opportunistic relaying | Managing ad-hoc wireless links and discovery duty cycles | Wireless Transport & P2P | Core skill for Phase 12 |
| `cryptographic-handover-verification` | Cryptographic QR scanning, HMAC-SHA256 signatures, anti-replay defense | Verifying aid handover and preventing supply diversion | Cryptography & Supply Chain | Core skill for Phase 13 |
| `disaster-gis-routing-engineering` | Ray-Casting polygon containment, linear obstruction buffering, dynamic detour waypoints | Autonomous routing around flood inundations and collapsed bridges | Spatial GIS & Routing | Core skill for Phase 14 |
| `multimodal-ai-disaster-triage` | Multi-lingual audio voice distress parsing, Bengali NLP, spatial hazard fusion | AI triage for casualties, infants, and trapped disaster victims | Multimodal AI & Triage | Core skill for Phase 15 |
| `autonomous-drone-logistics` | 3D airspace deconfliction, UAV telemetry wire format, battery feasibility planning | Autonomous aerial drone delivery to isolated disaster communities | Aerospace & Drone Logistics | Core skill for Phase 16 |
| `satellite-communications-engineering` | 3GPP NTN direct-to-cell compaction, 24-bit coordinate quantization, link budgets | Satellite emergency telemetry and store-and-forward queue management | Satellite & Space Communications | Core skill for Phase 17 |
| `federated-edge-privacy` | Decentralized spatial clustering, Laplace ε-differential privacy, FedAvg clipping | Privacy-preserving casualty analytics and federated AI triage | Privacy Engineering & Federated AI | Core skill for Phase 18 |
| `multi-agency-interoperability` | OASIS CAP v1.2 alerts, UN OCHA HDX/HXL synchronization, cryptographic dispatch handoffs | Cross-organizational relief coordination and emergency alert broadcasting | Interoperability & Disaster Standards | Core skill for Phase 19 |

All skills reside in `.agents/skills/<skill-name>/SKILL.md` with complete YAML frontmatter and step-by-step engineering protocols. Total registered specialist skills: 116.
