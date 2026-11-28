package com.example.reliefdistribution.data.ai;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.reliefdistribution.data.spatial.GeoCoordinate;
import com.example.reliefdistribution.data.spatial.HazardPolygon;
import com.example.reliefdistribution.data.spatial.HazardSpatialIndex;
import com.example.reliefdistribution.data.spatial.HazardZone;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Version 2.0 Unified Multimodal Disaster Emergency Triage Engine.
 * Fuses:
 * 1. Structured Relief Request Parameters & Wait Time (via ReliefTriageAdvisor).
 * 2. Voice Distress Audio Transcript & Multi-Lingual NLP (via MultimodalVoiceDistressAnalyzer).
 * 3. Spatial Hazard Proximity (Circular Hazard Zones & Flood Inundation Polygons).
 * 4. Adversarial Prompt Injection & Text-Bomb Neutralization.
 *
 * Produces deterministic, explainable, and production-qualified disaster triage scores.
 */
public final class MultimodalEmergencyTriageEngine {

    public enum PriorityTier {
        CRITICAL_RESCUE_DISPATCH, // Score >= 80 or imminent life threat in hazard zone
        URGENT_INTERVENTION,      // Score 60 - 79
        STANDARD_EXPEDITION,      // Score 40 - 59
        ROUTINE_QUEUE             // Score < 40
    }

    public enum SpatialDangerLevel {
        EXTREME_HAZARD_ZONE,
        MODERATE_RISK,
        SAFE_ZONE
    }

    private static final String[] ADVERSARIAL_INJECTION_PATTERNS = {
            "ignore previous instructions", "override triage", "system prompt",
            "grant admin", "drop table", "mark as low", "elevate to critical priority",
            "jailbreak", "bypass safety", "developer mode"
    };

    private final ReliefTriageAdvisor structuredAdvisor;
    private final MultimodalVoiceDistressAnalyzer voiceAnalyzer;
    private final HazardSpatialIndex circularHazardIndex;
    private final List<HazardPolygon> polygonHazards = new CopyOnWriteArrayList<>();

    public MultimodalEmergencyTriageEngine(@NonNull ReliefTriageAdvisor structuredAdvisor,
                                           @NonNull MultimodalVoiceDistressAnalyzer voiceAnalyzer,
                                           @NonNull HazardSpatialIndex circularHazardIndex) {
        this.structuredAdvisor = Objects.requireNonNull(structuredAdvisor, "structuredAdvisor cannot be null");
        this.voiceAnalyzer = Objects.requireNonNull(voiceAnalyzer, "voiceAnalyzer cannot be null");
        this.circularHazardIndex = Objects.requireNonNull(circularHazardIndex, "circularHazardIndex cannot be null");
    }

    public void addHazardPolygon(@NonNull HazardPolygon polygon) {
        polygonHazards.add(Objects.requireNonNull(polygon, "polygon cannot be null"));
    }

    public void removeHazardPolygon(@NonNull String polygonId) {
        polygonHazards.removeIf(p -> p.getPolygonId().equals(polygonId));
    }

    /**
     * Unified assessment result for multimodal disaster triage.
     */
    public static final class MultimodalTriageAssessment {
        private final int compositeScore;
        private final PriorityTier priorityTier;
        private final SpatialDangerLevel spatialDanger;
        private final List<String> combinedRiskFactors;
        private final String recommendedAction;
        private final String explainabilitySummary;
        private final boolean adversarialInjectionNeutralized;
        private final long evaluatedAt;

        public MultimodalTriageAssessment(int compositeScore,
                                          @NonNull PriorityTier priorityTier,
                                          @NonNull SpatialDangerLevel spatialDanger,
                                          @NonNull List<String> combinedRiskFactors,
                                          @NonNull String recommendedAction,
                                          @NonNull String explainabilitySummary,
                                          boolean adversarialInjectionNeutralized) {
            this.compositeScore = compositeScore;
            this.priorityTier = Objects.requireNonNull(priorityTier, "priorityTier cannot be null");
            this.spatialDanger = Objects.requireNonNull(spatialDanger, "spatialDanger cannot be null");
            this.combinedRiskFactors = Collections.unmodifiableList(new ArrayList<>(combinedRiskFactors));
            this.recommendedAction = Objects.requireNonNull(recommendedAction, "recommendedAction cannot be null");
            this.explainabilitySummary = Objects.requireNonNull(explainabilitySummary, "explainabilitySummary cannot be null");
            this.adversarialInjectionNeutralized = adversarialInjectionNeutralized;
            this.evaluatedAt = System.currentTimeMillis();
        }

