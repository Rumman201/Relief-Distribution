package com.example.reliefdistribution.data.federated;

import com.example.reliefdistribution.data.spatial.GeoCoordinate;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Version 3.0 Phase 18 Test Suite: Federated Disaster AI & Edge Differential Privacy.
 * Verifies:
 * 1. Decentralized spatial casualty clustering and centroid calculation.
 * 2. Calibrated Laplace noise generation and differential privacy properties.
 * 3. Privacy budget consumption tracking and exhaustion bounds.
 * 4. Non-negative privatized count boundary clamping.
 * 5. Federated Averaging (FedAvg) multi-peer model gradient aggregation.
 * 6. L2-norm gradient clipping defense against model poisoning attacks.
 * 7. Model dimension mismatch validation.
 */
public class Phase18FederatedAiPrivacyTest {

    private DecentralizedCasualtyClusterer clusterer;
    private DifferentialPrivacyEngine privacyEngine;
    private FederatedGradientAggregator aggregator;

    @Before
    public void setUp() {
        clusterer = new DecentralizedCasualtyClusterer(500.0); // 500m cluster radius
        privacyEngine = new DifferentialPrivacyEngine(0.5, 2.0, new Random(42)); // Seeded random for reproducibility
        aggregator = new FederatedGradientAggregator(1.0); // 1.0 L2 norm clipping threshold
    }

    @Test
    public void testDecentralizedCasualtyClusterer_SpatialClustering() {
        long now = System.currentTimeMillis();

        // 3 closely located reports in Dhanmondi (~100m - 200m apart)
        DecentralizedCasualtyClusterer.SurvivorReport r1 = new DecentralizedCasualtyClusterer.SurvivorReport(
                "REP-1", new GeoCoordinate(23.7465, 90.3750), 3, "WATER", now
        );
        DecentralizedCasualtyClusterer.SurvivorReport r2 = new DecentralizedCasualtyClusterer.SurvivorReport(
                "REP-2", new GeoCoordinate(23.7470, 90.3755), 5, "WATER", now
        );
        DecentralizedCasualtyClusterer.SurvivorReport r3 = new DecentralizedCasualtyClusterer.SurvivorReport(
                "REP-3", new GeoCoordinate(23.7460, 90.3745), 2, "MEDICINE", now
        );

        // 1 far away report in Uttara (~15 km away)
        DecentralizedCasualtyClusterer.SurvivorReport r4 = new DecentralizedCasualtyClusterer.SurvivorReport(
                "REP-4", new GeoCoordinate(23.8700, 90.3900), 10, "SHELTER", now
        );

        List<DecentralizedCasualtyClusterer.CasualtyCluster> clusters = clusterer.clusterReports(
                Arrays.asList(r1, r2, r3, r4)
        );

        assertEquals("Should form exactly 2 spatial clusters", 2, clusters.size());

        // First cluster should have 3 reports and 10 total casualties
        DecentralizedCasualtyClusterer.CasualtyCluster closeCluster = clusters.get(0);
        assertEquals(3, closeCluster.getReportCount());
        assertEquals(10, closeCluster.getTotalCasualties());
        assertEquals("WATER", closeCluster.getDominantNeed());
        assertTrue("Centroid should be near 23.7465, 90.3750",
                closeCluster.getCentroid().distanceTo(new GeoCoordinate(23.7465, 90.3750)) < 150.0);

        // Second cluster should have 1 report and 10 casualties
        DecentralizedCasualtyClusterer.CasualtyCluster farCluster = clusters.get(1);
        assertEquals(1, farCluster.getReportCount());
        assertEquals(10, farCluster.getTotalCasualties());
        assertEquals("SHELTER", farCluster.getDominantNeed());
    }

    @Test
    public void testDifferentialPrivacyEngine_LaplaceNoiseProperties() {
        DifferentialPrivacyEngine engine = new DifferentialPrivacyEngine(0.5, 1000.0, new Random(123));

        double sum = 0.0;
        int trials = 1000;
        for (int i = 0; i < trials; i++) {
            sum += engine.sampleLaplaceNoise(1.0, 0.5);
        }
        double mean = sum / trials;

        // Laplace distribution has theoretical mean 0
        assertTrue("Empirical mean should be close to 0 (got: " + mean + ")", Math.abs(mean) < 0.25);
    }

