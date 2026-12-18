package com.doctopaslibre.mondocteur.model.planification;
/**
 * Capability "has a geographical position".
 * Implemented by classes that share no geographical parent class
 * (for example Disponible and the patient planning profile).
 * getLieu() may return null when the position is unknown.
 */

public interface Locatable {

    Coordonnees getLieu();

    default double distanceVers(Locatable autre) {
        if (autre == null || getLieu() == null || autre.getLieu() == null) {
            throw new IllegalArgumentException("A valid location is required");
        }

        return getLieu().distanceKm(autre.getLieu());
    }
}