package com.doctopaslibre.mondocteur.model.parcours;

import java.time.LocalDateTime;

import com.doctopaslibre.mondocteur.entity.Specialite;
import com.doctopaslibre.mondocteur.model.planification.Intervalle;

/**
 * One proposed step of a Parcours: a specialty, the practitioner offer and the time slot
 * chosen for it. It exists before any real appointment (it is not the team entity
 * Recomendation, which belongs to the appointment lifecycle) and is immutable:
 * a step is replaced, never modified.
 */
public class Recommendation {

    public enum Statut {
        PROPOSED, CONFIRMED, REJECTED
    }

    private final String code;
    private final Parcours parcours;
    private final int rang;
    private final Specialite specialite;
    private final OffrePraticien offre;
    private final Intervalle<LocalDateTime> creneau;
    private final Statut statut;

    public Recommendation(
            String code,
            Parcours parcours,
            int rang,
            Specialite specialite,
            OffrePraticien offre,
            Intervalle<LocalDateTime> creneau,
            Statut statut) {

        if (code == null || parcours == null || rang < 1
                || specialite == null || offre == null
                || creneau == null || statut == null) {
            throw new IllegalArgumentException(
                    "Recommendation data is required");
        }

        this.code = code;
        this.parcours = parcours;
        this.rang = rang;
        this.specialite = specialite;
        this.offre = offre;
        this.creneau = creneau;
        this.statut = statut;
    }

    public String getCode() {
        return code;
    }

    public Parcours getParcours() {
        return parcours;
    }

    public int getRang() {
        return rang;
    }

    public Specialite getSpecialite() {
        return specialite;
    }

    public OffrePraticien getOffre() {
        return offre;
    }

    public Intervalle<LocalDateTime> getCreneau() {
        return creneau;
    }

    public Statut getStatut() {
        return statut;
    }
}
