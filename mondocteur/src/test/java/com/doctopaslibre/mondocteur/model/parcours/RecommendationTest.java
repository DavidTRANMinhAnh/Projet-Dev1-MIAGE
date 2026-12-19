package com.doctopaslibre.mondocteur.model.parcours;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.doctopaslibre.mondocteur.entity.Pratique;
import com.doctopaslibre.mondocteur.entity.PratiqueId;
import com.doctopaslibre.mondocteur.entity.Specialite;
import com.doctopaslibre.mondocteur.entity.Patient;
import com.doctopaslibre.mondocteur.entity.Utilisateur;
import com.doctopaslibre.mondocteur.model.planification.Coordonnees;
import com.doctopaslibre.mondocteur.model.planification.Intervalle;

class RecommendationTest {

    private ProfilPatient createPatient() {
        Utilisateur utilisateur = new Patient();
        utilisateur.setId(1);
        return new ProfilPatient(utilisateur, new Coordonnees(43.6045, 1.4440), null);
    }

    private DemandeParcours createDemande(boolean ordonne) {
        Specialite specialite = new Specialite();
        specialite.setId(1);
        return new DemandeParcours(List.of(specialite), ordonne);
    }

    private OffrePraticien createOffre() {
        PratiqueId id = new PratiqueId();
        id.setCode(7);
        id.setCodespe(1);
        Pratique pratique = new Pratique();
        pratique.setId(id);
        return new OffrePraticien(pratique, true, Duration.ofHours(1));
    }

    private Specialite createSpecialite() {
        Specialite specialite = new Specialite();
        specialite.setId(1);
        return specialite;
    }

    private Parcours parcours() {
        return new Parcours("PATH001", createPatient(), createDemande(true),
                LocalDateTime.of(2026, 12, 1, 9, 0));
    }

    private Intervalle<LocalDateTime> slot() {
        return new Intervalle<>(
                LocalDateTime.of(2026, 12, 21, 9, 0),
                LocalDateTime.of(2026, 12, 21, 10, 0));
    }

    @Test
    void shouldCreateRecommendationWithCorrectData() {
        Parcours parcours = parcours();
        Specialite specialite = createSpecialite();
        OffrePraticien offre = createOffre();
        Intervalle<LocalDateTime> slot = slot();

        Recommendation recommendation = new Recommendation(
                "REC001", parcours, 1, specialite, offre, slot,
                Recommendation.Statut.PROPOSED);

        assertEquals("REC001", recommendation.getCode());
        assertSame(parcours, recommendation.getParcours());
        assertEquals(1, recommendation.getRang());
        assertSame(specialite, recommendation.getSpecialite());
        assertSame(offre, recommendation.getOffre());
        assertSame(slot, recommendation.getCreneau());
        assertEquals(Recommendation.Statut.PROPOSED,
                recommendation.getStatut());
    }

    @Test
    void shouldRejectNullRequiredData() {
        Parcours parcours = parcours();
        Specialite specialite = createSpecialite();
        OffrePraticien offre = createOffre();
        Intervalle<LocalDateTime> slot = slot();

        assertThrows(IllegalArgumentException.class,
                () -> new Recommendation(null, parcours, 1,
                        specialite, offre, slot,
                        Recommendation.Statut.PROPOSED));
        assertThrows(IllegalArgumentException.class,
                () -> new Recommendation("REC001", null, 1,
                        specialite, offre, slot,
                        Recommendation.Statut.PROPOSED));
        assertThrows(IllegalArgumentException.class,
                () -> new Recommendation("REC001", parcours, 1,
                        null, offre, slot,
                        Recommendation.Statut.PROPOSED));
        assertThrows(IllegalArgumentException.class,
                () -> new Recommendation("REC001", parcours, 1,
                        specialite, null, slot,
                        Recommendation.Statut.PROPOSED));
        assertThrows(IllegalArgumentException.class,
                () -> new Recommendation("REC001", parcours, 1,
                        specialite, offre, null,
                        Recommendation.Statut.PROPOSED));
        assertThrows(IllegalArgumentException.class,
                () -> new Recommendation("REC001", parcours, 1,
                        specialite, offre, slot, null));
    }

    @Test
    void shouldRejectInvalidRank() {
        Parcours parcours = parcours();
        Specialite specialite = createSpecialite();
        OffrePraticien offre = createOffre();
        Intervalle<LocalDateTime> slot = slot();

        assertThrows(IllegalArgumentException.class,
                () -> new Recommendation("REC001", parcours, 0,
                        specialite, offre, slot,
                        Recommendation.Statut.PROPOSED));
    }

    @Test
    void shouldAcceptEveryRecommendationState() {
        Parcours parcours = parcours();

        for (Recommendation.Statut statut : Recommendation.Statut.values()) {
            Recommendation recommendation = new Recommendation(
                    "REC001", parcours, 1, createSpecialite(), createOffre(), slot(), statut);

            assertEquals(statut, recommendation.getStatut());
        }
    }
}
