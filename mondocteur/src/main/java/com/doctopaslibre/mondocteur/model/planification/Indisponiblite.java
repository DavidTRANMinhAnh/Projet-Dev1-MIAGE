package com.doctopaslibre.mondocteur.model.planification;

import java.time.LocalDateTime;

/**
 * Period during which a practitioner cannot be booked.
 * Planning counterpart of the team entity Indisponibilite.
 * Opposite semantics of Disponible, hence NOT a subclass of it.
 */
public class Indisponiblite implements TemporalConstraint {

    private final Intervalle<LocalDateTime> periode;

    public Indisponiblite(Intervalle<LocalDateTime> periode) {
        this.periode = periode;
    }

    public Intervalle<LocalDateTime> getPeriode() { return periode; }

    @Override
    public boolean admet(Intervalle<LocalDateTime> creneau) {
        if (creneau == null) {
            throw new IllegalArgumentException("A valid time slot is required");
        }
        return !periode.chevauche(creneau);
    }
}
