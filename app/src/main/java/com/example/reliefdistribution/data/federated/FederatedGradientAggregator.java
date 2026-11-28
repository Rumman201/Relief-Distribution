package com.example.reliefdistribution.data.federated;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Version 3.0 Federated Disaster AI Model Gradient Aggregator.
 * Implements Federated Averaging (FedAvg) with L2-norm gradient clipping
 * to aggregate peer AI triage model weights without exposing raw survivor distress data.
 */
public final class FederatedGradientAggregator {

    private final double gradientClippingThreshold;

    public FederatedGradientAggregator() {
        this(1.0); // Default L2 norm clipping threshold C = 1.0
    }

    public FederatedGradientAggregator(double gradientClippingThreshold) {
        this.gradientClippingThreshold = Math.max(0.1, gradientClippingThreshold);
    }

    public double getGradientClippingThreshold() {
        return gradientClippingThreshold;
    }

    /**
     * Local peer model update containing weight deltas and sample count.
     */
    public static final class LocalModelUpdate {
        private final String peerNodeId;
        private final double[] weightGradients;
        private final int sampleCount;
        private final long timestamp;

        public LocalModelUpdate(@NonNull String peerNodeId,
                                @NonNull double[] weightGradients,
                                int sampleCount,
                                long timestamp) {
            this.peerNodeId = Objects.requireNonNull(peerNodeId, "peerNodeId cannot be null");
            Objects.requireNonNull(weightGradients, "weightGradients cannot be null");
            this.weightGradients = weightGradients.clone();
            this.sampleCount = Math.max(1, sampleCount);
            this.timestamp = timestamp;
        }

        @NonNull
        public String getPeerNodeId() {
            return peerNodeId;
        }

        @NonNull
        public double[] getWeightGradients() {
            return weightGradients.clone();
        }

        public int getSampleCount() {
            return sampleCount;
        }

        public long getTimestamp() {
            return timestamp;
        }

        public int getDimension() {
            return weightGradients.length;
        }
    }

    /**
     * Aggregates multiple local peer updates using Federated Averaging (FedAvg)
     * with L2-norm gradient clipping to defend against model poisoning attacks.
     */
    @NonNull
    public double[] aggregateUpdates(@NonNull List<LocalModelUpdate> updates) {
        Objects.requireNonNull(updates, "updates cannot be null");
        if (updates.isEmpty()) {
            return new double[0];
        }

        int dimension = updates.get(0).getDimension();
        for (LocalModelUpdate update : updates) {
            if (update.getDimension() != dimension) {
                throw new IllegalArgumentException("Mismatched gradient dimension! Expected: "
                        + dimension + ", got: " + update.getDimension());
            }
        }

        long totalSamples = 0;
        for (LocalModelUpdate u : updates) {
            totalSamples += u.getSampleCount();
        }

        double[] aggregated = new double[dimension];

        for (LocalModelUpdate update : updates) {
            double[] clipped = clipGradients(update.getWeightGradients(), gradientClippingThreshold);
            double weightRatio = (double) update.getSampleCount() / (double) totalSamples;

            for (int i = 0; i < dimension; i++) {
                aggregated[i] += clipped[i] * weightRatio;
            }
        }

        return aggregated;
    }

    /**
     * Clips the L2-norm of gradient vector to maximum bound C:
     * g_clipped = g * min(1, C / ||g||_2)
     */
    @NonNull
    public double[] clipGradients(@NonNull double[] gradients, double maxNorm) {
        double sumSq = 0.0;
        for (double g : gradients) {
            sumSq += g * g;
        }
        double l2Norm = Math.sqrt(sumSq);

        if (l2Norm <= maxNorm || l2Norm < 1e-12) {
            return gradients.clone();
        }

        double scale = maxNorm / l2Norm;
        double[] clipped = new double[gradients.length];
        for (int i = 0; i < gradients.length; i++) {
            clipped[i] = gradients[i] * scale;
        }
        return clipped;
    }
}
