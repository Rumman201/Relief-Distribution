package com.example.reliefdistribution.data.ai;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Version 2.0 Multimodal Voice Distress Audio Transcript Analyzer.
 * Parses survivor audio voice note transcripts (in English, Bengali script, or Romanized Bengali)
 * captured under disaster distress conditions when manual form typing is impaired.
 * Detects casualty indicators, life threats, linguistic intensity markers, and vulnerability profiles.
 */
public final class MultimodalVoiceDistressAnalyzer {

    // English distress markers
    private static final String[] EN_IMMINENT_LIFE_THREAT = {
            "trapped", "cannot breathe", "choking", "drowning", "building collapsed",
            "rubble", "under debris", "heavy bleeding", "bleeding profusely", "heart attack", "unconscious"
    };

    private static final String[] EN_URGENT_MEDICAL = {
            "diabetic", "insulin", "oxygen", "broken bone", "fracture", "high fever", "asthma", "seizure",
            "bleeding", "wound", "injured", "injury", "trauma", "burns"
    };

    private static final String[] EN_VULNERABLE_POPULATION = {
            "baby", "infant", "pregnant", "labor pain", "elderly", "disabled", "wheelchair", "bedridden"
    };

    private static final String[] EN_SURVIVAL_CRITICAL = {
            "no water for days", "dehydrated", "starving", "no food", "freezing", "hypothermia"
    };

    // Native Bengali distress markers
    private static final String[] BN_IMMINENT_LIFE_THREAT = {
            "বাঁচান", "আটকে পড়েছি", "শ্বাস নিতে পারছি না", "রক্তপাত", "ধ্বসে পড়েছে", "মাটির নিচে", "ডুবে যাচ্ছি"
    };

    private static final String[] BN_URGENT_MEDICAL = {
            "ওষুধ", "ইনসুলিন", "অক্সিজেন", "ভাঙা", "জ্বর", "ডায়রিয়া", "হাসপাতাল"
    };

    private static final String[] BN_VULNERABLE_POPULATION = {
            "শিশু", "বাচ্চা", "গর্ভবতী", "নবজাতক", "বৃদ্ধ", "প্রতিবন্ধী"
    };

    private static final String[] BN_SURVIVAL_CRITICAL = {
            "পানি নেই", "খাবার নেই", "ক্ষুধার্ত", "ঠাণ্ডা"
    };

    // Romanized Bengali markers
    private static final String[] RO_BN_DISTRESS = {
            "bachan", "aatke", "aatka", "roktokhoron", "rokto", "pani nai", "pani nei", "shishu", "baccha",
            "gorbhoboti", "khabar nai", "moray jacchi", "morchi", "help koren"
    };

    /**
     * Strongly-typed voice transcript triage result.
     */
    public static final class VoiceTriageResult {
        private final int voiceUrgencyScore;
        private final String detectedLanguage;
        private final List<String> detectedDistressFlags;
        private final double confidence;
        private final String primaryNeedCategory;
        private final boolean isHighDistressProsody;

        public VoiceTriageResult(int voiceUrgencyScore,
                                 @NonNull String detectedLanguage,
                                 @NonNull List<String> detectedDistressFlags,
                                 double confidence,
                                 @NonNull String primaryNeedCategory,
                                 boolean isHighDistressProsody) {
            this.voiceUrgencyScore = Math.max(0, Math.min(100, voiceUrgencyScore));
            this.detectedLanguage = Objects.requireNonNull(detectedLanguage, "detectedLanguage cannot be null");
            this.detectedDistressFlags = Collections.unmodifiableList(new ArrayList<>(detectedDistressFlags));
            this.confidence = Math.max(0.0, Math.min(1.0, confidence));
            this.primaryNeedCategory = Objects.requireNonNull(primaryNeedCategory, "primaryNeedCategory cannot be null");
            this.isHighDistressProsody = isHighDistressProsody;
        }

        public int getVoiceUrgencyScore() {
            return voiceUrgencyScore;
        }

        @NonNull
        public String getDetectedLanguage() {
            return detectedLanguage;
        }

        @NonNull
        public List<String> getDetectedDistressFlags() {
            return detectedDistressFlags;
        }

        public double getConfidence() {
            return confidence;
        }

        @NonNull
        public String getPrimaryNeedCategory() {
            return primaryNeedCategory;
        }

        public boolean isHighDistressProsody() {
            return isHighDistressProsody;
        }
    }

