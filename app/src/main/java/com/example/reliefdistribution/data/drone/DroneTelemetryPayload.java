package com.example.reliefdistribution.data.drone;

import androidx.annotation.NonNull;

import com.example.reliefdistribution.data.spatial.GeoCoordinate;

import java.util.Objects;

/**
 * Version 3.0 Precision Drone Aerial Telemetry Payload.
 * Encapsulates live 3D positional telemetry, flight dynamics, and payload metrics
 * for autonomous uncrewed aerial relief delivery drones (UAVs).
 */
public final class DroneTelemetryPayload {

    public enum FlightMode {
        IDLE_ON_PAD,
        TAKEOFF,
        EN_ROUTE_DELIVERY,
        HOVER_PAYLOAD_DROP,
        RETURN_TO_HOME,
        EMERGENCY_LAND_NOW
    }

    private final String droneId;
    private final String modelType;
    private final GeoCoordinate position;
    private final double altitudeAglMeters; // Altitude Above Ground Level
    private final double groundSpeedMps;
    private final int batteryPercent;
    private final double payloadKg;
    private final double headingDegrees;
    private final FlightMode flightMode;
    private final long timestamp;

    public DroneTelemetryPayload(@NonNull String droneId,
                                 @NonNull String modelType,
                                 @NonNull GeoCoordinate position,
                                 double altitudeAglMeters,
                                 double groundSpeedMps,
                                 int batteryPercent,
                                 double payloadKg,
                                 double headingDegrees,
                                 @NonNull FlightMode flightMode,
                                 long timestamp) {
        this.droneId = Objects.requireNonNull(droneId, "droneId cannot be null");
        this.modelType = Objects.requireNonNull(modelType, "modelType cannot be null");
        this.position = Objects.requireNonNull(position, "position cannot be null");
        this.altitudeAglMeters = Math.max(0.0, altitudeAglMeters);
        this.groundSpeedMps = Math.max(0.0, groundSpeedMps);
        this.batteryPercent = Math.max(0, Math.min(100, batteryPercent));
        this.payloadKg = Math.max(0.0, payloadKg);
        this.headingDegrees = (headingDegrees % 360.0 + 360.0) % 360.0;
        this.flightMode = Objects.requireNonNull(flightMode, "flightMode cannot be null");
        this.timestamp = timestamp;
    }

    @NonNull
    public String getDroneId() {
        return droneId;
    }

    @NonNull
    public String getModelType() {
        return modelType;
    }

    @NonNull
    public GeoCoordinate getPosition() {
        return position;
    }

    public double getAltitudeAglMeters() {
        return altitudeAglMeters;
    }

    public double getGroundSpeedMps() {
        return groundSpeedMps;
    }

    public int getBatteryPercent() {
        return batteryPercent;
    }

    public double getPayloadKg() {
        return payloadKg;
    }

    public double getHeadingDegrees() {
        return headingDegrees;
    }

    @NonNull
    public FlightMode getFlightMode() {
        return flightMode;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public boolean isLowBattery() {
        return batteryPercent < 20;
    }

    public boolean isCriticalBattery() {
        return batteryPercent < 10;
    }

    /**
     * Compact delimiter-separated wire serialization for satellite/mesh telemetry uplink.
     */
    @NonNull
    public String serializeToWireFormat() {
        return String.format(java.util.Locale.US,
                "UAV_V3|%s|%s|%.6f|%.6f|%.1f|%.1f|%d|%.2f|%.1f|%s|%d",
                droneId, modelType, position.getLatitude(), position.getLongitude(),
                altitudeAglMeters, groundSpeedMps, batteryPercent, payloadKg,
                headingDegrees, flightMode.name(), timestamp);
    }

    /**
     * Deserializes compact wire format string into DroneTelemetryPayload.
     */
    @NonNull
    public static DroneTelemetryPayload deserializeFromWireFormat(@NonNull String wire) {
        Objects.requireNonNull(wire, "wire cannot be null");
        String[] parts = wire.split("\\|");
        if (parts.length < 12 || !parts[0].equals("UAV_V3")) {
            throw new IllegalArgumentException("Invalid UAV telemetry wire format: " + wire);
        }

        String droneId = parts[1];
        String modelType = parts[2];
        double lat = Double.parseDouble(parts[3]);
        double lon = Double.parseDouble(parts[4]);
        double alt = Double.parseDouble(parts[5]);
        double speed = Double.parseDouble(parts[6]);
        int battery = Integer.parseInt(parts[7]);
        double payload = Double.parseDouble(parts[8]);
        double heading = Double.parseDouble(parts[9]);
        FlightMode mode = FlightMode.valueOf(parts[10]);
        long ts = Long.parseLong(parts[11]);

        return new DroneTelemetryPayload(droneId, modelType, new GeoCoordinate(lat, lon),
                alt, speed, battery, payload, heading, mode, ts);
    }
}
