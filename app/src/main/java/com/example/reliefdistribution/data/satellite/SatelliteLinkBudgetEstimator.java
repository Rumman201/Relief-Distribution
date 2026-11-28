package com.example.reliefdistribution.data.satellite;

/**
 * Version 3.0 Satellite Link Budget & Uplink Feasibility Estimator.
 * Computes Free Space Path Loss (FSPL) and RF link margin for direct-to-cell (NTN)
 * and satellite terminals communicating with Low Earth Orbit (LEO) constellations.
 */
public final class SatelliteLinkBudgetEstimator {

    private static final double EARTH_RADIUS_METERS = 6371000.0;
    private static final double DEFAULT_LEO_ALTITUDE_METERS = 550000.0; // 550 km
    private static final double CARRIER_FREQ_HZ = 1.6265e9; // 1.6265 GHz L-Band
    private static final double SPEED_OF_LIGHT = 299792458.0;

    private static final double DEFAULT_PHONE_TX_POWER_DBM = 23.0; // 200 mW (+23 dBm)
    private static final double DEFAULT_HANDSET_ANTENNA_GAIN_DBI = 0.0;
    private static final double DEFAULT_SATELLITE_RX_GAIN_DBI = 30.0; // High-gain phased array
    private static final double SATELLITE_RX_SENSITIVITY_DBM = -118.0; // LoRa / 3GPP NTN threshold

    private final double leoAltitudeMeters;
    private final double minimumElevationAngleDegrees;

    public SatelliteLinkBudgetEstimator() {
        this(DEFAULT_LEO_ALTITUDE_METERS, 15.0);
    }

    public SatelliteLinkBudgetEstimator(double leoAltitudeMeters, double minimumElevationAngleDegrees) {
        this.leoAltitudeMeters = Math.max(200000.0, leoAltitudeMeters);
        this.minimumElevationAngleDegrees = Math.max(5.0, minimumElevationAngleDegrees);
    }

    public double getMinimumElevationAngleDegrees() {
        return minimumElevationAngleDegrees;
    }

    /**
     * Calculates slant ground-to-satellite distance in meters as a function of orbital elevation angle.
     */
    public double calculateSlantDistanceMeters(double elevationAngleDegrees) {
        double elevRad = Math.toRadians(Math.max(0.0, Math.min(90.0, elevationAngleDegrees)));
        double re = EARTH_RADIUS_METERS;
        double h = leoAltitudeMeters;

        double sinElev = Math.sin(elevRad);
        return Math.sqrt(re * re * sinElev * sinElev + 2.0 * re * h + h * h) - (re * sinElev);
    }

    /**
     * Computes Free Space Path Loss (FSPL) in decibels.
     */
    public double calculateFreeSpacePathLossDb(double slantDistanceMeters) {
        double d = Math.max(1000.0, slantDistanceMeters);
        // FSPL = 20 * log10(d) + 20 * log10(f) + 20 * log10(4 * pi / c)
        double lambda = SPEED_OF_LIGHT / CARRIER_FREQ_HZ;
        return 20.0 * Math.log10(d) + 20.0 * Math.log10(4.0 * Math.PI / lambda);
    }

    /**
     * Calculates RF link margin in decibels.
     * Margin = P_tx + G_tx + G_rx - FSPL - L_atm - S_rx
     */
    public double calculateLinkMarginDb(double elevationAngleDegrees, double atmosphericLossDb) {
        double slantDist = calculateSlantDistanceMeters(elevationAngleDegrees);
        double fspl = calculateFreeSpacePathLossDb(slantDist);

        double receivedPowerDbm = DEFAULT_PHONE_TX_POWER_DBM + DEFAULT_HANDSET_ANTENNA_GAIN_DBI
                + DEFAULT_SATELLITE_RX_GAIN_DBI - fspl - Math.max(0.5, atmosphericLossDb);

        return receivedPowerDbm - SATELLITE_RX_SENSITIVITY_DBM;
    }

    /**
     * Evaluates whether a direct satellite packet transmission is feasible.
     * Requires elevation >= minimumElevationAngleDegrees and link margin >= +3.0 dB.
     */
    public boolean isUplinkFeasible(double elevationAngleDegrees, double atmosphericLossDb) {
        if (elevationAngleDegrees < minimumElevationAngleDegrees) {
            return false;
        }
        double margin = calculateLinkMarginDb(elevationAngleDegrees, atmosphericLossDb);
        return margin >= 3.0; // 3 dB safety margin
    }
}
