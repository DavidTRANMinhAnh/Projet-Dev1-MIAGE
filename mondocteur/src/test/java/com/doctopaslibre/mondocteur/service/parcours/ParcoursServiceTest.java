package com.doctopaslibre.mondocteur.service.parcours;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.doctopaslibre.mondocteur.entity.Pratique;
import com.doctopaslibre.mondocteur.entity.PratiqueId;
import com.doctopaslibre.mondocteur.entity.Specialite;
import com.doctopaslibre.mondocteur.entity.Patient;
import com.doctopaslibre.mondocteur.entity.Utilisateur;
import com.doctopaslibre.mondocteur.model.parcours.DemandeParcours;
import com.doctopaslibre.mondocteur.model.parcours.OffrePraticien;
import com.doctopaslibre.mondocteur.model.parcours.Parcours;
import com.doctopaslibre.mondocteur.model.parcours.ProfilPatient;
import com.doctopaslibre.mondocteur.model.parcours.Recommendation;
import com.doctopaslibre.mondocteur.model.planification.Coordonnees;
import com.doctopaslibre.mondocteur.model.planification.Disponible;
import com.doctopaslibre.mondocteur.model.planification.DisponiblePatient;
import com.doctopaslibre.mondocteur.model.planification.Intervalle;
import com.doctopaslibre.mondocteur.model.planification.Zone;

/**
 * H5 tests. ParcoursDonneesService is mocked (it has its own H4 tests); the planner is the
 * real H3 class. No real capacity, rating or booking implementation exists in the team
 * code, so those three contracts are tested at the boundary with mocks only.
 */
class ParcoursServiceTest {

    // 2026-12-21 is a Monday; the clock is fixed at 08:00 that day.
    private static final LocalDate LUNDI = LocalDate.of(2026, 12, 21);
    private static final Coordonnees TOULOUSE = new Coordonnees(43.6045, 1.4440);
    private static final int PATIENT = 1;

    private final Clock clock = Clock.fixed(Instant.parse("2026-12-21T08:00:00Z"), ZoneId.of("UTC"));

    private ParcoursDonneesService donnees;
    private CapaciteRendezVous capacite;
    private EvaluationPraticien evaluation;
    private PriseRendezVous reservation;
    private ParcoursService service;

    private Specialite cardio;
    private Specialite chirurgie;
    private ProfilPatient profil;

    @BeforeEach
    void setUp() {
        donnees = mock(ParcoursDonneesService.class);
        capacite = mock(CapaciteRendezVous.class);
        evaluation = mock(EvaluationPraticien.class);
        reservation = mock(PriseRendezVous.class);
        service = new ParcoursService(donnees, clock, Optional.of(capacite),
                Optional.of(evaluation), Optional.of(reservation));

        cardio = specialite(1);
        chirurgie = specialite(2);
        profil = patient("SANTE_PLUS", TOULOUSE);
        when(donnees.construireProfilPatient(eq(PATIENT), any(), any())).thenReturn(profil);
        when(donnees.construireDemande(List.of(1), true)).thenReturn(demande(true, cardio));
        when(donnees.construireDemande(List.of(1, 2), true)).thenReturn(demande(true, cardio, chirurgie));
        when(capacite.estCreneauDisponible(any(), any(), any())).thenReturn(true);
    }

    // ---------------------------------------------------------------- fixtures

    private static Specialite specialite(int id) {
        Specialite s = new Specialite();
        s.setId(id);
        return s;
    }

    private static ProfilPatient patient(String abonnement, Coordonnees position) {
        Patient u = new Patient();
        u.setId(PATIENT);
        u.setAbonement(abonnement);
        ProfilPatient p = new ProfilPatient(u, position, null);
        p.ajouterDisponibilite(new DisponiblePatient(DayOfWeek.MONDAY,
                new Intervalle<>(LocalTime.of(9, 0), LocalTime.of(12, 0))));
        return p;
    }

    private static DemandeParcours demande(boolean ordonne, Specialite... specialites) {
        return new DemandeParcours(List.of(specialites), ordonne);
    }

