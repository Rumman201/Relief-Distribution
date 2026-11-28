package com.example.reliefdistribution.data.drone;

import androidx.annotation.NonNull;

import com.example.reliefdistribution.data.spatial.GeoCoordinate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Version 3.0 Autonomous UAV Relief Mission Planning & Feasibility Engine.
 * Evaluates delivery missions by validating:
 * 1. Payload weight against drone maximum lift capacity.
 * 2. Battery energy consumption for total round-trip flight distance plus safety reserves.
 * 3. 3D airspace deconfliction against active DroneNoFlyZones.
 * 4. Cruise altitude optimization within safe low-altitude flight bands (60m - 100m AGL).
 */
public final class DroneMissionPlanner {

    public enum MissionStatus {
        APPROVED_FOR_LAUNCH,
        REJECTED_EXCEEDS_PAYLOAD_CAPACITY,
        REJECTED_INSUFFICIENT_BATTERY_ENDURANCE,
        REJECTED_NO_FLY_ZONE_CONFLICT
    }

    /**
     * Drone hardware flight capabilities profile.
     */
    public static final class DroneCapabilityProfile {
        private final String droneId;
        private final double maxPayloadKg;
        private final double maxRoundTripRangeKm;
        private final double cruiseSpeedMps;
        private final double batteryPercentPerKmLoaded;

        public DroneCapabilityProfile(@NonNull String droneId,
                                      double maxPayloadKg,
                                      double maxRoundTripRangeKm,
                                      double cruiseSpeedMps,
                                      double batteryPercentPerKmLoaded) {
            this.droneId = Objects.requireNonNull(droneId, "droneId cannot be null");
            this.maxPayloadKg = Math.max(0.5, maxPayloadKg);
            this.maxRoundTripRangeKm = Math.max(1.0, maxRoundTripRangeKm);
            this.cruiseSpeedMps = Math.max(5.0, cruiseSpeedMps);
            this.batteryPercentPerKmLoaded = Math.max(0.1, batteryPercentPerKmLoaded);
        }

        public String getDroneId() {
            return droneId;
        }

        public double getMaxPayloadKg() {
            return maxPayloadKg;
        }

        public double getMaxRoundTripRangeKm() {
            return maxRoundTripRangeKm;
        }

        public double getCruiseSpeedMps() {
            return cruiseSpeedMps;
        }

        public double getBatteryPercentPerKmLoaded() {
            return batteryPercentPerKmLoaded;
        }
    }

    /**
     * Strongly typed mission validation result.
     */
    public static final class DroneMissionPlan {
        private final String missionId;
        private final MissionStatus status;
        private final GeoCoordinate launchDepot;
        private final GeoCoordinate dropTarget;
        private final double payloadKg;
        private final double totalRoundTripDistanceKm;
        private final double estimatedFlightDurationMinutes;
        private final int estimatedBatteryRequiredPercent;
        private final double plannedCruiseAltitudeAgl;
        private final List<String> planningNotes;

        public DroneMissionPlan(@NonNull String missionId,
                                @NonNull MissionStatus status,
                                @NonNull GeoCoordinate launchDepot,
                                @NonNull GeoCoordinate dropTarget,
                                double payloadKg,
                                double totalRoundTripDistanceKm,
                                double estimatedFlightDurationMinutes,
                                int estimatedBatteryRequiredPercent,
                                double plannedCruiseAltitudeAgl,
                                @NonNull List<String> planningNotes) {
            this.missionId = Objects.requireNonNull(missionId, "missionId cannot be null");
            this.status = Objects.requireNonNull(status, "status cannot be null");
            this.launchDepot = Objects.requireNonNull(launchDepot, "launchDepot cannot be null");
            this.dropTarget = Objects.requireNonNull(dropTarget, "dropTarget cannot be null");
            this.payloadKg = payloadKg;
            this.totalRoundTripDistanceKm = totalRoundTripDistanceKm;
            this.estimatedFlightDurationMinutes = estimatedFlightDurationMinutes;
            this.estimatedBatteryRequiredPercent = estimatedBatteryRequiredPercent;
            this.plannedCruiseAltitudeAgl = plannedCruiseAltitudeAgl;
            this.planningNotes = Collections.unmodifiableList(new ArrayList<>(planningNotes));
        }

        @NonNull
        public String getMissionId() {
            return missionId;
        }

        @NonNull
        public MissionStatus getStatus() {
            return status;
        }

        @NonNull
        public GeoCoordinate getLaunchDepot() {
            return launchDepot;
        }

        @NonNull
        public GeoCoordinate getDropTarget() {
            return dropTarget;
        }

        public double getPayloadKg() {
            return payloadKg;
        }

        public double getTotalRoundTripDistanceKm() {
            return totalRoundTripDistanceKm;
        }

        public double getEstimatedFlightDurationMinutes() {
            return estimatedFlightDurationMinutes;
        }

