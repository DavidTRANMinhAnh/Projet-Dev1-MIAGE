package com.doctopaslibre.mondocteur.service.parcours;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.doctopaslibre.mondocteur.model.parcours.Parcours;

/**
 * Outcome of ParcoursService.proposerParcours. The pathway is present only when the
 * status is PROPOSE. Ratings are information for the patient; they never changed the
 * ranking (H3 ranking is unchanged).
 */
public class PropositionParcours {

    public enum Statut {
        /** A complete pathway of PROPOSED recommendations was built. */
        PROPOSE,
        /** The patient does not have the Sante+ subscription (or it is unknown). */
        NON_SANTE_PLUS,
        /** The request is unordered: unordered planning is not implemented. */
        NON_ORDONNE_NON_SUPPORTE,
        /** No complete pathway could be built. */
        AUCUN_PARCOURS,
        /** The capacity service failed during the search: no slot could be checked. */
        CAPACITE_INDISPONIBLE
    }

    private final Statut statut;
    private final Parcours parcours;
    private final boolean capaciteVerifiee;
    private final Map<Integer, Double> notes;

    PropositionParcours(Statut statut, Parcours parcours, boolean capaciteVerifiee,
                        Map<Integer, Double> notes) {
        this.statut = statut;
        this.parcours = parcours;
        this.capaciteVerifiee = capaciteVerifiee;
        this.notes = new HashMap<>(notes);
    }

    public Statut getStatut() {
        return statut;
    }

    public Optional<Parcours> getParcours() {
        return Optional.ofNullable(parcours);
    }

    /**
     * True when a capacity service was connected and used during the search; false means
     * the planner used its default rule (an existing appointment blocks the slot).
     */
    public boolean isCapaciteVerifiee() {
        return capaciteVerifiee;
    }

    /** Average rating of the practitioner of the step; empty if unrated or unavailable (never 0 by default). */
    public Optional<Double> getNoteMoyenne(int rang) {
        return Optional.ofNullable(notes.get(rang));
    }
}
