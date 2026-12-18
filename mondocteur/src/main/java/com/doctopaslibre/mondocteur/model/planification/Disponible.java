package com.doctopaslibre.mondocteur.model.planification;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Concrete availability window of a practitioner for one specialty.
 * Planning counterpart of the team entity Disponibilite once it is expanded
 * to a concrete date. The owner holds the list; this class does not point back.
 *
 * The optional location (Coordonnees) is the place where the practitioner
 * receives patients during this window. It may be null when unknown:
 * getLieu() then returns null and distance or zone calculations
 * (Locatable.distanceVers, Zone.contient) throw an explicit
 * IllegalArgumentException instead of a NullPointerException.
 */
public class Disponible implements TemporalConstraint, Locatable {

    private final Intervalle<LocalDateTime> plage;
    private final Coordonnees lieu;

    /** Availability without a known location. */
    public Disponible(Intervalle<LocalDateTime> plage) {
        this(plage, null);
    }

    /** Availability at a given location (lieu may be null). */
    public Disponible(Intervalle<LocalDateTime> plage, Coordonnees lieu) {
        this.plage = plage;
        this.lieu = lieu;
    }

    public Intervalle<LocalDateTime> getPlage() { return plage; }

    /** Returns the location of this availability, or null if unknown. */
    @Override
    public Coordonnees getLieu() { return lieu; }

    @Override
    public boolean admet(Intervalle<LocalDateTime> creneau) {
        if (creneau == null) {
            throw new IllegalArgumentException("A valid time slot is required");
        }
        return plage.contient(creneau);
    }

    public List<Intervalle<LocalDateTime>> getCreneaux(Duration dureeCreneau) {
        if (dureeCreneau == null || dureeCreneau.isZero() || dureeCreneau.isNegative()) {
            throw new IllegalArgumentException("A positive duration is required");
        }

        List<Intervalle<LocalDateTime>> creneaux = new ArrayList<>();
        LocalDateTime debut = plage.getDebut();
        LocalDateTime fin = plage.getFin();

        while (!debut.plus(dureeCreneau).isAfter(fin)) {
            LocalDateTime prochain = debut.plus(dureeCreneau);
            creneaux.add(new Intervalle<>(debut, prochain));
            debut = prochain;
        }
        return creneaux;
    }
}
