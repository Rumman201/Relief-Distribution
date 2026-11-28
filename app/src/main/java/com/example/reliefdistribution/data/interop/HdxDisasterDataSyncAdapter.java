package com.example.reliefdistribution.data.interop;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * UN Humanitarian Data Exchange (HDX) / Humanitarian Exchange Language (HXL) Sync Adapter.
 * Provides bidirectional translation between internal relief datasets and standardized
 * UN OCHA tabular HXL formats (#affected, #loc, #item, #status, #org, #date).
 */
public final class HdxDisasterDataSyncAdapter {

    public static final String HXL_ROW_1_HEADER = "Record ID,District,Latitude,Longitude,Beneficiary Count,Relief Needed,Status,Lead Agency,Timestamp";
    public static final String HXL_ROW_2_TAGS   = "#affected+id,#loc+district,#loc+lat,#loc+lon,#affected+casualty+num,#item+relief+needed,#status+distribution,#org+lead,#date+timestamp";

    public static final class HdxReliefRecord {
        private final String recordId;
        private final String district;
        private final double latitude;
        private final double longitude;
        private final int beneficiaryCount;
        private final String reliefCategory;
        private final String distributionStatus;
        private final String leadAgency;
        private final String timestampIso;

        public HdxReliefRecord(@NonNull String recordId,
                               @NonNull String district,
                               double latitude,
                               double longitude,
                               int beneficiaryCount,
                               @NonNull String reliefCategory,
                               @NonNull String distributionStatus,
                               @NonNull String leadAgency,
                               @NonNull String timestampIso) {
            this.recordId = Objects.requireNonNull(recordId, "recordId cannot be null").trim();
            this.district = Objects.requireNonNull(district, "district cannot be null").trim();
            this.latitude = latitude;
            this.longitude = longitude;
            this.beneficiaryCount = Math.max(0, beneficiaryCount);
            this.reliefCategory = Objects.requireNonNull(reliefCategory, "reliefCategory cannot be null").trim();
            this.distributionStatus = Objects.requireNonNull(distributionStatus, "distributionStatus cannot be null").trim();
            this.leadAgency = Objects.requireNonNull(leadAgency, "leadAgency cannot be null").trim();
            this.timestampIso = Objects.requireNonNull(timestampIso, "timestampIso cannot be null").trim();
        }

        @NonNull
        public String getRecordId() { return recordId; }
        @NonNull
        public String getDistrict() { return district; }
        public double getLatitude() { return latitude; }
        public double getLongitude() { return longitude; }
        public int getBeneficiaryCount() { return beneficiaryCount; }
        @NonNull
        public String getReliefCategory() { return reliefCategory; }
        @NonNull
        public String getDistributionStatus() { return distributionStatus; }
        @NonNull
        public String getLeadAgency() { return leadAgency; }
        @NonNull
        public String getTimestampIso() { return timestampIso; }

        @NonNull
        public String toCsvLine() {
            return escapeCsv(recordId) + "," +
                    escapeCsv(district) + "," +
                    latitude + "," +
                    longitude + "," +
                    beneficiaryCount + "," +
                    escapeCsv(reliefCategory) + "," +
                    escapeCsv(distributionStatus) + "," +
                    escapeCsv(leadAgency) + "," +
                    escapeCsv(timestampIso);
        }
    }

    /**
     * Serializes relief records into standard 2-row header HXL CSV string.
     */
    @NonNull
    public static String generateHxlCsv(@NonNull List<HdxReliefRecord> records) {
        Objects.requireNonNull(records, "records cannot be null");
        StringBuilder sb = new StringBuilder();
        sb.append(HXL_ROW_1_HEADER).append("\n");
        sb.append(HXL_ROW_2_TAGS).append("\n");
        for (HdxReliefRecord record : records) {
            sb.append(record.toCsvLine()).append("\n");
        }
        return sb.toString();
    }

    /**
     * Parses standard UN OCHA HXL CSV dataset.
     */
    @NonNull
    public static List<HdxReliefRecord> parseHxlCsv(@NonNull String csvContent) {
        Objects.requireNonNull(csvContent, "csvContent cannot be null");
        String[] lines = csvContent.split("\r?\n");
        if (lines.length < 2) {
            return Collections.emptyList();
        }

        // Validate presence of HXL hashtags in line 2
        String hxlTagLine = lines[1].trim();
        if (!hxlTagLine.contains("#affected+id") || !hxlTagLine.contains("#loc+district")) {
            throw new IllegalArgumentException("Invalid HXL dataset: missing mandatory hashtags in row 2");
        }

        List<HdxReliefRecord> result = new ArrayList<>();
        for (int i = 2; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) continue;

            String[] tokens = line.split(",");
            if (tokens.length >= 9) {
                try {
                    String id = unescapeCsv(tokens[0]);
                    String district = unescapeCsv(tokens[1]);
                    double lat = Double.parseDouble(tokens[2].trim());
                    double lon = Double.parseDouble(tokens[3].trim());
                    int count = Integer.parseInt(tokens[4].trim());
                    String category = unescapeCsv(tokens[5]);
                    String status = unescapeCsv(tokens[6]);
                    String agency = unescapeCsv(tokens[7]);
                    String ts = unescapeCsv(tokens[8]);

                    result.add(new HdxReliefRecord(id, district, lat, lon, count, category, status, agency, ts));
                } catch (NumberFormatException ignored) {}
            }
        }
        return result;
    }

    /**
     * Computes cryptographic SHA-256 digest of records for tamper-evident data exchange.
     */
    @NonNull
    public static String computeDatasetDigest(@NonNull List<HdxReliefRecord> records) {
        Objects.requireNonNull(records, "records cannot be null");
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            for (HdxReliefRecord r : records) {
                digest.update(r.toCsvLine().getBytes(StandardCharsets.UTF_8));
            }
            byte[] hash = digest.digest();
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                hex.append(String.format("%02X", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm unavailable", e);
        }
    }

    /**
     * Filters dataset by target geographic district.
     */
    @NonNull
    public static List<HdxReliefRecord> filterByDistrict(@NonNull List<HdxReliefRecord> records, @NonNull String district) {
        Objects.requireNonNull(records, "records cannot be null");
        Objects.requireNonNull(district, "district cannot be null");
        List<HdxReliefRecord> filtered = new ArrayList<>();
        for (HdxReliefRecord r : records) {
            if (r.getDistrict().equalsIgnoreCase(district.trim())) {
                filtered.add(r);
            }
        }
        return Collections.unmodifiableList(filtered);
    }

    /**
     * Calculates total aggregated beneficiary headcount across all records.
     */
    public static int calculateTotalBeneficiaries(@NonNull List<HdxReliefRecord> records) {
        Objects.requireNonNull(records, "records cannot be null");
        int sum = 0;
        for (HdxReliefRecord r : records) {
            sum += r.getBeneficiaryCount();
        }
        return sum;
    }

    @NonNull
    private static String escapeCsv(@NonNull String val) {
        if (val.contains(",") || val.contains("\"") || val.contains("\n")) {
            return "\"" + val.replace("\"", "\"\"") + "\"";
        }
        return val;
    }

    @NonNull
    private static String unescapeCsv(@NonNull String val) {
        String trimmed = val.trim();
        if (trimmed.startsWith("\"") && trimmed.endsWith("\"") && trimmed.length() >= 2) {
            return trimmed.substring(1, trimmed.length() - 1).replace("\"\"", "\"");
        }
        return trimmed;
    }
}
