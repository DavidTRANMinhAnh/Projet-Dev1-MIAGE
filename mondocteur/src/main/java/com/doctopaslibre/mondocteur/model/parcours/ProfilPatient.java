package com.doctopaslibre.mondocteur.model.parcours;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import com.doctopaslibre.mondocteur.entity.Utilisateur;
import com.doctopaslibre.mondocteur.model.planification.Coordonnees;
import com.doctopaslibre.mondocteur.model.planification.Intervalle;
import com.doctopaslibre.mondocteur.model.planification.Locatable;
import com.doctopaslibre.mondocteur.model.planification.TemporalConstraint;
import com.doctopaslibre.mondocteur.model.planification.Zone;

/**
 * Planning profile of a patient: the team account (Utilisateur, held by reference,
 * never modified) plus what the pathway planning needs and the account does not
 * provide: an optional position, an optional preferred zone, the time constraints
 * declared by the patient and the intervals already occupied by appointments.
 *
 * The position and the zone are optional because the team Utilisateur has no
 * geographical field; the caller that builds the profile decides where they come from.
 */
public class ProfilPatient implements Locatable {

    private final Utilisateur utilisateur;
    private final Coordonnees position;
    private final Zone zonePreferee;
    private final List<TemporalConstraint> disponibilites = new ArrayList<>();
    private final List<Intervalle<LocalDateTime>> occupations = new ArrayList<>();

    /** position and zonePreferee may be null; utilisateur is required. */
    public ProfilPatient(Utilisateur utilisateur, Coordonnees position, Zone zonePreferee) {
        if (utilisateur == null) {
            throw new IllegalArgumentException("utilisateur is required");
        }
        this.utilisateur = utilisateur;
        this.position = position;
        this.zonePreferee = zonePreferee;
    }

    /** Adds a declared availability (weekly rule or concrete window). */
    public void ajouterDisponibilite(TemporalConstraint disponibilite) {
        if (disponibilite == null) {
            throw new IllegalArgumentException("disponibilite is required");
        }
        disponibilites.add(disponibilite);
    }

    /** Adds the interval of an existing appointment of the patient. */
    public void ajouterOccupation(Intervalle<LocalDateTime> occupation) {
        if (occupation == null) {
            throw new IllegalArgumentException("occupation is required");
        }
        occupations.add(occupation);
    }

    /**
     * True if at least one declared availability accepts the slot.
     * A patient without any declared availability is never available.
     */
    public boolean estDisponible(Intervalle<LocalDateTime> creneau) {
        if (creneau == null) {
            throw new IllegalArgumentException("creneau is required");
        }
        for (TemporalConstraint disponibilite : disponibilites) {
            if (disponibilite.admet(creneau)) {
                return true;
            }
        }
        return false;
    }

    /** True if the slot overlaps an existing appointment of the patient. */
    public boolean estOccupe(Intervalle<LocalDateTime> creneau) {
        if (creneau == null) {
            throw new IllegalArgumentException("creneau is required");
        }
        for (Intervalle<LocalDateTime> occupation : occupations) {
            if (occupation.chevauche(creneau)) {
                return true;
            }
        }
        return false;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    /** Home position, or null when unknown. */
    @Override
    public Coordonnees getLieu() {
        return position;
    }

    /** Empty when the patient has no preferred zone: no geographical filtering. */
    public Optional<Zone> getZonePreferee() {
        return Optional.ofNullable(zonePreferee);
    }

    public List<TemporalConstraint> getDisponibilites() {
        return Collections.unmodifiableList(disponibilites);
    }
}