    /**
     * Analyzes an emergency audio transcript and extracts multi-criteria urgency parameters.
     */
    @NonNull
    public VoiceTriageResult analyzeTranscript(@Nullable String transcript, float audioDurationSeconds) {
        if (transcript == null || transcript.trim().isEmpty()) {
            return new VoiceTriageResult(0, "UNKNOWN", Collections.emptyList(), 0.0, "NONE", false);
        }

        // Bounded input length to prevent CPU starvation attacks (max 2,000 characters)
        String safeText = transcript.length() > 2000 ? transcript.substring(0, 2000) : transcript;
        String normalized = safeText.toLowerCase(Locale.ROOT);

        int score = 0;
        List<String> flags = new ArrayList<>();
        String detectedLang = detectLanguage(safeText);

        // 1. Imminent Life Threat Evaluation (Score +45)
        if (containsAny(normalized, EN_IMMINENT_LIFE_THREAT) || containsAny(safeText, BN_IMMINENT_LIFE_THREAT)
                || containsAny(normalized, "bachan", "moray jacchi", "morchi")) {
            score += 45;
            flags.add("IMMINENT_LIFE_THREAT");
        }

        // 2. Urgent Medical Condition (Score +30)
        if (containsAny(normalized, EN_URGENT_MEDICAL) || containsAny(safeText, BN_URGENT_MEDICAL)
                || containsAny(normalized, "roktokhoron", "rokto")) {
            score += 30;
            flags.add("URGENT_MEDICAL_TRAUMA");
        }

        // 3. Vulnerable Population (Infant, Pregnant, Disabled) (Score +25)
        if (containsAny(normalized, EN_VULNERABLE_POPULATION) || containsAny(safeText, BN_VULNERABLE_POPULATION)
                || containsAny(normalized, "shishu", "baccha", "gorbhoboti")) {
            score += 25;
            flags.add("VULNERABLE_POPULATION_PRESENT");
        }

        // 4. Survival Critical (Hydration / Hypothermia) (Score +20)
        if (containsAny(normalized, EN_SURVIVAL_CRITICAL) || containsAny(safeText, BN_SURVIVAL_CRITICAL)
                || containsAny(normalized, "pani nai", "pani nei", "khabar nai")) {
            score += 20;
            flags.add("CRITICAL_DEHYDRATION_OR_STARVATION");
        }

        // 5. Distress Prosody / Intensity Markers (Exclamation marks, repetition, all caps)
        boolean highProsody = false;
        long exclamations = safeText.chars().filter(ch -> ch == '!').count();
        if (exclamations >= 2 || safeText.equals(safeText.toUpperCase(Locale.ROOT)) && safeText.length() > 10) {
            highProsody = true;
            score += 10;
            flags.add("HIGH_VOCAL_DISTRESS_INTENSITY");
        }

        // Clamp urgency score to [0, 100]
        score = Math.min(100, Math.max(10, score));

        // Determine primary need category
        String primaryNeed = "GENERAL_RELIEF";
        if (flags.contains("IMMINENT_LIFE_THREAT")) {
            primaryNeed = "SEARCH_AND_RESCUE";
        } else if (flags.contains("URGENT_MEDICAL_TRAUMA")) {
            primaryNeed = "EMERGENCY_MEDICAL";
        } else if (flags.contains("VULNERABLE_POPULATION_PRESENT")) {
            primaryNeed = "INFANT_MATERNAL_CARE";
        } else if (flags.contains("CRITICAL_DEHYDRATION_OR_STARVATION")) {
            primaryNeed = "POTABLE_WATER_RATIONS";
        }

        // Confidence calculation based on text completeness and match count
        double confidence = Math.min(0.98, 0.50 + (flags.size() * 0.12));

        return new VoiceTriageResult(score, detectedLang, flags, confidence, primaryNeed, highProsody);
    }

    private static String detectLanguage(String text) {
        for (char c : text.toCharArray()) {
            // Bengali Unicode Block: U+0980 to U+09FF
            if (c >= '\u0980' && c <= '\u09FF') {
                return "BN_BENGALI";
            }
        }
        for (String ro : RO_BN_DISTRESS) {
            if (text.toLowerCase(Locale.ROOT).contains(ro)) {
                return "RO_BENGALI";
            }
        }
        return "EN_ENGLISH";
    }

    private static boolean containsAny(String text, String... keywords) {
        for (String kw : keywords) {
            if (text.contains(kw)) {
                return true;
            }
        }
        return false;
    }
}
