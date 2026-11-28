package com.example.reliefdistribution.data.federated;

import androidx.annotation.NonNull;

import com.example.reliefdistribution.data.spatial.GeoCoordinate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Version 3.0 Decentralized Spatial Casualty Clustering Engine.
 * Aggregates individual survivor locations into localized humanitarian relief clusters
 * on-device without transmitting individual GPS coordinates, preventing privacy leaks.
 */
public final class DecentralizedCasualtyClusterer {

    private final double clusterRadiusMeters;

    public DecentralizedCasualtyClusterer() {
        this(500.0); // 500 meter default spatial aggregation radius
    }

    public DecentralizedCasualtyClusterer(double clusterRadiusMeters) {
        this.clusterRadiusMeters = Math.max(50.0, clusterRadiusMeters);
    }

    public double getClusterRadiusMeters() {
        return clusterRadiusMeters;
    }

    /**
     * Individual confidential survivor report input.
     */
    public static final class SurvivorReport {
        private final String reportId;
        private final GeoCoordinate location;
        private final int casualtyCount;
        private final String primaryNeed;
        private final long timestamp;

        public SurvivorReport(@NonNull String reportId,
                              @NonNull GeoCoordinate location,
                              int casualtyCount,
                              @NonNull String primaryNeed,
                              long timestamp) {
            this.reportId = Objects.requireNonNull(reportId, "reportId cannot be null");
            this.location = Objects.requireNonNull(location, "location cannot be null");
            this.casualtyCount = Math.max(1, casualtyCount);
            this.primaryNeed = Objects.requireNonNull(primaryNeed, "primaryNeed cannot be null");
            this.timestamp = timestamp;
        }

        @NonNull
        public String getReportId() {
            return reportId;
        }

        @NonNull
        public GeoCoordinate getLocation() {
            return location;
        }

        public int getCasualtyCount() {
            return casualtyCount;
        }

        @NonNull
        public String getPrimaryNeed() {
            return primaryNeed;
        }

        public long getTimestamp() {
            return timestamp;
        }
    }

    /**
     * Anonymized, aggregated casualty cluster result.
     */
    public static final class CasualtyCluster {
        private final String clusterId;
        private final GeoCoordinate centroid;
        private final int totalCasualties;
        private final int reportCount;
        private final String dominantNeed;
        private final double maxSpreadMeters;

        public CasualtyCluster(@NonNull String clusterId,
                               @NonNull GeoCoordinate centroid,
                               int totalCasualties,
                               int reportCount,
                               @NonNull String dominantNeed,
                               double maxSpreadMeters) {
            this.clusterId = Objects.requireNonNull(clusterId, "clusterId cannot be null");
            this.centroid = Objects.requireNonNull(centroid, "centroid cannot be null");
            this.totalCasualties = Math.max(0, totalCasualties);
            this.reportCount = Math.max(1, reportCount);
            this.dominantNeed = Objects.requireNonNull(dominantNeed, "dominantNeed cannot be null");
            this.maxSpreadMeters = Math.max(0.0, maxSpreadMeters);
        }

        @NonNull
        public String getClusterId() {
            return clusterId;
        }

        @NonNull
        public GeoCoordinate getCentroid() {
            return centroid;
        }

        public int getTotalCasualties() {
            return totalCasualties;
        }

        public int getReportCount() {
            return reportCount;
        }

        @NonNull
        public String getDominantNeed() {
            return dominantNeed;
        }

        public double getMaxSpreadMeters() {
            return maxSpreadMeters;
        }
    }

    /**
     * Clusters survivor reports into decentralized distribution centroids.
     */
    @NonNull
    public List<CasualtyCluster> clusterReports(@NonNull List<SurvivorReport> reports) {
        Objects.requireNonNull(reports, "reports cannot be null");
        if (reports.isEmpty()) {
            return Collections.emptyList();
        }

        List<SurvivorReport> unassigned = new ArrayList<>(reports);
        List<CasualtyCluster> clusters = new ArrayList<>();

        while (!unassigned.isEmpty()) {
            SurvivorReport seed = unassigned.remove(0);
            List<SurvivorReport> currentClusterMembers = new ArrayList<>();
            currentClusterMembers.add(seed);

            // Find all reports within spatial cluster radius of seed
            List<SurvivorReport> remaining = new ArrayList<>();
            for (SurvivorReport candidate : unassigned) {
                if (seed.getLocation().distanceTo(candidate.getLocation()) <= clusterRadiusMeters) {
                    currentClusterMembers.add(candidate);
                } else {
                    remaining.add(candidate);
                }
            }
            unassigned = remaining;

            // Compute geometric centroid
            double sumLat = 0;
            double sumLon = 0;
            int totalCasualties = 0;
            Map<String, Integer> needFrequency = new HashMap<>();

            for (SurvivorReport member : currentClusterMembers) {
                sumLat += member.getLocation().getLatitude();
                sumLon += member.getLocation().getLongitude();
                totalCasualties += member.getCasualtyCount();

                String need = member.getPrimaryNeed();
                needFrequency.put(need, needFrequency.getOrDefault(need, 0) + 1);
            }

            int memberCount = currentClusterMembers.size();
            GeoCoordinate centroid = new GeoCoordinate(sumLat / memberCount, sumLon / memberCount);

            // Compute max spread distance from centroid
            double maxSpread = 0.0;
            for (SurvivorReport member : currentClusterMembers) {
                double dist = centroid.distanceTo(member.getLocation());
                if (dist > maxSpread) {
                    maxSpread = dist;
                }
            }

            // Identify dominant need
            String dominantNeed = "GENERAL_RELIEF";
            int maxFreq = -1;
            for (Map.Entry<String, Integer> entry : needFrequency.entrySet()) {
                if (entry.getValue() > maxFreq) {
                    maxFreq = entry.getValue();
                    dominantNeed = entry.getKey();
                }
            }

            String clusterId = "CLUSTER-" + UUID.randomUUID().toString().substring(0, 8);
            clusters.add(new CasualtyCluster(clusterId, centroid, totalCasualties, memberCount, dominantNeed, maxSpread));
        }

        return clusters;
    }
}