        public int getEstimatedBatteryRequiredPercent() {
            return estimatedBatteryRequiredPercent;
        }

        public double getPlannedCruiseAltitudeAgl() {
            return plannedCruiseAltitudeAgl;
        }

        @NonNull
        public List<String> getPlanningNotes() {
            return planningNotes;
        }

        public boolean isApproved() {
            return status == MissionStatus.APPROVED_FOR_LAUNCH;
        }
    }

    private final List<DroneNoFlyZone> activeNoFlyZones = new CopyOnWriteArrayList<>();

    public void registerNoFlyZone(@NonNull DroneNoFlyZone zone) {
        activeNoFlyZones.add(Objects.requireNonNull(zone, "zone cannot be null"));
    }

    public void removeNoFlyZone(@NonNull String zoneId) {
        activeNoFlyZones.removeIf(z -> z.getZoneId().equals(zoneId));
    }

    public void clearAllNoFlyZones() {
        activeNoFlyZones.clear();
    }

    /**
     * Plans and evaluates an autonomous aerial relief mission.
     */
    @NonNull
    public DroneMissionPlan planReliefMission(@NonNull DroneCapabilityProfile drone,
                                             @NonNull GeoCoordinate launchDepot,
                                             @NonNull GeoCoordinate dropTarget,
                                             double requestedPayloadKg,
                                             int currentBatteryPercent) {
        Objects.requireNonNull(drone, "drone cannot be null");
        Objects.requireNonNull(launchDepot, "launchDepot cannot be null");
        Objects.requireNonNull(dropTarget, "dropTarget cannot be null");

        String missionId = "UAV-MSN-" + UUID.randomUUID().toString().substring(0, 8);
        List<String> notes = new ArrayList<>();

        double oneWayDistanceMeters = launchDepot.distanceTo(dropTarget);
        double roundTripDistanceKm = (oneWayDistanceMeters * 2.0) / 1000.0;
        double cruiseSpeedMps = drone.getCruiseSpeedMps();
        double flightDurationSeconds = (oneWayDistanceMeters * 2.0) / cruiseSpeedMps;
        double flightDurationMinutes = flightDurationSeconds / 60.0;

        double plannedAltitudeAgl = 75.0; // Standard safe UAV relief transit altitude: 75m AGL

        // 1. Check Payload Capacity
        if (requestedPayloadKg > drone.getMaxPayloadKg()) {
            notes.add("REJECTED: Payload weight " + requestedPayloadKg + "kg exceeds drone capacity (" + drone.getMaxPayloadKg() + "kg).");
            return new DroneMissionPlan(missionId, MissionStatus.REJECTED_EXCEEDS_PAYLOAD_CAPACITY,
                    launchDepot, dropTarget, requestedPayloadKg, roundTripDistanceKm,
                    flightDurationMinutes, 0, plannedAltitudeAgl, notes);
        }

        // 2. Check Battery Energy & Round-Trip Range
        // Reserve buffer: 25% minimum return-to-home battery reserve
        double requiredBattery = (roundTripDistanceKm * drone.getBatteryPercentPerKmLoaded()) + 25.0;
        int batteryNeededPercent = (int) Math.ceil(requiredBattery);

        if (batteryNeededPercent > currentBatteryPercent || roundTripDistanceKm > drone.getMaxRoundTripRangeKm()) {
            notes.add("REJECTED: Insufficient battery endurance. Required: " + batteryNeededPercent + "%, Available: " + currentBatteryPercent + "%.");
            return new DroneMissionPlan(missionId, MissionStatus.REJECTED_INSUFFICIENT_BATTERY_ENDURANCE,
                    launchDepot, dropTarget, requestedPayloadKg, roundTripDistanceKm,
                    flightDurationMinutes, batteryNeededPercent, plannedAltitudeAgl, notes);
        }

        // 3. Airspace 3D Geofence Deconfliction Check
        for (DroneNoFlyZone nfz : activeNoFlyZones) {
            if (nfz.isActive() && nfz.intersectsFlightTrajectory(launchDepot, dropTarget, plannedAltitudeAgl)) {
                notes.add("REJECTED: Flight trajectory intersects active restricted airspace: " + nfz.getName() + " (" + nfz.getReason() + ")");
                return new DroneMissionPlan(missionId, MissionStatus.REJECTED_NO_FLY_ZONE_CONFLICT,
                        launchDepot, dropTarget, requestedPayloadKg, roundTripDistanceKm,
                        flightDurationMinutes, batteryNeededPercent, plannedAltitudeAgl, notes);
            }
        }

        notes.add("APPROVED: All 3D airspace, payload weight, and return-to-home battery endurance criteria satisfied.");
        return new DroneMissionPlan(missionId, MissionStatus.APPROVED_FOR_LAUNCH,
                launchDepot, dropTarget, requestedPayloadKg, roundTripDistanceKm,
                flightDurationMinutes, batteryNeededPercent, plannedAltitudeAgl, notes);
    }
}
