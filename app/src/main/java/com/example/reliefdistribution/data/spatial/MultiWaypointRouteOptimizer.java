package com.example.reliefdistribution.data.spatial;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Version 2.0 Multi-Waypoint Route Optimizer for Field Relief Distributors.
 * Sequences multi-stop deliveries to survivor camps and drop points using a greedy
 * Nearest-Neighbor TSP heuristic constrained by hazard zone safety.
 */
public final class MultiWaypointRouteOptimizer {

    private final DisasterRoutingEngine routingEngine;

    public MultiWaypointRouteOptimizer(@NonNull DisasterRoutingEngine routingEngine) {
        this.routingEngine = Objects.requireNonNull(routingEngine, "routingEngine cannot be null");
    }

    /**
     * Sequences stops starting from depot to all delivery stops in minimal distance order,
     * validating each route leg with the DisasterRoutingEngine.
     */
    @NonNull
    public List<RouteManifest> planOptimizedDeliveryTour(@NonNull GeoCoordinate depotOrigin,
                                                         @NonNull List<GeoCoordinate> deliveryStops) {
        Objects.requireNonNull(depotOrigin, "depotOrigin cannot be null");
        Objects.requireNonNull(deliveryStops, "deliveryStops cannot be null");

        if (deliveryStops.isEmpty()) {
            return Collections.emptyList();
        }

        List<GeoCoordinate> unvisited = new ArrayList<>(deliveryStops);
        List<RouteManifest> tourManifests = new ArrayList<>();

        GeoCoordinate current = depotOrigin;

        while (!unvisited.isEmpty()) {
            int nearestIdx = 0;
            double shortestDistance = Double.MAX_VALUE;

            for (int i = 0; i < unvisited.size(); i++) {
                double dist = current.distanceTo(unvisited.get(i));
                if (dist < shortestDistance) {
                    shortestDistance = dist;
                    nearestIdx = i;
                }
            }

            GeoCoordinate nextStop = unvisited.remove(nearestIdx);
            RouteManifest legManifest = routingEngine.calculateRoute(current, nextStop);
            tourManifests.add(legManifest);
            current = nextStop;
        }

        return tourManifests;
    }

    /**
     * Calculates the total ground distance across an entire multi-stop tour.
     */
    public double calculateTourTotalDistanceMeters(@NonNull List<RouteManifest> tour) {
        double total = 0.0;
        for (RouteManifest leg : tour) {
            total += leg.getTotalDistanceMeters();
        }
        return total;
    }
}
