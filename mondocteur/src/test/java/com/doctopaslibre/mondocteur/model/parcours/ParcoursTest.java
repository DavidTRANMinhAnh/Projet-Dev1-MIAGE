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

class ParcoursTest {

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

    private Parcours createParcours(String code) {
        return new Parcours(code, createPatient(), createDemande(true),
                LocalDateTime.of(2026, 12, 1, 9, 0));
    }

    private Recommendation createRecommendation(
            Parcours parcours, int rang, String code) {

        Intervalle<LocalDateTime> slot = new Intervalle<>(
                LocalDateTime.of(2026, 12, 21, 9 + rang, 0),
                LocalDateTime.of(2026, 12, 21, 10 + rang, 0));

        return new Recommendation(code, parcours, rang, createSpecialite(),
                createOffre(), slot, Recommendation.Statut.PROPOSED);
    }

    @Test
    void shouldCreateEmptyPathway() {
        Parcours parcours = createParcours("PATH001");

        assertEquals("PATH001", parcours.getCode());
        assertTrue(parcours.isOrdonne());
        assertTrue(parcours.getEtapes().isEmpty());
    }

    @Test
    void shouldAddRecommendation() {
        Parcours parcours = createParcours("PATH001");
        Recommendation step = createRecommendation(parcours, 1, "REC001");

        parcours.ajouterEtape(step);

        assertEquals(1, parcours.getEtapes().size());
        assertSame(step, parcours.getEtapes().get(0));
    }

    @Test
    void shouldRejectDuplicateRank() {
        Parcours parcours = createParcours("PATH001");

        parcours.ajouterEtape(createRecommendation(parcours, 1, "REC001"));

        assertThrows(IllegalArgumentException.class,
                () -> parcours.ajouterEtape(
                        createRecommendation(parcours, 1, "REC002")));
    }

    @Test
    void shouldRejectRecommendationFromAnotherPathway() {
        Parcours first = createParcours("PATH001");
        Parcours second = createParcours("PATH002");

        Recommendation step = createRecommendation(second, 1, "REC001");

        assertThrows(IllegalArgumentException.class,
                () -> first.ajouterEtape(step));
    }

    @Test
    void shouldKeepRecommendationsOrderedByRank() {
        Parcours parcours = createParcours("PATH001");

        Recommendation second = createRecommendation(parcours, 2, "REC002");
        Recommendation first = createRecommendation(parcours, 1, "REC001");

        parcours.ajouterEtape(second);
        parcours.ajouterEtape(first);

        assertEquals(1, parcours.getEtapes().get(0).getRang());
        assertEquals(2, parcours.getEtapes().get(1).getRang());
    }

    @Test
    void shouldReplaceRecommendationAtSameRank() {
        Parcours parcours = createParcours("PATH001");

        Recommendation oldStep = createRecommendation(parcours, 1, "REC001");
        Recommendation newStep = createRecommendation(parcours, 1, "REC002");

        parcours.ajouterEtape(oldStep);
        parcours.remplacerEtape(newStep);

        assertEquals(1, parcours.getEtapes().size());
        assertSame(newStep, parcours.getEtapes().get(0));
    }

    @Test
    void shouldExposeReadOnlySteps() {
        Parcours parcours = createParcours("PATH001");
        Recommendation step = createRecommendation(parcours, 1, "REC001");

        parcours.ajouterEtape(step);

        assertThrows(UnsupportedOperationException.class,
                () -> parcours.getEtapes().add(step));
    }

    @Test
    void shouldRejectReplacementWhenRankNotFound() {
        Parcours parcours = createParcours("PATH001");

        parcours.ajouterEtape(createRecommendation(parcours, 1, "REC001"));
        Recommendation rankTwo = createRecommendation(parcours, 2, "REC002");

        assertThrows(IllegalArgumentException.class,
                () -> parcours.remplacerEtape(rankTwo));
    }

    @Test
    void shouldKeepPatientAndRequestAssociations() {
        ProfilPatient patient = createPatient();
        DemandeParcours demande = createDemande(true);

        Parcours parcours = new Parcours("PATH001", patient, demande,
                LocalDateTime.of(2026, 12, 1, 9, 0));

        assertSame(patient, parcours.getPatient());
        assertSame(demande, parcours.getDemande());
        assertEquals(LocalDateTime.of(2026, 12, 1, 9, 0), parcours.getCreatedAt());
    }

    @Test
    void shouldTakeOrderedInformationFromTheRequest() {
        Parcours ordered = new Parcours("PATH001", createPatient(), createDemande(true),
                LocalDateTime.of(2026, 12, 1, 9, 0));
        Parcours unordered = new Parcours("PATH002", createPatient(), createDemande(false),
                LocalDateTime.of(2026, 12, 1, 9, 0));

        assertTrue(ordered.isOrdonne());
        assertFalse(unordered.isOrdonne());
    }

    @Test
    void shouldRejectMissingPathwayData() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 1, 9, 0);

        assertThrows(IllegalArgumentException.class,
                () -> new Parcours(null, createPatient(), createDemande(true), now));
        assertThrows(IllegalArgumentException.class,
                () -> new Parcours("PATH001", null, createDemande(true), now));
        assertThrows(IllegalArgumentException.class,
                () -> new Parcours("PATH001", createPatient(), null, now));
        assertThrows(IllegalArgumentException.class,
                () -> new Parcours("PATH001", createPatient(), createDemande(true), null));
    }
}
