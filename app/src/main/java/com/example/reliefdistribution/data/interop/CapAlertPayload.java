package com.example.reliefdistribution.data.interop;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * OASIS Common Alerting Protocol (CAP v1.2) Payload.
 * Implements international standard emergency alert formatting (ITU-T X.1303 / OASIS CAP v1.2)
 * for multi-agency disaster interoperability, triage priority scoring, and XML parsing/serialization.
 */
public final class CapAlertPayload {

    public enum Status {
        ACTUAL, EXERCISE, SYSTEM, TEST, DRAFT
    }

    public enum MsgType {
        ALERT, UPDATE, CANCEL, ACK, ERROR
    }

    public enum Scope {
        PUBLIC, RESTRICTED, PRIVATE
    }

    public enum Category {
        GEO, MET, SAFETY, SECURITY, RESCUE, FIRE, HEALTH, ENV, TRANSPORT, INFRA, CBRNE, OTHER
    }

    public enum Urgency {
        IMMEDIATE(40), EXPECTED(25), FUTURE(10), PAST(0), UNKNOWN(0);

        private final int scoreWeight;
        Urgency(int weight) { this.scoreWeight = weight; }
        public int getScoreWeight() { return scoreWeight; }
    }

    public enum Severity {
        EXTREME(40), SEVERE(30), MODERATE(15), MINOR(5), UNKNOWN(0);

        private final int scoreWeight;
        Severity(int weight) { this.scoreWeight = weight; }
        public int getScoreWeight() { return scoreWeight; }
    }

    public enum Certainty {
        OBSERVED(20), LIKELY(15), POSSIBLE(8), UNLIKELY(0), UNKNOWN(0);

        private final int scoreWeight;
        Certainty(int weight) { this.scoreWeight = weight; }
        public int getScoreWeight() { return scoreWeight; }
    }

    private final String identifier;
    private final String sender;
    private final String sentTimestampIso;
    private final Status status;
    private final MsgType msgType;
    private final Scope scope;
    private final Category category;
    private final String event;
    private final Urgency urgency;
    private final Severity severity;
    private final Certainty certainty;
    private final String headline;
    private final String description;
    private final String areaDesc;
    private final double latitude;
    private final double longitude;
    private final double radiusKm;

    public CapAlertPayload(@NonNull String identifier,
                           @NonNull String sender,
                           @NonNull String sentTimestampIso,
                           @NonNull Status status,
                           @NonNull MsgType msgType,
                           @NonNull Scope scope,
                           @NonNull Category category,
                           @NonNull String event,
                           @NonNull Urgency urgency,
                           @NonNull Severity severity,
                           @NonNull Certainty certainty,
                           @NonNull String headline,
                           @NonNull String description,
                           @NonNull String areaDesc,
                           double latitude,
                           double longitude,
                           double radiusKm) {
        this.identifier = Objects.requireNonNull(identifier, "identifier cannot be null").trim();
        this.sender = Objects.requireNonNull(sender, "sender cannot be null").trim();
        this.sentTimestampIso = Objects.requireNonNull(sentTimestampIso, "sentTimestampIso cannot be null").trim();
        this.status = Objects.requireNonNull(status, "status cannot be null");
        this.msgType = Objects.requireNonNull(msgType, "msgType cannot be null");
        this.scope = Objects.requireNonNull(scope, "scope cannot be null");
        this.category = Objects.requireNonNull(category, "category cannot be null");
        this.event = Objects.requireNonNull(event, "event cannot be null").trim();
        this.urgency = Objects.requireNonNull(urgency, "urgency cannot be null");
        this.severity = Objects.requireNonNull(severity, "severity cannot be null");
        this.certainty = Objects.requireNonNull(certainty, "certainty cannot be null");
        this.headline = Objects.requireNonNull(headline, "headline cannot be null").trim();
        this.description = Objects.requireNonNull(description, "description cannot be null").trim();
        this.areaDesc = Objects.requireNonNull(areaDesc, "areaDesc cannot be null").trim();
        this.latitude = latitude;
        this.longitude = longitude;
        this.radiusKm = Math.max(0.1, radiusKm);
    }