    @Test
    public void testDifferentialPrivacyEngine_BudgetAccounting() {
        // Total budget 2.0, epsilonPerQuery 0.5 -> Exactly 4 queries allowed
        assertEquals(2.0, privacyEngine.getTotalBudgetEpsilon(), 0.001);
        assertEquals(0.0, privacyEngine.getConsumedBudgetEpsilon(), 0.001);
        assertEquals(2.0, privacyEngine.getRemainingBudgetEpsilon(), 0.001);
        assertFalse(privacyEngine.isBudgetExhausted());

        // Query 1
        privacyEngine.privatizeCount(50, 1.0);
        assertEquals(0.5, privacyEngine.getConsumedBudgetEpsilon(), 0.001);

        // Query 2
        privacyEngine.privatizeCount(50, 1.0);
        assertEquals(1.0, privacyEngine.getConsumedBudgetEpsilon(), 0.001);

        // Query 3
        privacyEngine.privatizeCount(50, 1.0);
        assertEquals(1.5, privacyEngine.getConsumedBudgetEpsilon(), 0.001);

        // Query 4 (consumes final 0.5)
        privacyEngine.privatizeCount(50, 1.0);
        assertEquals(2.0, privacyEngine.getConsumedBudgetEpsilon(), 0.001);
        assertTrue("Budget should now be exhausted", privacyEngine.isBudgetExhausted());

        // Query 5 must throw IllegalStateException
        try {
            privacyEngine.privatizeCount(50, 1.0);
            fail("Expected IllegalStateException due to budget exhaustion");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("budget exhausted"));
        }

        // Reset budget
        privacyEngine.resetBudget();
        assertEquals(0.0, privacyEngine.getConsumedBudgetEpsilon(), 0.001);
        assertFalse(privacyEngine.isBudgetExhausted());
    }

    @Test
    public void testDifferentialPrivacyEngine_NonNegativeClamping() {
        // Repeatedly privatize 0 casualties with large noise; must never return negative
        DifferentialPrivacyEngine engine = new DifferentialPrivacyEngine(0.1, 1000.0, new Random(999));
        for (int i = 0; i < 50; i++) {
            int noisy = engine.privatizeCount(0, 1.0);
            assertTrue("Privatized casualty count must be >= 0, was: " + noisy, noisy >= 0);
        }
    }

    @Test
    public void testFederatedGradientAggregator_FedAvgWeights() {
        long now = System.currentTimeMillis();

        // Node A: 100 samples with gradient [0.2, 0.4]
        FederatedGradientAggregator.LocalModelUpdate updateA = new FederatedGradientAggregator.LocalModelUpdate(
                "NODE-A", new double[]{0.2, 0.4}, 100, now
        );

        // Node B: 300 samples with gradient [0.6, 0.8]
        FederatedGradientAggregator.LocalModelUpdate updateB = new FederatedGradientAggregator.LocalModelUpdate(
                "NODE-B", new double[]{0.6, 0.8}, 300, now
        );

        double[] aggregated = aggregator.aggregateUpdates(Arrays.asList(updateA, updateB));
        assertNotNull(aggregated);
        assertEquals(2, aggregated.length);

        // Weighted Average: (0.2 * 100 + 0.6 * 300) / 400 = (20 + 180) / 400 = 0.5
        assertEquals(0.5, aggregated[0], 0.001);
        // (0.4 * 100 + 0.8 * 300) / 400 = (40 + 240) / 400 = 0.7
        assertEquals(0.7, aggregated[1], 0.001);
    }

    @Test
    public void testFederatedGradientAggregator_L2NormClipping() {
        // Vector [3.0, 4.0] has L2 norm = sqrt(9 + 16) = 5.0
        double[] unclipped = new double[]{3.0, 4.0};

        double[] clipped = aggregator.clipGradients(unclipped, 1.0);
        assertEquals(2, clipped.length);

        // Scaling factor should be 1.0 / 5.0 = 0.2 -> [0.6, 0.8]
        assertEquals(0.6, clipped[0], 0.001);
        assertEquals(0.8, clipped[1], 0.001);

        double clippedNorm = Math.sqrt(clipped[0] * clipped[0] + clipped[1] * clipped[1]);
        assertEquals(1.0, clippedNorm, 0.001);
    }

    @Test
    public void testFederatedGradientAggregator_DimensionMismatch() {
        long now = System.currentTimeMillis();
        FederatedGradientAggregator.LocalModelUpdate u1 = new FederatedGradientAggregator.LocalModelUpdate(
                "N1", new double[]{0.1, 0.2}, 10, now
        );
        FederatedGradientAggregator.LocalModelUpdate u2 = new FederatedGradientAggregator.LocalModelUpdate(
                "N2", new double[]{0.1, 0.2, 0.3}, 10, now // dimension 3 vs 2
        );

        try {
            aggregator.aggregateUpdates(Arrays.asList(u1, u2));
            fail("Expected IllegalArgumentException on mismatched dimensions");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("Mismatched gradient dimension"));
        }
    }
}
