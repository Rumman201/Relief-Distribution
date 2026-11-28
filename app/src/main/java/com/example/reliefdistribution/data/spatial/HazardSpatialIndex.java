package com.example.reliefdistribution.data.spatial;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Version 2.0 In-Memory Spatial Hazard Index.
 * Thread-safe registry that cross-checks relief delivery coordinates against active disaster hazard zones.
 */
public final class HazardSpatialIndex {

    private final ConcurrentHashMap<String, HazardZone> activeHazards = new ConcurrentHashMap<>();

    public void addHazardZone(@NonNull HazardZone hazardZone) {
        activeHazards.put(hazardZone.getZoneId(), hazardZone);
    }

    public void removeHazardZone(@NonNull String zoneId) {
        activeHazards.remove(zoneId);
    }

    public void clearAll() {
        activeHazards.clear();
    }

    public int getActiveHazardCount() {
        return activeHazards.size();
    }

    @NonNull
    public List<HazardZone> getAllHazards() {
        return Collections.unmodifiableList(new ArrayList<>(activeHazards.values()));
    }

    /**
     * Finds all active hazard zones intersecting with the specified coordinates.
     */
    @NonNull
    public List<HazardZone> findIntersectingHazards(double latitude, double longitude) {
        List<HazardZone> intersecting = new ArrayList<>();
        for (HazardZone zone : activeHazards.values()) {
            if (zone.containsCoordinate(latitude, longitude)) {
                intersecting.add(zone);
            }
        }
        return intersecting;
    }

    /**
     * Evaluates whether coordinates are free from active critical or high-severity hazards.
     */
    public boolean isSafeCoordinate(double latitude, double longitude) {
        for (HazardZone zone : activeHazards.values()) {
            if (zone.containsCoordinate(latitude, longitude)) {
                if (zone.getSeverity() == HazardZone.Severity.CRITICAL ||
                        zone.getSeverity() == HazardZone.Severity.HIGH) {
                    return false;
                }
            }
        }
        return true;
    }
}