    @NonNull
    public String getIdentifier() { return identifier; }
    @NonNull
    public String getSender() { return sender; }
    @NonNull
    public String getSentTimestampIso() { return sentTimestampIso; }
    @NonNull
    public Status getStatus() { return status; }
    @NonNull
    public MsgType getMsgType() { return msgType; }
    @NonNull
    public Scope getScope() { return scope; }
    @NonNull
    public Category getCategory() { return category; }
    @NonNull
    public String getEvent() { return event; }
    @NonNull
    public Urgency getUrgency() { return urgency; }
    @NonNull
    public Severity getSeverity() { return severity; }
    @NonNull
    public Certainty getCertainty() { return certainty; }
    @NonNull
    public String getHeadline() { return headline; }
    @NonNull
    public String getDescription() { return description; }
    @NonNull
    public String getAreaDesc() { return areaDesc; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public double getRadiusKm() { return radiusKm; }

    /**
     * Calculates deterministic multi-criteria dispatch priority score [0, 100].
     */
    public int calculatePriorityScore() {
        int score = urgency.getScoreWeight() + severity.getScoreWeight() + certainty.getScoreWeight();
        return Math.min(100, Math.max(0, score));
    }

    /**
     * Evaluates whether the alert requires immediate life-saving intervention.
     */
    public boolean isLifeThreatening() {
        return severity == Severity.EXTREME ||
                (severity == Severity.SEVERE && urgency == Urgency.IMMEDIATE);
    }

    /**
     * Serializes into OASIS CAP v1.2 XML string.
     */
    @NonNull
    public String toCapXml() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<alert xmlns=\"urn:oasis:names:tc:emergency:cap:1.2\">\n" +
                "  <identifier>" + escapeXml(identifier) + "</identifier>\n" +
                "  <sender>" + escapeXml(sender) + "</sender>\n" +
                "  <sent>" + escapeXml(sentTimestampIso) + "</sent>\n" +
                "  <status>" + formatEnum(status) + "</status>\n" +
                "  <msgType>" + formatEnum(msgType) + "</msgType>\n" +
                "  <scope>" + formatEnum(scope) + "</scope>\n" +
                "  <info>\n" +
                "    <category>" + formatEnum(category) + "</category>\n" +
                "    <event>" + escapeXml(event) + "</event>\n" +
                "    <urgency>" + formatEnum(urgency) + "</urgency>\n" +
                "    <severity>" + formatEnum(severity) + "</severity>\n" +
                "    <certainty>" + formatEnum(certainty) + "</certainty>\n" +
                "    <headline>" + escapeXml(headline) + "</headline>\n" +
                "    <description>" + escapeXml(description) + "</description>\n" +
                "    <area>\n" +
                "      <areaDesc>" + escapeXml(areaDesc) + "</areaDesc>\n" +
                "      <circle>" + String.format(Locale.US, "%.5f,%.5f,%.2f", latitude, longitude, radiusKm) + "</circle>\n" +
                "    </area>\n" +
                "  </info>\n" +
                "</alert>";
    }

    /**
     * Parses standard OASIS CAP v1.2 XML.
     */
    @NonNull
    public static CapAlertPayload fromCapXml(@NonNull String xml) {
        Objects.requireNonNull(xml, "xml cannot be null");

        String id = extractTag(xml, "identifier");
        String sender = extractTag(xml, "sender");
        String sent = extractTag(xml, "sent");
        String statusStr = extractTag(xml, "status");
        String msgTypeStr = extractTag(xml, "msgType");
        String scopeStr = extractTag(xml, "scope");
        String categoryStr = extractTag(xml, "category");
        String event = extractTag(xml, "event");
        String urgencyStr = extractTag(xml, "urgency");
        String severityStr = extractTag(xml, "severity");
        String certaintyStr = extractTag(xml, "certainty");
        String headline = extractTag(xml, "headline");
        String description = extractTag(xml, "description");
        String areaDesc = extractTag(xml, "areaDesc");
        String circle = extractTag(xml, "circle");

        if (id == null || id.isEmpty()) throw new IllegalArgumentException("Missing CAP identifier tag");
        if (sender == null || sender.isEmpty()) throw new IllegalArgumentException("Missing CAP sender tag");
        if (event == null || event.isEmpty()) throw new IllegalArgumentException("Missing CAP event tag");

        Status status = parseEnum(Status.class, statusStr, Status.ACTUAL);
        MsgType msgType = parseEnum(MsgType.class, msgTypeStr, MsgType.ALERT);
        Scope scope = parseEnum(Scope.class, scopeStr, Scope.PUBLIC);
        Category category = parseEnum(Category.class, categoryStr, Category.OTHER);
        Urgency urgency = parseEnum(Urgency.class, urgencyStr, Urgency.UNKNOWN);
        Severity severity = parseEnum(Severity.class, severityStr, Severity.UNKNOWN);
        Certainty certainty = parseEnum(Certainty.class, certaintyStr, Certainty.UNKNOWN);

        double lat = 0.0;
        double lon = 0.0;
        double radius = 10.0;
        if (circle != null && circle.contains(",")) {
            String[] parts = circle.split(",");
            if (parts.length >= 2) {
                try {
                    lat = Double.parseDouble(parts[0].trim());
                    lon = Double.parseDouble(parts[1].trim());
                    if (parts.length >= 3) {
                        radius = Double.parseDouble(parts[2].trim());
                    }
                } catch (NumberFormatException ignored) {}
            }
        }

        return new CapAlertPayload(
                id,
                sender,
                sent != null ? sent : "2026-01-01T00:00:00Z",
                status,
                msgType,
                scope,
                category,
                event,
                urgency,
                severity,
                certainty,
                headline != null ? headline : event,
                description != null ? description : "",
                areaDesc != null ? areaDesc : "Disaster Area",
                lat,
                lon,
                radius
        );
    }

    @Nullable
    private static String extractTag(@NonNull String xml, @NonNull String tagName) {
        Pattern pattern = Pattern.compile("<" + tagName + "(?:\\s+[^>]*)?>(.*?)</" + tagName + ">", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(xml);
        if (matcher.find()) {
            return unescapeXml(matcher.group(1).trim());
        }
        return null;
    }

    @NonNull
    private static String escapeXml(@NonNull String str) {
        return str.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    @NonNull
    private static String unescapeXml(@NonNull String str) {
        return str.replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&apos;", "'")
                .replace("&amp;", "&");
    }

    @NonNull
    private static String formatEnum(@NonNull Enum<?> value) {
        String name = value.name().toLowerCase(Locale.US);
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    @NonNull
    private static <T extends Enum<T>> T parseEnum(@NonNull Class<T> enumClass, @Nullable String str, @NonNull T defaultValue) {
        if (str == null || str.trim().isEmpty()) return defaultValue;
        try {
            return Enum.valueOf(enumClass, str.trim().toUpperCase(Locale.US));
        } catch (IllegalArgumentException e) {
            return defaultValue;
        }
    }
}
