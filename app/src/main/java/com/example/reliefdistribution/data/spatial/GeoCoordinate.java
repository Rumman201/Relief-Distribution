package com.example.reliefdistribution.data.spatial;

import androidx.annotation.NonNull;

import java.util.Objects;

/**
 * Version 2.0 Precision Geographic Coordinate.
 * Encapsulates latitude and longitude with Haversine spherical distance and azimuth bearing calculations.
 */
public final class GeoCoordinate {

    private static final double EARTH_RADIUS_METERS = 6371000.0;

    private final double latitude;
    private final double longitude;
    private final double altitudeMeters;

    public GeoCoordinate(double latitude, double longitude) {
        this(latitude, longitude, 0.0);
    }

    public GeoCoordinate(double latitude, double longitude, double altitudeMeters) {
        if (latitude < -90.0 || latitude > 90.0) {
            throw new IllegalArgumentException("Latitude out of range [-90, 90]: " + latitude);
        }
        if (longitude < -180.0 || longitude > 180.0) {
            throw new IllegalArgumentException("Longitude out of range [-180, 180]: " + longitude);
        }
        this.latitude = latitude;
        this.longitude = longitude;
        this.altitudeMeters = altitudeMeters;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public double getAltitudeMeters() {
        return altitudeMeters;
    }

    /**
     * Computes great-circle ground distance in meters to another coordinate using the Haversine formula.
     */
    public double distanceTo(@NonNull GeoCoordinate other) {
        double dLat = Math.toRadians(other.latitude - this.latitude);
        double dLon = Math.toRadians(other.longitude - this.longitude);

        double lat1 = Math.toRadians(this.latitude);
        double lat2 = Math.toRadians(other.latitude);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.sin(dLon / 2) * Math.sin(dLon / 2) * Math.cos(lat1) * Math.cos(lat2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_METERS * c;
    }

    /**
     * Calculates the initial azimuth bearing in degrees [0, 360) from this coordinate to the destination.
     */
    public double initialBearingTo(@NonNull GeoCoordinate other) {
        double lat1 = Math.toRadians(this.latitude);
        double lat2 = Math.toRadians(other.latitude);
        double dLon = Math.toRadians(other.longitude - this.longitude);

        double y = Math.sin(dLon) * Math.cos(lat2);
        double x = Math.cos(lat1) * Math.sin(lat2) -
                Math.sin(lat1) * Math.cos(lat2) * Math.cos(dLon);

        double initialBearing = Math.toDegrees(Math.atan2(y, x));
        return (initialBearing + 360.0) % 360.0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        GeoCoordinate that = (GeoCoordinate) o;
        return Double.compare(that.latitude, latitude) == 0 &&
                Double.compare(that.longitude, longitude) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(latitude, longitude);
    }

    @NonNull
    @Override
    public String toString() {
        return "GeoCoordinate(" + latitude + ", " + longitude + ")";
    }
}
