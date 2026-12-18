package com.doctopaslibre.mondocteur.model.planification;

/**
 * Immutable GPS point used for planning calculations (Haversine distance).
 * Renamed from Lieu to avoid confusion with the team entity Lieu, which stores
 * the address of a place; this class is a computed value object, not an entity.
 * double is enough for coordinates (BigDecimal is reserved for money).
 */

public final class Coordonnees {

    private static final double EARTH_RADIUS_KM = 6371.0;

    private final double latitude;
    private final double longitude;

    public Coordonnees(double latitude, double longitude) {
        if (!Double.isFinite(latitude) || latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("Invalid latitude");
        }
        if (!Double.isFinite(longitude) || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Invalid longitude");
        }

        this.latitude = latitude;
        this.longitude = longitude;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public double distanceKm(Coordonnees autre) {
        if (autre == null) {
            throw new IllegalArgumentException("autre is required");
        }

        double lat1 = Math.toRadians(latitude);
        double lat2 = Math.toRadians(autre.latitude);
        double deltaLat = lat2 - lat1;
        double deltaLon = Math.toRadians(autre.longitude - longitude);

        double a = Math.pow(Math.sin(deltaLat / 2), 2)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.pow(Math.sin(deltaLon / 2), 2);

        a = Math.max(0.0, Math.min(1.0, a));

        return EARTH_RADIUS_KM * 2
                * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
