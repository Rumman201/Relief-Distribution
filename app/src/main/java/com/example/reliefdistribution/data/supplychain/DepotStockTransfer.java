package com.example.reliefdistribution.data.supplychain;

import androidx.annotation.NonNull;

import java.util.Objects;

/**
 * Version 2.0 Inter-Depot Stock Transfer Manifest.
 * Tracks the movement of relief supplies between staging depots.
 */
public final class DepotStockTransfer {

    public enum TransferStatus {
        REQUESTED,
        IN_TRANSIT,
        RECEIVED,
        CANCELLED
    }

    private final String transferId;
    private final String sourceDepotId;
    private final String destinationDepotId;
    private final String itemId;
    private final String itemName;
    private final int quantity;
    private TransferStatus status;
    private final String initiatedBy;
    private final long createdAt;
    private long updatedAt;

    public DepotStockTransfer(@NonNull String transferId,
                              @NonNull String sourceDepotId,
                              @NonNull String destinationDepotId,
                              @NonNull String itemId,
                              @NonNull String itemName,
                              int quantity,
                              @NonNull TransferStatus status,
                              @NonNull String initiatedBy,
                              long createdAt,
                              long updatedAt) {
        this.transferId = Objects.requireNonNull(transferId, "transferId cannot be null");
        this.sourceDepotId = Objects.requireNonNull(sourceDepotId, "sourceDepotId cannot be null");
        this.destinationDepotId = Objects.requireNonNull(destinationDepotId, "destinationDepotId cannot be null");
        this.itemId = Objects.requireNonNull(itemId, "itemId cannot be null");
        this.itemName = Objects.requireNonNull(itemName, "itemName cannot be null");
        this.quantity = Math.max(1, quantity);
        this.status = Objects.requireNonNull(status, "status cannot be null");
        this.initiatedBy = Objects.requireNonNull(initiatedBy, "initiatedBy cannot be null");
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @NonNull
    public String getTransferId() {
        return transferId;
    }

    @NonNull
    public String getSourceDepotId() {
        return sourceDepotId;
    }

    @NonNull
    public String getDestinationDepotId() {
        return destinationDepotId;
    }

    @NonNull
    public String getItemId() {
        return itemId;
    }

    @NonNull
    public String getItemName() {
        return itemName;
    }

    public int getQuantity() {
        return quantity;
    }

    @NonNull
    public TransferStatus getStatus() {
        return status;
    }

    @NonNull
    public String getInitiatedBy() {
        return initiatedBy;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public boolean dispatch() {
        if (status == TransferStatus.REQUESTED) {
            this.status = TransferStatus.IN_TRANSIT;
            this.updatedAt = System.currentTimeMillis();
            return true;
        }
        return false;
    }

    public boolean receive() {
        if (status == TransferStatus.IN_TRANSIT) {
            this.status = TransferStatus.RECEIVED;
            this.updatedAt = System.currentTimeMillis();
            return true;
        }
        return false;
    }

    public boolean cancel() {
        if (status == TransferStatus.REQUESTED) {
            this.status = TransferStatus.CANCELLED;
            this.updatedAt = System.currentTimeMillis();
            return true;
        }
        return false;
    }
}