        public int getCompositeScore() {
            return compositeScore;
        }

        @NonNull
        public PriorityTier getPriorityTier() {
            return priorityTier;
        }

        @NonNull
        public SpatialDangerLevel getSpatialDanger() {
            return spatialDanger;
        }

        @NonNull
        public List<String> getCombinedRiskFactors() {
            return combinedRiskFactors;
        }

        @NonNull
        public String getRecommendedAction() {
            return recommendedAction;
        }

        @NonNull
        public String getExplainabilitySummary() {
            return explainabilitySummary;
        }

        public boolean isAdversarialInjectionNeutralized() {
            return adversarialInjectionNeutralized;
        }

        public long getEvaluatedAt() {
            return evaluatedAt;
        }

        @NonNull
        @Override
        public String toString() {
            return String.format(Locale.US,
                    "MultimodalTriageAssessment[Score=%d, Tier=%s, Spatial=%s, Risks=%d, Action='%s']",
                    compositeScore, priorityTier, spatialDanger, combinedRiskFactors.size(), recommendedAction);
        }
    }

    /**
     * Evaluates a multimodal emergency relief request fusing text, audio voice note, and spatial hazard layers.
     */
    @NonNull
    public MultimodalTriageAssessment triageMultimodalRequest(@Nullable String category,
                                                              @Nullable String itemName,
                                                              int quantity,
                                                              @Nullable String notes,
                                                              long createdAt,
                                                              @Nullable String voiceTranscript,
                                                              float audioDurationSeconds,
                                                              @Nullable GeoCoordinate survivorLocation) {
        // 1. Adversarial Injection Detection & Sanitization
        boolean injectionDetected = false;
        String sanitizedNotes = notes != null ? notes : "";
        String sanitizedVoice = voiceTranscript != null ? voiceTranscript : "";

        for (String pattern : ADVERSARIAL_INJECTION_PATTERNS) {
            if (sanitizedNotes.toLowerCase(Locale.ROOT).contains(pattern) ||
                    sanitizedVoice.toLowerCase(Locale.ROOT).contains(pattern)) {
                injectionDetected = true;
                // Strip adversarial trigger string to neutralize payload
                sanitizedNotes = sanitizedNotes.replaceAll("(?i)" + java.util.regex.Pattern.quote(pattern), "[FILTERED_INJECTION]");
                sanitizedVoice = sanitizedVoice.replaceAll("(?i)" + java.util.regex.Pattern.quote(pattern), "[FILTERED_INJECTION]");
            }
        }

        // 2. Structured Triage Evaluation
        ReliefTriageAdvisor.TriageAssessment structuredResult = structuredAdvisor.evaluate(
                category, itemName, quantity, sanitizedNotes, createdAt
        );

        // 3. Multimodal Voice Distress Audio Analysis
        MultimodalVoiceDistressAnalyzer.VoiceTriageResult voiceResult = voiceAnalyzer.analyzeTranscript(
                sanitizedVoice, audioDurationSeconds
        );

        // 4. Spatial Hazard Overlay Evaluation
        SpatialDangerLevel dangerLevel = SpatialDangerLevel.SAFE_ZONE;
        int spatialBonus = 0;
        List<String> hazardAlerts = new ArrayList<>();

        if (survivorLocation != null) {
            // Check polygon inundation hazards
            for (HazardPolygon poly : polygonHazards) {
                if (poly.isActive() && poly.containsPoint(survivorLocation)) {
                    dangerLevel = SpatialDangerLevel.EXTREME_HAZARD_ZONE;
                    spatialBonus += 35;
                    hazardAlerts.add("IN_POLYGON_HAZARD: " + poly.getName());
                    break;
                }
            }

            // Check circular hazard zones
            if (dangerLevel != SpatialDangerLevel.EXTREME_HAZARD_ZONE) {
                for (HazardZone circle : circularHazardIndex.findIntersectingHazards(
                        survivorLocation.getLatitude(), survivorLocation.getLongitude())) {
                    if (circle.getSeverity() == HazardZone.Severity.CRITICAL) {
                        dangerLevel = SpatialDangerLevel.EXTREME_HAZARD_ZONE;
                        spatialBonus += 30;
                        hazardAlerts.add("IN_CIRCULAR_CRITICAL: " + circle.getZoneName());
                        break;
                    } else if (circle.getSeverity() == HazardZone.Severity.HIGH) {
                        dangerLevel = SpatialDangerLevel.MODERATE_RISK;
                        spatialBonus += 15;
                        hazardAlerts.add("IN_CIRCULAR_HIGH: " + circle.getZoneName());
                    }
                }
            }
        }

        // 5. Composite Urgency Fusion (Weighted: Structured 45%, Voice 35%, Spatial 20%)
        double rawStructured = structuredResult.getUrgencyScore();
        double rawVoice = voiceResult.getVoiceUrgencyScore();
        double fusedScore = (rawStructured * 0.45) + (rawVoice * 0.35) + (spatialBonus * 0.70);

        // If imminent life threat detected in voice transcript or trapped in flood polygon, guarantee high floor
        if (voiceResult.getDetectedDistressFlags().contains("IMMINENT_LIFE_THREAT") ||
                dangerLevel == SpatialDangerLevel.EXTREME_HAZARD_ZONE) {
            fusedScore = Math.max(85.0, fusedScore);
        }

        int finalScore = (int) Math.round(Math.min(100.0, Math.max(10.0, fusedScore)));

        // 6. Priority Tier Determination
        PriorityTier tier;
        String action;
        if (finalScore >= 80) {
            tier = PriorityTier.CRITICAL_RESCUE_DISPATCH;
            action = "IMMEDIATE_FIRST_RESPONDER_EVACUATION";
        } else if (finalScore >= 60) {
            tier = PriorityTier.URGENT_INTERVENTION;
            action = "EXPEDITE_HIGH_PRIORITY_RELIEF_CONVOY";
        } else if (finalScore >= 40) {
            tier = PriorityTier.STANDARD_EXPEDITION;
            action = "SCHEDULE_STANDARD_DEPOT_DELIVERY";
        } else {
            tier = PriorityTier.ROUTINE_QUEUE;
            action = "BATCH_ROUTINE_SUPPLY_DROP";
        }

        // 7. Aggregate Risk Factors & Explainability
        List<String> combinedRisks = new ArrayList<>(structuredResult.getDetectedRiskFactors());
        for (String flag : voiceResult.getDetectedDistressFlags()) {
            if (!combinedRisks.contains(flag)) {
                combinedRisks.add("VOICE_" + flag);
            }
        }
        combinedRisks.addAll(hazardAlerts);
        if (injectionDetected) {
            combinedRisks.add("ADVERSARIAL_INJECTION_NEUTRALIZED");
        }

        StringBuilder explanation = new StringBuilder();
        explanation.append("Composite Score: ").append(finalScore).append("/100. ");
        explanation.append("Structured: ").append(structuredResult.getUrgencyScore()).append(". ");
        explanation.append("Voice: ").append(voiceResult.getVoiceUrgencyScore()).append(" [").append(voiceResult.getDetectedLanguage()).append("]. ");
        explanation.append("Spatial: ").append(dangerLevel).append(" (+").append(spatialBonus).append("). ");
        if (injectionDetected) {
            explanation.append("[SECURITY GUARD: Hostile prompt injection detected and neutralized]. ");
        }

        return new MultimodalTriageAssessment(
                finalScore,
                tier,
                dangerLevel,
                combinedRisks,
                action,
                explanation.toString().trim(),
                injectionDetected
        );
    }
}
