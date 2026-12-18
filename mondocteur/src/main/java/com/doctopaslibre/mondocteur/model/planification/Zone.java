package com.doctopaslibre.mondocteur.model.planification;

/**
 * Centre + radius in km.
 * An absent zone is represented by a null Zone / Optional<Zone>.
 */

public final class Zone {

    private final Coordonnees centre;
    private final int rayonKm;

    public Zone(Coordonnees centre, int rayonKm) {
        if (centre == null) {
            throw new IllegalArgumentException("centre is required");
        }
        if (rayonKm <= 0) {
            throw new IllegalArgumentException("rayonKm must be positive");
        }

        this.centre = centre;
        this.rayonKm = rayonKm;
    }

    public Coordonnees getCentre() {
        return centre;
    }

    public int getRayonKm() {
        return rayonKm;
    }

    public boolean contient(Locatable cible) {
        if (cible == null || cible.getLieu() == null) {
            throw new IllegalArgumentException("A valid location is required");
        }

        return centre.distanceKm(cible.getLieu()) <= rayonKm;
    }
}
