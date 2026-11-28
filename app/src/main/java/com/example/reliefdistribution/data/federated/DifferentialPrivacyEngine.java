package com.example.reliefdistribution.data.federated;

import androidx.annotation.NonNull;

import java.util.Random;

/**
 * Version 3.0 Edge Differential Privacy Engine.
 * Injects calibrated Laplace perturbation noise into aggregate disaster metrics
 * to mathematically guarantee epsilon-differential privacy (ε-DP), protecting
 * individual vulnerable survivors from re-identification and tracking attacks.
 */
public final class DifferentialPrivacyEngine {

    private final double epsilonPerQuery;
    private final double totalBudgetEpsilon;
    private final Random random;
    private double consumedBudgetEpsilon = 0.0;
    private final Object lock = new Object();

    public DifferentialPrivacyEngine() {
        this(0.5, 5.0); // 0.5 epsilon per query, total budget 5.0
    }

    public DifferentialPrivacyEngine(double epsilonPerQuery, double totalBudgetEpsilon) {
        this(epsilonPerQuery, totalBudgetEpsilon, new Random());
    }

    public DifferentialPrivacyEngine(double epsilonPerQuery, double totalBudgetEpsilon, @NonNull Random random) {
        if (epsilonPerQuery <= 0.0) {
            throw new IllegalArgumentException("epsilonPerQuery must be positive: " + epsilonPerQuery);
        }
        if (totalBudgetEpsilon < epsilonPerQuery) {
            throw new IllegalArgumentException("totalBudgetEpsilon must be >= epsilonPerQuery: " + totalBudgetEpsilon);
        }
        this.epsilonPerQuery = epsilonPerQuery;
        this.totalBudgetEpsilon = totalBudgetEpsilon;
        this.random = random;
    }

    public double getEpsilonPerQuery() {
        return epsilonPerQuery;
    }

    public double getTotalBudgetEpsilon() {
        return totalBudgetEpsilon;
    }

    public double getConsumedBudgetEpsilon() {
        synchronized (lock) {
            return consumedBudgetEpsilon;
        }
    }

    public double getRemainingBudgetEpsilon() {
        synchronized (lock) {
            return Math.max(0.0, totalBudgetEpsilon - consumedBudgetEpsilon);
        }
    }

    public boolean isBudgetExhausted() {
        synchronized (lock) {
            return (consumedBudgetEpsilon + epsilonPerQuery) > (totalBudgetEpsilon + 1e-9);
        }
    }

    public void resetBudget() {
        synchronized (lock) {
            consumedBudgetEpsilon = 0.0;
        }
    }

    /**
     * Generates a sample from Laplace(0, b) distribution where scale b = sensitivity / epsilon.
     */
    public double sampleLaplaceNoise(double sensitivity, double epsilon) {
        double safeEps = Math.max(0.01, epsilon);
        double scale = Math.max(0.01, sensitivity) / safeEps;

        // Uniform random sample in (-0.5, 0.5)
        double u = random.nextDouble() - 0.5;
        // Inverse CDF of Laplace distribution: -b * sgn(u) * ln(1 - 2|u|)
        return -scale * Math.signum(u) * Math.log(1.0 - 2.0 * Math.abs(u));
    }

    /**
     * Privatizes an integer casualty count query using calibrated Laplace noise.
     * Enforces privacy budget consumption and non-negative count boundaries.
     *
     * @param rawCount Real aggregate count.
     * @param sensitivity Query sensitivity Δf (typically 1 for single-survivor counting).
     * @return Differentially privatized count, clamped >= 0.
     * @throws IllegalStateException if privacy budget is exhausted.
     */
    public int privatizeCount(int rawCount, double sensitivity) {
        synchronized (lock) {
            if (isBudgetExhausted()) {
                throw new IllegalStateException("Differential privacy budget exhausted! Consumed: "
                        + consumedBudgetEpsilon + ", Total: " + totalBudgetEpsilon);
            }

            consumedBudgetEpsilon += epsilonPerQuery;
            double noise = sampleLaplaceNoise(sensitivity, epsilonPerQuery);
            int noisyCount = (int) Math.round(rawCount + noise);
            return Math.max(0, noisyCount);
        }
    }
}