    private OffrePraticien offre(int medecinId, int specialiteId) {
        PratiqueId id = new PratiqueId();
        id.setCode(medecinId);
        id.setCodespe(specialiteId);
        Pratique pratique = new Pratique();
        pratique.setId(id);
        OffrePraticien offre = new OffrePraticien(pratique, true, Duration.ofHours(1));
        offre.ajouterDisponible(new Disponible(new Intervalle<>(
                LUNDI.atTime(9, 0), LUNDI.atTime(12, 0)), TOULOUSE));
        return offre;
    }

    private void offresDisponibles(OffrePraticien... offres) {
        when(donnees.chargerOffres(any(), any(), any())).thenReturn(List.of(offres));
    }

    // Intervalle has no equals(): match a slot by its start hour on the test Monday.
    private static Intervalle<LocalDateTime> commencantA(int heure) {
        return argThat(c -> c != null && c.getDebut().equals(LUNDI.atTime(heure, 0)));
    }

    private PrescriptionParcours ordonnance(boolean ordonne, Integer... ids) {
        return new PrescriptionParcours(List.of(ids), ordonne);
    }

    private PropositionParcours proposer(Integer... ids) {
        return service.proposerParcours(PATIENT, ordonnance(true, ids), TOULOUSE, null);
    }

    private ParcoursService sans(Optional<CapaciteRendezVous> cap, Optional<EvaluationPraticien> eval,
                                 Optional<PriseRendezVous> res) {
        return new ParcoursService(donnees, clock, cap, eval, res);
    }

    // ------------------------------------------------------- A. Sante+ eligibility

    @Test
    void shouldProposeAPathwayToASantePlusPatient() {
        offresDisponibles(offre(10, 1));

        PropositionParcours proposition = proposer(1);

        assertEquals(PropositionParcours.Statut.PROPOSE, proposition.getStatut());
        assertTrue(proposition.getParcours().isPresent());
    }

    @Test
    void shouldRefusePatientWithoutSantePlus() {
        profil = patient("GRATUIT", TOULOUSE);
        when(donnees.construireProfilPatient(eq(PATIENT), any(), any())).thenReturn(profil);

        PropositionParcours proposition = proposer(1);

        assertEquals(PropositionParcours.Statut.NON_SANTE_PLUS, proposition.getStatut());
        assertTrue(proposition.getParcours().isEmpty());
        verify(donnees, never()).chargerOffres(any(), any(), any());
        verify(donnees, never()).construireDemande(any(), anyBoolean());
    }

    @Test
    void shouldNotTreatMissingSubscriptionAsEligible() {
        profil = patient(null, TOULOUSE);
        when(donnees.construireProfilPatient(eq(PATIENT), any(), any())).thenReturn(profil);

        assertEquals(PropositionParcours.Statut.NON_SANTE_PLUS, proposer(1).getStatut());
    }

    @Test
    void shouldRequireTheExactSubscriptionName() {
        profil = patient("sante_plus", TOULOUSE);
        when(donnees.construireProfilPatient(eq(PATIENT), any(), any())).thenReturn(profil);

        assertEquals(PropositionParcours.Statut.NON_SANTE_PLUS, proposer(1).getStatut());
    }

    @Test
    void shouldRejectUnknownPatient() {
        when(donnees.construireProfilPatient(eq(99), any(), any()))
                .thenThrow(new IllegalArgumentException("Unknown user id"));

        assertThrows(IllegalArgumentException.class,
                () -> service.proposerParcours(99, ordonnance(true, 1), null, null));
        assertThrows(IllegalArgumentException.class,
                () -> service.proposerParcours(null, ordonnance(true, 1), null, null));
    }

    // ------------------------------------------------------- B. prescription input

    @Test
    void shouldPassTheOrderedPrescriptionToTheDataAdapter() {
        offresDisponibles(offre(10, 1), offre(20, 2));

        proposer(1, 2);

        verify(donnees).construireDemande(List.of(1, 2), true);
    }

