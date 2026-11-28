package com.example.reliefdistribution.data.supplychain;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Version 2.0 Multi-Depot Supply Chain & Allocation Engine.
 * Optimizes aid dispatch by matching requests to the geographically closest depot
 * with sufficient available inventory and manages inter-depot stock transfers.
 */
public final class MultiDepotAllocationEngine {

    private final ConcurrentHashMap<String, Depot> depots = new ConcurrentHashMap<>();
    // depotId -> (itemId -> quantity)
    private final ConcurrentHashMap<String, ConcurrentHashMap<String, Integer>> inventoryByDepot = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, DepotStockTransfer> activeTransfers = new ConcurrentHashMap<>();

    private final Object lock = new Object();

    public void registerDepot(@NonNull Depot depot) {
        depots.put(depot.getDepotId(), depot);
        inventoryByDepot.putIfAbsent(depot.getDepotId(), new ConcurrentHashMap<>());
    }

    @Nullable
    public Depot getDepot(@NonNull String depotId) {
        return depots.get(depotId);
    }

    @NonNull
    public List<Depot> getAllDepots() {
        return Collections.unmodifiableList(new ArrayList<>(depots.values()));
    }

    public void addStock(@NonNull String depotId, @NonNull String itemId, int quantity) {
        synchronized (lock) {
            ConcurrentHashMap<String, Integer> depotStock = inventoryByDepot.computeIfAbsent(
                    depotId, k -> new ConcurrentHashMap<>());
            int current = depotStock.getOrDefault(itemId, 0);
            depotStock.put(itemId, Math.max(0, current + quantity));
        }
    }

    public int getStock(@NonNull String depotId, @NonNull String itemId) {
        ConcurrentHashMap<String, Integer> depotStock = inventoryByDepot.get(depotId);
        if (depotStock == null) {
            return 0;
        }
        return depotStock.getOrDefault(itemId, 0);
    }

    /**
     * Finds the closest active depot that holds at least the requested quantity of the item.
     */
    @Nullable
    public Depot findOptimalDepot(@NonNull String itemId, int requestedQuantity, double targetLat, double targetLng) {
        synchronized (lock) {
            Depot optimalDepot = null;
            double shortestDistance = Double.MAX_VALUE;

            for (Depot depot : depots.values()) {
                if (!depot.isActive()) {
                    continue;
                }

                int available = getStock(depot.getDepotId(), itemId);
                if (available >= requestedQuantity) {
                    double dist = depot.distanceTo(targetLat, targetLng);
                    if (dist < shortestDistance) {
                        shortestDistance = dist;
                        optimalDepot = depot;
                    }
                }
            }

            return optimalDepot;
        }
    }

    /**
     * Allocates (deducts) stock from the specified depot if available.
     * Returns true if allocation succeeded; false if insufficient stock.
     */
    public boolean allocateStock(@NonNull String depotId, @NonNull String itemId, int quantity) {
        synchronized (lock) {
            ConcurrentHashMap<String, Integer> depotStock = inventoryByDepot.get(depotId);
            if (depotStock == null) {
                return false;
            }

            int current = depotStock.getOrDefault(itemId, 0);
            if (current < quantity) {
                return false;
            }

            depotStock.put(itemId, current - quantity);
            return true;
        }
    }

    /**
     * Creates an inter-depot transfer manifest and reserves source stock.
     */
    @Nullable
    public DepotStockTransfer createTransfer(@NonNull String sourceDepotId,
                                             @NonNull String destinationDepotId,
                                             @NonNull String itemId,
                                             @NonNull String itemName,
                                             int quantity,
                                             @NonNull String initiatedBy) {
        synchronized (lock) {
            if (sourceDepotId.equals(destinationDepotId)) {
                return null;
            }

            Depot src = depots.get(sourceDepotId);
            Depot dst = depots.get(destinationDepotId);
            if (src == null || dst == null || !src.isActive() || !dst.isActive()) {
                return null;
            }

            // Check and reserve source stock
            if (!allocateStock(sourceDepotId, itemId, quantity)) {
                return null; // Insufficient source stock
            }

            String transferId = "XFER-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            long now = System.currentTimeMillis();
            DepotStockTransfer transfer = new DepotStockTransfer(
                    transferId, sourceDepotId, destinationDepotId, itemId, itemName,
                    quantity, DepotStockTransfer.TransferStatus.REQUESTED, initiatedBy, now, now);

            activeTransfers.put(transferId, transfer);
            return transfer;
        }
    }

    public boolean dispatchTransfer(@NonNull String transferId) {
        DepotStockTransfer transfer = activeTransfers.get(transferId);
        if (transfer != null) {
            return transfer.dispatch();
        }
        return false;
    }

    public boolean receiveTransfer(@NonNull String transferId) {
        synchronized (lock) {
            DepotStockTransfer transfer = activeTransfers.get(transferId);
            if (transfer == null) {
                return false;
            }

            if (transfer.receive()) {
                // Add stock to destination depot
                addStock(transfer.getDestinationDepotId(), transfer.getItemId(), transfer.getQuantity());
                return true;
            }
            return false;
        }
    }

    @Nullable
    public DepotStockTransfer getTransfer(@NonNull String transferId) {
        return activeTransfers.get(transferId);
    }
}
