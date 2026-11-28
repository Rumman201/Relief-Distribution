package com.example.reliefdistribution.data.supplychain;

import androidx.annotation.NonNull;

import java.util.Objects;

/**
 * Version 2.0 Humanitarian Supply Depot.
 * Represents a regional warehouse, staging hub, or field supply depot
 * storing disaster relief inventory.
 */
public final class Depot {

    private static final double EARTH_RADIUS_METERS = 6371000.0;

    private final String depotId;
    private final String depotName;
    private final String address;
    private final double latitude;
    private final double longitude;
    private final double capacityKg;
    private double currentLoadKg;
    private boolean active;

    public Depot(@NonNull String depotId,
                 @NonNull String depotName,
                 @NonNull String address,
                 double latitude,
                 double longitude,
                 double capacityKg,
                 double currentLoadKg,
                 boolean active) {
        this.depotId = Objects.requireNonNull(depotId, "depotId cannot be null");
        this.depotName = Objects.requireNonNull(depotName, "depotName cannot be null");
        this.address = Objects.requireNonNull(address, "address cannot be null");
        this.latitude = latitude;
        this.longitude = longitude;
        this.capacityKg = Math.max(100.0, capacityKg);
        this.currentLoadKg = Math.max(0.0, currentLoadKg);
        this.active = active;
    }

    @NonNull
    public String getDepotId() {
        return depotId;
    }

    @NonNull
    public String getDepotName() {
        return depotName;
    }

    @NonNull
    public String getAddress() {
        return address;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public double getCapacityKg() {
        return capacityKg;
    }

    public double getCurrentLoadKg() {
        return currentLoadKg;
    }

    public void setCurrentLoadKg(double currentLoadKg) {
        this.currentLoadKg = Math.max(0.0, Math.min(capacityKg, currentLoadKg));
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean hasAvailableCapacity(double additionalKg) {
        return (currentLoadKg + additionalKg) <= capacityKg;
    }

    /**
     * Calculates great-circle ground distance from this depot to given coordinates in meters.
     */
    public double distanceTo(double targetLat, double targetLng) {
        double dLat = Math.toRadians(targetLat - latitude);
        double dLon = Math.toRadians(targetLng - longitude);

        double lat1 = Math.toRadians(latitude);
        double lat2 = Math.toRadians(targetLat);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.sin(dLon / 2) * Math.sin(dLon / 2) * Math.cos(lat1) * Math.cos(lat2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_METERS * c;
    }
}