    @Test
    void shouldRejectMissingOrEmptyPrescription() {
        assertThrows(IllegalArgumentException.class,
                () -> service.proposerParcours(PATIENT, null, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> service.proposerParcours(PATIENT, ordonnance(true), null, null));
        assertThrows(IllegalArgumentException.class, () -> new PrescriptionParcours(null, true));
    }

    @Test
    void shouldRejectUnknownSpecialty() {
        when(donnees.construireDemande(List.of(99), true))
                .thenThrow(new IllegalArgumentException("Unknown specialty id"));

        assertThrows(IllegalArgumentException.class, () -> proposer(99));
    }

    @Test
    void shouldReportUnorderedRequestAsNotSupported() {
        when(donnees.construireDemande(List.of(1, 2), false)).thenReturn(demande(false, cardio, chirurgie));

        PropositionParcours proposition = service.proposerParcours(
                PATIENT, ordonnance(false, 1, 2), TOULOUSE, null);

        assertEquals(PropositionParcours.Statut.NON_ORDONNE_NON_SUPPORTE, proposition.getStatut());
        assertTrue(proposition.getParcours().isEmpty());
        // never converted into an ordered request
        verify(donnees, never()).construireDemande(List.of(1, 2), true);
        verify(donnees, never()).chargerOffres(any(), any(), any());
    }

    @Test
    void shouldNotExposeTheInternalListOfThePrescription() {
        PrescriptionParcours prescription = ordonnance(true, 1, 2);

        prescription.getSpecialiteIds().clear();

        assertEquals(List.of(1, 2), prescription.getSpecialiteIds());
        assertTrue(prescription.isOrdonne());
    }

    // ------------------------------------------------- C. planning orchestration

    @Test
    void shouldBuildAnOrderedPathwayFromTheRequestedSpecialties() {
        offresDisponibles(offre(10, 1), offre(20, 2));

        Parcours parcours = proposer(1, 2).getParcours().get();

        assertEquals(2, parcours.getEtapes().size());
        Recommendation premiere = parcours.getEtapes().get(0);
        Recommendation seconde = parcours.getEtapes().get(1);
        assertEquals(10, premiere.getOffre().getMedecinId());
        assertEquals(20, seconde.getOffre().getMedecinId());
        assertEquals(Recommendation.Statut.PROPOSED, premiere.getStatut());
        assertFalse(seconde.getCreneau().getDebut().isBefore(premiere.getCreneau().getFin()));
    }

    @Test
    void shouldReportNoPathwayWhenThereAreNoOffers() {
        offresDisponibles();

        PropositionParcours proposition = proposer(1);

        assertEquals(PropositionParcours.Statut.AUCUN_PARCOURS, proposition.getStatut());
        assertTrue(proposition.getParcours().isEmpty());
    }

    @Test
    void shouldReportNoPathwayWhenOneSpecialtyHasNoOffer() {
        offresDisponibles(offre(10, 1));

        assertEquals(PropositionParcours.Statut.AUCUN_PARCOURS, proposer(1, 2).getStatut());
    }

    @Test
    void shouldStillProposeWhenPatientLocationIsMissing() {
        profil = patient("SANTE_PLUS", null);
        when(donnees.construireProfilPatient(eq(PATIENT), any(), any())).thenReturn(profil);
        offresDisponibles(offre(10, 1));

        PropositionParcours proposition = service.proposerParcours(PATIENT, ordonnance(true, 1), null, null);

        assertEquals(PropositionParcours.Statut.PROPOSE, proposition.getStatut());
        verify(donnees).construireProfilPatient(PATIENT, null, null);
    }

    @Test
    void shouldPassPositionAndZoneToTheDataAdapter() {
        Zone zone = new Zone(TOULOUSE, 10);
        offresDisponibles(offre(10, 1));

        service.proposerParcours(PATIENT, ordonnance(true, 1), TOULOUSE, zone);

        verify(donnees).construireProfilPatient(PATIENT, TOULOUSE, zone);
    }

    @Test
    void shouldDeriveTheHorizonFromTheClock() {
        offresDisponibles(offre(10, 1));

        proposer(1);
        service.proposerParcours(PATIENT, ordonnance(true, 1), TOULOUSE, null, 7);

        verify(donnees).chargerOffres(any(), eq(LUNDI), eq(LUNDI.plusDays(30)));
        verify(donnees).chargerOffres(any(), eq(LUNDI), eq(LUNDI.plusDays(7)));
    }

    @Test
    void shouldRejectInvalidHorizon() {
        assertThrows(IllegalArgumentException.class,
                () -> service.proposerParcours(PATIENT, ordonnance(true, 1), null, null, 0));
        assertThrows(IllegalArgumentException.class,
                () -> service.proposerParcours(PATIENT, ordonnance(true, 1), null, null, -5));
    }

    @Test
    void shouldRejectMissingDependencies() {
        Optional<CapaciteRendezVous> aucune = Optional.empty();
        assertThrows(IllegalArgumentException.class,
                () -> new ParcoursService(null, clock, aucune, Optional.empty(), Optional.empty()));
        assertThrows(IllegalArgumentException.class,
                () -> new ParcoursService(donnees, null, aucune, Optional.empty(), Optional.empty()));
        assertThrows(IllegalArgumentException.class,
                () -> new ParcoursService(donnees, clock, null, Optional.empty(), Optional.empty()));
    }

    // ------------------------------------------------------- D. capacity boundary
    // No real capacity service exists in the team code: the contract is a Mockito mock.

    @Test
    void shouldGiveTheCapacityServiceToThePlannerSearch() {
        offresDisponibles(offre(10, 1), offre(20, 2));

        PropositionParcours proposition = proposer(1, 2);

        assertEquals(PropositionParcours.Statut.PROPOSE, proposition.getStatut());
        assertTrue(proposition.isCapaciteVerifiee());
        verify(capacite, atLeastOnce()).estCreneauDisponible(eq(10), eq(1), any());
        verify(capacite, atLeastOnce()).estCreneauDisponible(eq(20), eq(2), any());
    }

    @Test
    void shouldChooseAnotherSlotWhenTheCapacityServiceRejectsOne() {
        offresDisponibles(offre(10, 1));
        when(capacite.estCreneauDisponible(eq(10), eq(1), commencantA(9))).thenReturn(false);

        PropositionParcours proposition = proposer(1);

        assertEquals(PropositionParcours.Statut.PROPOSE, proposition.getStatut());
        assertEquals(LUNDI.atTime(10, 0),
                proposition.getParcours().get().getEtapes().get(0).getCreneau().getDebut());
    }

    @Test
    void shouldChooseAnotherPractitionerWhenTheCapacityServiceRejectsTheBestOne() {
        offresDisponibles(offre(10, 1), offre(11, 1));
        when(capacite.estCreneauDisponible(eq(10), eq(1), any())).thenReturn(false);

        Parcours parcours = proposer(1).getParcours().get();

        assertEquals(11, parcours.getEtapes().get(0).getOffre().getMedecinId());
    }

    @Test
    void shouldReportNoPathwayWhenTheCapacityServiceRejectsEverything() {
        offresDisponibles(offre(10, 1));
        when(capacite.estCreneauDisponible(any(), any(), any())).thenReturn(false);

        assertEquals(PropositionParcours.Statut.AUCUN_PARCOURS, proposer(1).getStatut());
    }

    @Test
    void shouldFailClosedWhenTheCapacityServiceIsUnavailable() {
        offresDisponibles(offre(10, 1));
        when(capacite.estCreneauDisponible(any(), any(), any())).thenThrow(new IllegalStateException("down"));

        PropositionParcours proposition = proposer(1);

        assertEquals(PropositionParcours.Statut.CAPACITE_INDISPONIBLE, proposition.getStatut());
        assertFalse(proposition.isCapaciteVerifiee());
        assertTrue(proposition.getParcours().isEmpty());
    }

    @Test
    void shouldKeepTheConservativeDefaultWhenNoCapacityServiceIsConnected() {
        service = sans(Optional.empty(), Optional.empty(), Optional.empty());
        OffrePraticien occupee = offre(10, 1);
        occupee.ajouterOccupation(new Intervalle<>(LUNDI.atTime(9, 0), LUNDI.atTime(10, 0)));
        offresDisponibles(occupee);

        PropositionParcours proposition = proposer(1);

        assertEquals(PropositionParcours.Statut.PROPOSE, proposition.getStatut());
        assertFalse(proposition.isCapaciteVerifiee());
        // default (not a confirmed business rule): an existing appointment blocks the slot
        assertEquals(LUNDI.atTime(10, 0),
                proposition.getParcours().get().getEtapes().get(0).getCreneau().getDebut());
    }

    @Test
    void shouldReopenAnOccupiedSlotWhenTheCapacityServiceAccepts() {
        // multi-appointment specialty: the external service says capacity remains
        OffrePraticien occupee = offre(10, 1);
        occupee.ajouterOccupation(new Intervalle<>(LUNDI.atTime(9, 0), LUNDI.atTime(10, 0)));
        offresDisponibles(occupee);

        Parcours parcours = proposer(1).getParcours().get();

        assertEquals(LUNDI.atTime(9, 0), parcours.getEtapes().get(0).getCreneau().getDebut());
    }

    // -------------------------------------------------------- E. rating boundary

    @Test
    void shouldExposeTheRatingOfEachStep() {
        offresDisponibles(offre(10, 1));
        when(evaluation.noteMoyenne(10, 1)).thenReturn(Optional.of(4.5));

        assertEquals(4.5, proposer(1).getNoteMoyenne(1).get(), 1e-9);
    }

    @Test
    void shouldKeepUnratedDifferentFromZero() {
        offresDisponibles(offre(10, 1), offre(11, 1));
        when(evaluation.noteMoyenne(10, 1)).thenReturn(Optional.empty());

        PropositionParcours proposition = proposer(1);
        assertTrue(proposition.getNoteMoyenne(1).isEmpty());

        when(evaluation.noteMoyenne(10, 1)).thenReturn(Optional.of(0.0));
        assertEquals(0.0, proposer(1).getNoteMoyenne(1).get(), 1e-9);
    }

    @Test
    void shouldProposeWithoutRatingWhenTheRatingServiceIsUnavailable() {
        offresDisponibles(offre(10, 1));
        when(evaluation.noteMoyenne(any(), any())).thenThrow(new IllegalStateException("down"));

        PropositionParcours proposition = proposer(1);

        assertEquals(PropositionParcours.Statut.PROPOSE, proposition.getStatut());
        assertTrue(proposition.getNoteMoyenne(1).isEmpty());
    }

    @Test
    void shouldNotInventARatingWhenNoRatingServiceIsConnected() {
        service = sans(Optional.empty(), Optional.empty(), Optional.empty());
        offresDisponibles(offre(10, 1));

        assertTrue(proposer(1).getNoteMoyenne(1).isEmpty());
    }

    @Test
    void shouldLeaveTheH3RankingUnchangedByRatings() {
        // same slot for both: the numeric id decides (10 before 11), whatever the ratings say
        offresDisponibles(offre(11, 1), offre(10, 1));
        when(evaluation.noteMoyenne(11, 1)).thenReturn(Optional.of(5.0));
        when(evaluation.noteMoyenne(10, 1)).thenReturn(Optional.of(1.0));

        Parcours parcours = proposer(1).getParcours().get();

        assertEquals(10, parcours.getEtapes().get(0).getOffre().getMedecinId());
    }

    // ------------------------------------------- F. patient validation, replacement

    @Test
    void shouldConfirmEveryProposedStep() {
        offresDisponibles(offre(10, 1), offre(20, 2));
        Parcours parcours = proposer(1, 2).getParcours().get();
        String code = parcours.getEtapes().get(0).getCode();
        Intervalle<LocalDateTime> creneau = parcours.getEtapes().get(0).getCreneau();

        service.confirmerParcours(parcours);

        for (Recommendation etape : parcours.getEtapes()) {
            assertEquals(Recommendation.Statut.CONFIRMED, etape.getStatut());
        }
        assertEquals(code, parcours.getEtapes().get(0).getCode());
        assertSame(creneau, parcours.getEtapes().get(0).getCreneau());
    }

    @Test
    void shouldRejectConfirmationOfNullPathwayOrRejectedStep() {
        assertThrows(IllegalArgumentException.class, () -> service.confirmerParcours(null));

        Parcours parcours = new Parcours("P", profil, demande(true, cardio), LUNDI.atStartOfDay());
        parcours.ajouterEtape(new Recommendation("R", parcours, 1, cardio, offre(10, 1),
                new Intervalle<>(LUNDI.atTime(9, 0), LUNDI.atTime(10, 0)), Recommendation.Statut.REJECTED));
        assertThrows(IllegalStateException.class, () -> service.confirmerParcours(parcours));
    }

    @Test
    void shouldReplaceThePractitionerOfOneStep() {
        offresDisponibles(offre(10, 1), offre(11, 1), offre(20, 2));
        Parcours parcours = proposer(1, 2).getParcours().get();
        Recommendation seconde = parcours.getEtapes().get(1);
        assertEquals(10, parcours.getEtapes().get(0).getOffre().getMedecinId());

        Optional<Recommendation> remplacement = service.remplacerPraticien(parcours, 1);

        assertTrue(remplacement.isPresent());
        assertEquals(11, remplacement.get().getOffre().getMedecinId());
        assertEquals(1, remplacement.get().getRang());
        assertEquals(1, remplacement.get().getSpecialite().getId());
        assertEquals(Recommendation.Statut.PROPOSED, remplacement.get().getStatut());
        assertSame(remplacement.get(), parcours.getEtapes().get(0));
        assertSame(seconde, parcours.getEtapes().get(1));
    }

    @Test
    void shouldKeepThePathwayWhenNoReplacementExists() {
        offresDisponibles(offre(10, 1));
        Parcours parcours = proposer(1).getParcours().get();
        Recommendation avant = parcours.getEtapes().get(0);

        Optional<Recommendation> remplacement = service.remplacerPraticien(parcours, 1);

        assertTrue(remplacement.isEmpty());
        assertSame(avant, parcours.getEtapes().get(0));
    }

    @Test
    void shouldNotProposeAReplacementSlotThatTheCapacityServiceRejects() {
        offresDisponibles(offre(10, 1), offre(11, 1));
        Parcours parcours = proposer(1).getParcours().get();
        Recommendation avant = parcours.getEtapes().get(0);
        when(capacite.estCreneauDisponible(eq(11), eq(1), any())).thenReturn(false);

        assertTrue(service.remplacerPraticien(parcours, 1).isEmpty());
        assertSame(avant, parcours.getEtapes().get(0));
    }

    @Test
    void shouldKeepThePathwayWhenTheCapacityServiceFailsDuringReplacement() {
        offresDisponibles(offre(10, 1), offre(11, 1));
        Parcours parcours = proposer(1).getParcours().get();
        Recommendation avant = parcours.getEtapes().get(0);
        when(capacite.estCreneauDisponible(eq(11), eq(1), any())).thenThrow(new IllegalStateException("down"));

        assertThrows(IllegalStateException.class, () -> service.remplacerPraticien(parcours, 1));
        assertSame(avant, parcours.getEtapes().get(0));
    }

    // ------------------------------------------------------------ replanning (H6)

    @Test
    void shouldReplanAStepAndAllowTheSamePractitioner() {
        offresDisponibles(offre(10, 1), offre(20, 2));
        Parcours parcours = proposer(1, 2).getParcours().get();
        Recommendation premiere = parcours.getEtapes().get(0);
        assertEquals(LUNDI.atTime(10, 0), parcours.getEtapes().get(1).getCreneau().getDebut());
        // the 10:00 slot of the second step is no longer available
        when(capacite.estCreneauDisponible(eq(20), eq(2), commencantA(10))).thenReturn(false);

        Optional<Recommendation> nouvelle = service.replanifierEtape(parcours, 2);

        assertTrue(nouvelle.isPresent());
        assertEquals(20, nouvelle.get().getOffre().getMedecinId());
        assertEquals(LUNDI.atTime(11, 0), nouvelle.get().getCreneau().getDebut());
        assertEquals(Recommendation.Statut.PROPOSED, nouvelle.get().getStatut());
        assertSame(nouvelle.get(), parcours.getEtapes().get(1));
        assertSame(premiere, parcours.getEtapes().get(0));
    }

    @Test
    void shouldKeepThePathwayWhenReplanningFindsNothing() {
        offresDisponibles(offre(10, 1));
        Parcours parcours = proposer(1).getParcours().get();
        Recommendation avant = parcours.getEtapes().get(0);
        when(capacite.estCreneauDisponible(any(), any(), any())).thenReturn(false);

        assertTrue(service.replanifierEtape(parcours, 1).isEmpty());
        assertSame(avant, parcours.getEtapes().get(0));
    }

    @Test
    void shouldKeepReplanningAndReplacementDistinct() {
        // only one practitioner: replanning may keep him, replacement must not
        offresDisponibles(offre(10, 1));
        Parcours parcours = proposer(1).getParcours().get();

        assertTrue(service.replanifierEtape(parcours, 1).isPresent());
        assertTrue(service.remplacerPraticien(parcours, 1).isEmpty());
    }

    @Test
    void shouldReportCapacityFailureDuringReplanning() {
        offresDisponibles(offre(10, 1));
        Parcours parcours = proposer(1).getParcours().get();
        Recommendation avant = parcours.getEtapes().get(0);
        when(capacite.estCreneauDisponible(any(), any(), any())).thenThrow(new IllegalStateException("down"));

        assertThrows(IllegalStateException.class, () -> service.replanifierEtape(parcours, 1));
        assertSame(avant, parcours.getEtapes().get(0));
    }

    @Test
    void shouldRejectReplanningOfUnknownStepOrNullPathway() {
        offresDisponibles(offre(10, 1));
        Parcours parcours = proposer(1).getParcours().get();

        assertThrows(IllegalArgumentException.class, () -> service.replanifierEtape(parcours, 7));
        assertThrows(IllegalArgumentException.class, () -> service.replanifierEtape(null, 1));
    }

    @Test
    void shouldReplanWithoutCapacityServiceUsingTheDefaultRule() {
        service = sans(Optional.empty(), Optional.empty(), Optional.empty());
        offresDisponibles(offre(10, 1));
        Parcours parcours = proposer(1).getParcours().get();

        Recommendation nouvelle = service.replanifierEtape(parcours, 1).get();

        assertEquals(10, nouvelle.getOffre().getMedecinId());
    }

    @Test
    void shouldRejectReplacementOfUnknownStepOrNullPathway() {
        offresDisponibles(offre(10, 1));
        Parcours parcours = proposer(1).getParcours().get();

        assertThrows(IllegalArgumentException.class, () -> service.remplacerPraticien(parcours, 7));
        assertThrows(IllegalArgumentException.class, () -> service.remplacerPraticien(null, 1));
    }

    @Test
    void shouldReloadTheOffersForTheReplacement() {
        offresDisponibles(offre(10, 1), offre(11, 1));
        Parcours parcours = proposer(1).getParcours().get();

        service.remplacerPraticien(parcours, 1);

        verify(donnees, times(2)).chargerOffres(any(), eq(LUNDI), eq(LUNDI.plusDays(30)));
    }

    // ----------------------------------------------------------- G. booking handoff

    @Test
    void shouldHandConfirmedStepsToTheBookingBoundary() {
        offresDisponibles(offre(10, 1), offre(20, 2));
        Parcours parcours = proposer(1, 2).getParcours().get();
        service.confirmerParcours(parcours);
        Recommendation premiere = parcours.getEtapes().get(0);
        Recommendation seconde = parcours.getEtapes().get(1);

        assertEquals(ParcoursService.Transmission.TRANSMIS, service.transmettreAuxReservations(parcours));

        verify(reservation).reserver(PATIENT, 10, 1, premiere.getCreneau());
        verify(reservation).reserver(PATIENT, 20, 2, seconde.getCreneau());
    }

    @Test
    void shouldNotHandOverStepsThatAreNotConfirmed() {
        offresDisponibles(offre(10, 1));
        Parcours parcours = proposer(1).getParcours().get();

        assertThrows(IllegalStateException.class, () -> service.transmettreAuxReservations(parcours));
        verifyNoInteractions(reservation);
    }

    @Test
    void shouldReportTheMissingBookingServiceAsAnExternalDependency() {
        service = sans(Optional.of(capacite), Optional.empty(), Optional.empty());
        offresDisponibles(offre(10, 1));
        Parcours parcours = proposer(1).getParcours().get();
        service.confirmerParcours(parcours);

        assertEquals(ParcoursService.Transmission.SERVICE_RESERVATION_ABSENT,
                service.transmettreAuxReservations(parcours));
    }

    @Test
    void shouldNotBookAnythingWhenProposingOrConfirming() {
        offresDisponibles(offre(10, 1));

        Parcours parcours = proposer(1).getParcours().get();
        service.confirmerParcours(parcours);

        verifyNoInteractions(reservation);
    }
}
