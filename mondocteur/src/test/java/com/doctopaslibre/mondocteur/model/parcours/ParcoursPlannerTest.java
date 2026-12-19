package com.doctopaslibre.mondocteur.model.parcours;

import static org.junit.jupiter.api.Assertions.*;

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
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import com.doctopaslibre.mondocteur.entity.Pratique;
import com.doctopaslibre.mondocteur.entity.PratiqueId;
import com.doctopaslibre.mondocteur.entity.Specialite;
import com.doctopaslibre.mondocteur.entity.Patient;
import com.doctopaslibre.mondocteur.entity.Utilisateur;
import com.doctopaslibre.mondocteur.model.planification.Coordonnees;
import com.doctopaslibre.mondocteur.model.planification.Disponible;
import com.doctopaslibre.mondocteur.model.planification.DisponiblePatient;
import com.doctopaslibre.mondocteur.model.planification.Indisponiblite;
import com.doctopaslibre.mondocteur.model.planification.Intervalle;
import com.doctopaslibre.mondocteur.model.planification.Zone;

class ParcoursPlannerTest {

    // 2026-12-21 is a Monday; the fixed clock is 08:00 UTC that day.
    private static final LocalDate DATE = LocalDate.of(2026, 12, 21);

    private static final Coordonnees TOULOUSE = new Coordonnees(43.6045, 1.4440);
    private static final Coordonnees NEAR = new Coordonnees(43.6045, 1.4640);   // about 1.6 km
    private static final Coordonnees FAR_IN_ZONE = new Coordonnees(43.6045, 1.5440); // about 8 km
    private static final Coordonnees OUT_OF_ZONE = new Coordonnees(43.9000, 1.4440); // about 33 km

    private final Clock clock = Clock.fixed(
            Instant.parse("2026-12-21T08:00:00Z"), ZoneId.of("UTC"));

    private LocalDateTime at(int hour) {
        return DATE.atTime(hour, 0);
    }

    private Intervalle<LocalDateTime> slot(int startHour, int endHour) {
        return new Intervalle<>(at(startHour), at(endHour));
    }

    private Specialite specialite(int id) {
        Specialite specialite = new Specialite();
        specialite.setId(id);
        return specialite;
    }

    private ProfilPatient patient(Coordonnees position, Zone zone) {
        Utilisateur utilisateur = new Patient();
        utilisateur.setId(1);

        ProfilPatient patient = new ProfilPatient(utilisateur, position, zone);
        patient.ajouterDisponibilite(new DisponiblePatient(DayOfWeek.MONDAY,
                new Intervalle<>(LocalTime.of(9, 0), LocalTime.of(12, 0))));
        return patient;
    }

    private ProfilPatient patient() {
        return patient(TOULOUSE, null);
    }

    private OffrePraticien offreSansDisponibilite(
            int medecinId, int specialiteId, boolean verifie, Duration duree) {

        PratiqueId id = new PratiqueId();
        id.setCode(medecinId);
        id.setCodespe(specialiteId);
        Pratique pratique = new Pratique();
        pratique.setId(id);

        return new OffrePraticien(pratique, verifie, duree);
    }

    // One availability window on the test Monday, one-hour slots.
    private OffrePraticien offre(int medecinId, int specialiteId,
                                 Coordonnees lieu, int startHour, int endHour) {

        OffrePraticien offre = offreSansDisponibilite(
                medecinId, specialiteId, true, Duration.ofHours(1));
        offre.ajouterDisponible(new Disponible(slot(startHour, endHour), lieu));
        return offre;
    }

    private OffrePraticien offre(int medecinId, int specialiteId) {
        return offre(medecinId, specialiteId, TOULOUSE, 9, 12);
    }

    private DemandeParcours demande(boolean ordonne, Specialite... specialites) {
        return new DemandeParcours(List.of(specialites), ordonne);
    }

    private ParcoursPlanner planner(OffrePraticien... offres) {
        AtomicInteger counter = new AtomicInteger();
        return new ParcoursPlanner(List.of(offres), clock,
                () -> "REC" + counter.incrementAndGet());
    }

    // Plans a one-step pathway and returns the chosen practitioner id.
    private Optional<Integer> chosenPractitioner(ProfilPatient patient, OffrePraticien... offres) {
        Optional<Parcours> result = planner(offres)
                .planOrdonne(patient, demande(true, specialite(1)));

        if (result.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(result.get().getEtapes().get(0).getOffre().getMedecinId());
    }

    // ---------------------------------------------------------------- ordered pathway

    @Test
    void shouldCreateOrderedPathway() {
        Specialite cardiology = specialite(1);

        Optional<Parcours> result = planner(offre(10, 1))
                .planOrdonne(patient(), demande(true, cardiology));

        assertTrue(result.isPresent());
        assertEquals(1, result.get().getEtapes().size());
        assertEquals(1, result.get().getEtapes().get(0).getRang());
        assertEquals(at(9), result.get().getEtapes().get(0).getCreneau().getDebut());
    }

    @Test
    void shouldGenerateProposedRecommendationsForTheRequestedSpecialties() {
        Specialite cardiology = specialite(1);
        Specialite dermatology = specialite(2);
        ProfilPatient patient = patient();
        DemandeParcours demande = demande(true, cardiology, dermatology);
        OffrePraticien cardiologist = offre(10, 1);

        Parcours parcours = planner(cardiologist, offre(20, 2))
                .planOrdonne(patient, demande).get();

        assertSame(patient, parcours.getPatient());
        assertSame(demande, parcours.getDemande());
        assertEquals(LocalDateTime.of(2026, 12, 21, 8, 0), parcours.getCreatedAt());
        assertEquals("REC1", parcours.getCode());

        Recommendation first = parcours.getEtapes().get(0);
        assertEquals("REC2", first.getCode());
        assertSame(parcours, first.getParcours());
        assertSame(cardiology, first.getSpecialite());
        assertSame(cardiologist, first.getOffre());
        assertEquals(Recommendation.Statut.PROPOSED, first.getStatut());
        assertEquals(Recommendation.Statut.PROPOSED, parcours.getEtapes().get(1).getStatut());
    }

    @Test
    void shouldFollowPrescriptionOrder() {
        Specialite cardiology = specialite(1);
        Specialite dermatology = specialite(2);

        // The dermatologist is available earlier, but the request starts with cardiology.
        Parcours parcours = planner(offre(10, 1, TOULOUSE, 10, 12), offre(20, 2, TOULOUSE, 9, 12))
                .planOrdonne(patient(), demande(true, cardiology, dermatology)).get();

        List<Recommendation> steps = parcours.getEtapes();

        assertEquals(2, steps.size());
        assertEquals(1, steps.get(0).getSpecialite().getId());
        assertEquals(2, steps.get(1).getSpecialite().getId());
        assertEquals(at(10), steps.get(0).getCreneau().getDebut());
        assertEquals(at(11), steps.get(1).getCreneau().getDebut());
    }

    @Test
    void shouldAllowAdjacentSteps() {
        Parcours parcours = planner(offre(10, 1), offre(20, 2))
                .planOrdonne(patient(), demande(true, specialite(1), specialite(2))).get();

        assertEquals(parcours.getEtapes().get(0).getCreneau().getFin(),
                parcours.getEtapes().get(1).getCreneau().getDebut());
    }

    @Test
    void shouldReturnEmptyForEmptyRequest() {
        assertTrue(planner(offre(10, 1))
                .planOrdonne(patient(), new DemandeParcours(List.of(), true)).isEmpty());
    }

    @Test
    void shouldRejectUnorderedRequest() {
        ParcoursPlanner planner = planner(offre(10, 1));
        ProfilPatient patient = patient();
        DemandeParcours unordered = demande(false, specialite(1));

        assertThrows(IllegalArgumentException.class,
                () -> planner.planOrdonne(patient, unordered));
    }

    @Test
    void shouldRejectNullArguments() {
        ParcoursPlanner planner = planner(offre(10, 1));

        assertThrows(IllegalArgumentException.class,
                () -> planner.planOrdonne(null, demande(true, specialite(1))));
        assertThrows(IllegalArgumentException.class,
                () -> planner.planOrdonne(patient(), null));
        assertThrows(IllegalArgumentException.class,
                () -> new ParcoursPlanner(null, clock, () -> "X"));
        assertThrows(IllegalArgumentException.class,
                () -> new ParcoursPlanner(List.of(), null, () -> "X"));
        assertThrows(IllegalArgumentException.class,
                () -> new ParcoursPlanner(List.of(), clock, null));
    }

    // ------------------------------------------------------------ patient constraints

    @Test
    void shouldReturnEmptyWithoutPatientAvailability() {
        Utilisateur utilisateur = new Patient();
        utilisateur.setId(1);
        ProfilPatient noAvailability = new ProfilPatient(utilisateur, TOULOUSE, null);

        assertTrue(planner(offre(10, 1))
                .planOrdonne(noAvailability, demande(true, specialite(1))).isEmpty());
    }

    @Test
    void shouldRefuseSlotStartingBeforePatientAvailability() {
        // Patient available from 10:01 (scenario SC-3.3): the 10:00 slot is refused.
        Utilisateur utilisateur = new Patient();
        utilisateur.setId(1);
        ProfilPatient patient = new ProfilPatient(utilisateur, TOULOUSE, null);
        patient.ajouterDisponibilite(new DisponiblePatient(DayOfWeek.MONDAY,
                new Intervalle<>(LocalTime.of(10, 1), LocalTime.of(11, 0))));

        OffrePraticien offre = offreSansDisponibilite(10, 1, true, Duration.ofMinutes(30));
        offre.ajouterDisponible(new Disponible(
                new Intervalle<>(at(10), at(12)), TOULOUSE));

        Parcours parcours = planner(offre)
                .planOrdonne(patient, demande(true, specialite(1))).get();

        assertEquals(DATE.atTime(10, 30), parcours.getEtapes().get(0).getCreneau().getDebut());
        assertEquals(DATE.atTime(11, 0), parcours.getEtapes().get(0).getCreneau().getFin());
    }

    @Test
    void shouldAvoidPatientOccupation() {
        ProfilPatient patient = patient();
        patient.ajouterOccupation(slot(9, 10));

        Parcours parcours = planner(offre(10, 1))
                .planOrdonne(patient, demande(true, specialite(1))).get();

        assertEquals(at(10), parcours.getEtapes().get(0).getCreneau().getDebut());
    }

    @Test
    void shouldNotStartBeforeNow() {
        // The window opens at 07:00 but the clock is 08:00; the patient is available all morning.
        Utilisateur utilisateur = new Patient();
        utilisateur.setId(1);
        ProfilPatient patient = new ProfilPatient(utilisateur, TOULOUSE, null);
        patient.ajouterDisponibilite(new DisponiblePatient(DayOfWeek.MONDAY,
                new Intervalle<>(LocalTime.of(7, 0), LocalTime.of(12, 0))));

        Parcours parcours = planner(offre(10, 1, TOULOUSE, 7, 12))
                .planOrdonne(patient, demande(true, specialite(1))).get();

        assertEquals(at(8), parcours.getEtapes().get(0).getCreneau().getDebut());
    }

    // -------------------------------------------------------- practitioner constraints

    @Test
    void shouldAvoidPractitionerOccupation() {
        OffrePraticien offre = offre(10, 1);
        offre.ajouterOccupation(slot(9, 10));

        Parcours parcours = planner(offre)
                .planOrdonne(patient(), demande(true, specialite(1))).get();

        assertEquals(at(10), parcours.getEtapes().get(0).getCreneau().getDebut());
    }

    @Test
    void shouldAvoidPractitionerUnavailability() {
        OffrePraticien offre = offre(10, 1);
        offre.ajouterIndisponibilite(new Indisponiblite(slot(9, 11)));

        Parcours parcours = planner(offre)
                .planOrdonne(patient(), demande(true, specialite(1))).get();

        assertEquals(at(11), parcours.getEtapes().get(0).getCreneau().getDebut());
    }

    @Test
    void shouldIgnoreUnverifiedPractitioner() {
        OffrePraticien unverified = offreSansDisponibilite(10, 1, false, Duration.ofHours(1));
        unverified.ajouterDisponible(new Disponible(slot(9, 12), TOULOUSE));

        assertEquals(Optional.of(20),
                chosenPractitioner(patient(), unverified, offre(20, 1, TOULOUSE, 10, 12)));
    }

    @Test
    void shouldReturnEmptyWhenNoOfferMatches() {
        assertTrue(planner()
                .planOrdonne(patient(), demande(true, specialite(1))).isEmpty());
        assertTrue(planner(offre(10, 2))
                .planOrdonne(patient(), demande(true, specialite(1))).isEmpty());
    }

    @Test
    void shouldReturnEmptyWhenEverySlotIsTaken() {
        OffrePraticien offre = offre(10, 1);
        offre.ajouterOccupation(slot(9, 12));

        assertTrue(planner(offre)
                .planOrdonne(patient(), demande(true, specialite(1))).isEmpty());
    }

    @Test
    void shouldReturnEmptyWhenOneStepHasNoCandidate() {
        assertTrue(planner(offre(10, 1))
                .planOrdonne(patient(), demande(true, specialite(1), specialite(2))).isEmpty());
    }

    // ------------------------------------------------------- candidate selection / ranking

    @Test
    void shouldChooseTheEarliestSlotAmongPractitioners() {
        assertEquals(Optional.of(20),
                chosenPractitioner(patient(),
                        offre(10, 1, TOULOUSE, 10, 12), offre(20, 1, TOULOUSE, 9, 12)));
    }

    @Test
    void shouldChooseTheClosestPractitionerAtTheSameTime() {
        assertEquals(Optional.of(20),
                chosenPractitioner(patient(),
                        offre(10, 1, FAR_IN_ZONE, 9, 12), offre(20, 1, NEAR, 9, 12)));
    }

    @Test
    void shouldPreferTimeOverDistance() {
        assertEquals(Optional.of(10),
                chosenPractitioner(patient(),
                        offre(10, 1, FAR_IN_ZONE, 9, 12), offre(20, 1, NEAR, 10, 12)));
    }

    @Test
    void shouldBreakTiesWithNumericPractitionerId() {
        // Lexical order would put "10" before "9"; numeric order puts 9 first.
        assertEquals(Optional.of(9),
                chosenPractitioner(patient(), offre(10, 1), offre(9, 1)));
        assertEquals(Optional.of(9),
                chosenPractitioner(patient(), offre(9, 1), offre(10, 1)));
    }

    @Test
    void shouldChooseTheSamePractitionerEveryTime() {
        ProfilPatient patient = patient();
        OffrePraticien first = offre(30, 1);
        OffrePraticien second = offre(7, 1);

        Optional<Integer> run1 = chosenPractitioner(patient, first, second);
        Optional<Integer> run2 = chosenPractitioner(patient, second, first);
        Optional<Integer> run3 = chosenPractitioner(patient, first, second);

        assertEquals(Optional.of(7), run1);
        assertEquals(run1, run2);
        assertEquals(run1, run3);
    }

    // --------------------------------------------------------------------- geography

    @Test
    void shouldAcceptPractitionerInsidePreferredZone() {
        ProfilPatient patient = patient(TOULOUSE, new Zone(TOULOUSE, 10));

        assertEquals(Optional.of(10),
                chosenPractitioner(patient, offre(10, 1, FAR_IN_ZONE, 9, 12)));
    }

    @Test
    void shouldRejectPractitionerOutsidePreferredZone() {
        ProfilPatient patient = patient(TOULOUSE, new Zone(TOULOUSE, 10));

        assertEquals(Optional.of(20),
                chosenPractitioner(patient,
                        offre(10, 1, OUT_OF_ZONE, 9, 12), offre(20, 1, NEAR, 10, 12)));
        assertTrue(chosenPractitioner(patient, offre(10, 1, OUT_OF_ZONE, 9, 12)).isEmpty());
    }

    @Test
    void shouldUseTheLocationOfEachAvailabilityWindow() {
        ProfilPatient patient = patient(TOULOUSE, new Zone(TOULOUSE, 10));

        // Same practitioner: the morning window is out of the zone, the afternoon one is inside.
        OffrePraticien offre = offreSansDisponibilite(10, 1, true, Duration.ofHours(1));
        offre.ajouterDisponible(new Disponible(slot(9, 10), OUT_OF_ZONE));
        offre.ajouterDisponible(new Disponible(slot(11, 12), NEAR));

        Parcours parcours = planner(offre)
                .planOrdonne(patient, demande(true, specialite(1))).get();

        assertEquals(at(11), parcours.getEtapes().get(0).getCreneau().getDebut());
    }

    @Test
    void shouldRejectUnknownPractitionerLocationWhenZoneIsSet() {
        ProfilPatient patient = patient(TOULOUSE, new Zone(TOULOUSE, 10));

        assertTrue(chosenPractitioner(patient, offre(10, 1, null, 9, 12)).isEmpty());
    }

    @Test
    void shouldKeepUnknownPractitionerLocationWhenNoZone() {
        assertEquals(Optional.of(10),
                chosenPractitioner(patient(), offre(10, 1, null, 9, 12)));
    }

    @Test
    void shouldNotTreatUnknownDistanceAsZero() {
        // Practitioner 1 has an unknown location and the smaller id; practitioner 2 is known and close.
        assertEquals(Optional.of(2),
                chosenPractitioner(patient(),
                        offre(1, 1, null, 9, 12), offre(2, 1, FAR_IN_ZONE, 9, 12)));
    }

    @Test
    void shouldStillPreferTimeWhenDistanceIsUnknown() {
        assertEquals(Optional.of(1),
                chosenPractitioner(patient(),
                        offre(1, 1, null, 9, 12), offre(2, 1, NEAR, 10, 12)));
    }

    @Test
    void shouldPlanWhenPatientHasNoPosition() {
        ProfilPatient patient = patient(null, null);

        // No distance can be computed: time, then practitioner id decide.
        assertEquals(Optional.of(9),
                chosenPractitioner(patient, offre(10, 1, NEAR, 9, 12), offre(9, 1, FAR_IN_ZONE, 9, 12)));
    }

    @Test
    void shouldUsePreferredZoneEvenWithoutPatientPosition() {
        ProfilPatient patient = patient(null, new Zone(TOULOUSE, 10));

        assertEquals(Optional.of(20),
                chosenPractitioner(patient,
                        offre(10, 1, OUT_OF_ZONE, 9, 12), offre(20, 1, NEAR, 9, 12)));
    }

    @Test
    void shouldPlanWhenBothLocationsAreMissing() {
        assertEquals(Optional.of(10),
                chosenPractitioner(patient(null, null), offre(10, 1, null, 9, 12)));
    }

    // -------------------------------------------------------- replacement of one step

    private Parcours pathwayWithTwoSteps(boolean ordonne, OffrePraticien first, OffrePraticien second,
                                         Intervalle<LocalDateTime> firstSlot,
                                         Intervalle<LocalDateTime> secondSlot) {

        Parcours parcours = new Parcours("PATH001", patient(),
                demande(ordonne, specialite(1), specialite(2)), at(8));

        parcours.ajouterEtape(new Recommendation("STEP1", parcours, 1, specialite(1),
                first, firstSlot, Recommendation.Statut.PROPOSED));
        parcours.ajouterEtape(new Recommendation("STEP2", parcours, 2, specialite(2),
                second, secondSlot, Recommendation.Statut.PROPOSED));
        return parcours;
    }

    @Test
    void shouldReplanOnlySelectedStep() {
        OffrePraticien offre = offre(10, 1);
        Parcours parcours = new Parcours("PATH001", patient(), demande(true, specialite(1)), at(8));
        Recommendation oldStep = new Recommendation("OLD001", parcours, 1, specialite(1),
                offre, slot(9, 10), Recommendation.Statut.PROPOSED);
        parcours.ajouterEtape(oldStep);

        // The original slot becomes occupied.
        offre.ajouterOccupation(slot(9, 10));

        Optional<Recommendation> result = planner(offre).replanEtape(parcours, 1);

        assertTrue(result.isPresent());
        assertNotSame(oldStep, result.get());
        assertEquals(at(10), result.get().getCreneau().getDebut());
        assertEquals(1, result.get().getRang());
        assertSame(result.get(), parcours.getEtapes().get(0));
        assertEquals(1, parcours.getEtapes().size());
    }

    @Test
    void shouldPreserveUnrelatedStepsWhenReplanning() {
        OffrePraticien first = offre(10, 1);
        OffrePraticien second = offre(20, 2);
        Parcours parcours = pathwayWithTwoSteps(true, first, second, slot(9, 10), slot(10, 11));
        Recommendation untouched = parcours.getEtapes().get(0);

        second.ajouterOccupation(slot(10, 11));

        Optional<Recommendation> result = planner(first, second).replanEtape(parcours, 2);

        assertEquals(at(11), result.get().getCreneau().getDebut());
        assertSame(untouched, parcours.getEtapes().get(0));
        assertSame(result.get(), parcours.getEtapes().get(1));
    }

    @Test
    void shouldKeepSequenceWhenReplanningOrderedPathway() {
        OffrePraticien first = offre(10, 1);
        OffrePraticien second = offre(20, 2);
        // Step 1 is at 11:00-12:00, so step 2 must start at or after 12:00: no slot remains.
        Parcours parcours = pathwayWithTwoSteps(true, first, second, slot(11, 12), slot(12, 13));

        assertTrue(planner(first, second).replanEtape(parcours, 2).isEmpty());
    }

    @Test
    void shouldIgnoreSequenceWhenReplanningUnorderedPathway() {
        OffrePraticien first = offre(10, 1);
        OffrePraticien second = offre(20, 2);
        Parcours parcours = pathwayWithTwoSteps(false, first, second, slot(11, 12), slot(12, 13));

        Optional<Recommendation> result = planner(first, second).replanEtape(parcours, 2);

        assertTrue(result.isPresent());
        assertEquals(at(9), result.get().getCreneau().getDebut());
    }

    @Test
    void shouldNotOverlapAnotherStepWhenReplanning() {
        OffrePraticien first = offre(10, 1);
        OffrePraticien second = offre(20, 2);
        Parcours parcours = pathwayWithTwoSteps(false, first, second, slot(9, 10), slot(12, 13));

        Optional<Recommendation> result = planner(first, second).replanEtape(parcours, 2);

        assertEquals(at(10), result.get().getCreneau().getDebut());
    }

    @Test
    void shouldRejectUnknownStepRank() {
        OffrePraticien offre = offre(10, 1);
        Parcours parcours = new Parcours("PATH003", patient(), demande(true, specialite(1)), at(8));
        ParcoursPlanner planner = planner(offre);

        assertThrows(IllegalArgumentException.class, () -> planner.replanEtape(parcours, 1));
        assertThrows(IllegalArgumentException.class, () -> planner.replanEtape(null, 1));
    }

    @Test
    void shouldProposeAnotherPractitionerWhenReplacing() {
        OffrePraticien current = offre(10, 1, TOULOUSE, 9, 12);
        OffrePraticien other = offre(20, 1, TOULOUSE, 10, 12);
        Parcours parcours = new Parcours("PATH001", patient(), demande(true, specialite(1)), at(8));
        parcours.ajouterEtape(new Recommendation("STEP1", parcours, 1, specialite(1),
                current, slot(9, 10), Recommendation.Statut.PROPOSED));

        Optional<Recommendation> result = planner(current, other).remplacerPraticien(parcours, 1);

        assertTrue(result.isPresent());
        assertSame(other, result.get().getOffre());
        assertEquals(1, result.get().getRang());
        assertEquals(1, result.get().getSpecialite().getId());
        assertEquals(Recommendation.Statut.PROPOSED, result.get().getStatut());
        assertSame(result.get(), parcours.getEtapes().get(0));
    }

    @Test
    void shouldKeepTheStepWhenNoOtherPractitionerExists() {
        OffrePraticien current = offre(10, 1);
        Parcours parcours = new Parcours("PATH001", patient(), demande(true, specialite(1)), at(8));
        Recommendation step = new Recommendation("STEP1", parcours, 1, specialite(1),
                current, slot(9, 10), Recommendation.Statut.PROPOSED);
        parcours.ajouterEtape(step);

        assertTrue(planner(current).remplacerPraticien(parcours, 1).isEmpty());
        assertSame(step, parcours.getEtapes().get(0));
    }

    @Test
    void shouldReplaceOnlyTheRequestedStepWhenReplacingPractitioner() {
        OffrePraticien first = offre(10, 1);
        OffrePraticien second = offre(20, 2);
        OffrePraticien secondAlternative = offre(21, 2, TOULOUSE, 11, 12);
        Parcours parcours = pathwayWithTwoSteps(true, first, second, slot(9, 10), slot(10, 11));
        Recommendation untouched = parcours.getEtapes().get(0);

        Optional<Recommendation> result = planner(first, second, secondAlternative)
                .remplacerPraticien(parcours, 2);

        assertSame(secondAlternative, result.get().getOffre());
        assertEquals(at(11), result.get().getCreneau().getDebut());
        assertSame(untouched, parcours.getEtapes().get(0));
        assertEquals(2, parcours.getEtapes().size());
    }

    // ----------------------------------------------------------------- scenario SC-3.7

    @Test
    void shouldReplanUnorderedStepWhenSlotIsOccupied() {
        ZoneId paris = ZoneId.of("Europe/Paris");
        Clock sc37Clock = Clock.fixed(
                LocalDateTime.of(2027, 1, 11, 8, 0).atZone(paris).toInstant(), paris);

        // pat-19: lives in Fronton, 10 km zone, available Monday to Friday 08:00-18:00.
        Coordonnees home = new Coordonnees(43.8395, 1.3896);
        Utilisateur utilisateur = new Patient();
        utilisateur.setId(19);
        ProfilPatient patient = new ProfilPatient(utilisateur, home, new Zone(home, 10));
        for (DayOfWeek day : List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY)) {
            patient.ajouterDisponibilite(new DisponiblePatient(day,
                    new Intervalle<>(LocalTime.of(8, 0), LocalTime.of(18, 0))));
        }

        Specialite surgery = specialite(4);
        Specialite cardiology = specialite(2);

        // pra-f-surg: 60-minute slots, window 14 January 08:00-12:00.
        OffrePraticien surgeon = offreSansDisponibilite(24, 4, true, Duration.ofMinutes(60));
        surgeon.ajouterDisponible(new Disponible(
                new Intervalle<>(LocalDateTime.of(2027, 1, 14, 8, 0),
                        LocalDateTime.of(2027, 1, 14, 12, 0)),
                new Coordonnees(43.830507, 1.3896)));

        // pra-f-card-in: 30-minute slots.
        OffrePraticien cardiologist = offreSansDisponibilite(18, 2, true, Duration.ofMinutes(30));
        cardiologist.ajouterDisponible(new Disponible(
                new Intervalle<>(LocalDateTime.of(2027, 1, 12, 14, 0),
                        LocalDateTime.of(2027, 1, 12, 15, 0)),
                new Coordonnees(43.928533, 1.3896)));

        // apt-sc37: another patient has taken the surgeon's 08:00 slot.
        surgeon.ajouterOccupation(new Intervalle<>(
                LocalDateTime.of(2027, 1, 14, 8, 0), LocalDateTime.of(2027, 1, 14, 9, 0)));

        Parcours parcours = new Parcours("pwy-sc37", patient,
                new DemandeParcours(List.of(surgery, cardiology), false),
                LocalDateTime.of(2027, 1, 10, 18, 0));
        Recommendation surgeryStep = new Recommendation("step-1", parcours, 1, surgery, surgeon,
                new Intervalle<>(LocalDateTime.of(2027, 1, 14, 8, 0), LocalDateTime.of(2027, 1, 14, 9, 0)),
                Recommendation.Statut.PROPOSED);
        Recommendation cardiologyStep = new Recommendation("step-2", parcours, 2, cardiology, cardiologist,
                new Intervalle<>(LocalDateTime.of(2027, 1, 12, 14, 0), LocalDateTime.of(2027, 1, 12, 14, 30)),
                Recommendation.Statut.PROPOSED);
        parcours.ajouterEtape(surgeryStep);
        parcours.ajouterEtape(cardiologyStep);

        ParcoursPlanner planner = new ParcoursPlanner(
                List.of(surgeon, cardiologist), sc37Clock, () -> "step-new");

        Optional<Recommendation> result = planner.replanEtape(parcours, 1);

        assertTrue(result.isPresent());
        assertEquals(LocalDateTime.of(2027, 1, 14, 9, 0), result.get().getCreneau().getDebut());
        assertEquals(LocalDateTime.of(2027, 1, 14, 10, 0), result.get().getCreneau().getFin());
        assertSame(result.get(), parcours.getEtapes().get(0));
        assertSame(cardiologyStep, parcours.getEtapes().get(1));
    }

    // ---------------------------------------------------------------- capacity hook (H6)

    private ParcoursPlanner plannerAvecCapacite(ControleCapacite controle, OffrePraticien... offres) {
        AtomicInteger counter = new AtomicInteger();
        return new ParcoursPlanner(List.of(offres), clock, () -> "CAP" + counter.incrementAndGet(), controle);
    }

    private Recommendation premiereEtape(ParcoursPlanner planner) {
        return planner.planOrdonne(patient(), demande(true, specialite(1))).get().getEtapes().get(0);
    }

    @Test
    void shouldKeepBlockingOccupiedSlotsWithoutCapacityHook() {
        OffrePraticien kine = offre(10, 1);
        kine.ajouterOccupation(slot(9, 10));

        Recommendation etape = premiereEtape(new ParcoursPlanner(List.of(kine), clock, () -> "R", null));

        assertEquals(at(10), etape.getCreneau().getDebut());
    }

    @Test
    void shouldAcceptOverlappingSlotWhenCapacityRemains() {
        // multi-appointment specialty: one appointment already at 09:00, capacity left
        OffrePraticien kine = offre(10, 1);
        kine.ajouterOccupation(slot(9, 10));

        Recommendation etape = premiereEtape(plannerAvecCapacite((m, s, c) -> true, kine));

        assertEquals(at(9), etape.getCreneau().getDebut());
    }

    @Test
    void shouldSkipFreeSlotRejectedByCapacity() {
        ControleCapacite pleinA9h = (m, s, c) -> !c.getDebut().equals(at(9));

        Recommendation etape = premiereEtape(plannerAvecCapacite(pleinA9h, offre(10, 1)));

        assertEquals(at(10), etape.getCreneau().getDebut());
    }

    @Test
    void shouldChooseAnotherPractitionerWhenCapacityRejectsTheBestOne() {
        ControleCapacite medecin10Complet = (m, s, c) -> m != 10;

        Recommendation etape = premiereEtape(plannerAvecCapacite(medecin10Complet, offre(10, 1), offre(11, 1)));

        assertEquals(11, etape.getOffre().getMedecinId());
        assertEquals(at(9), etape.getCreneau().getDebut());
    }

    @Test
    void shouldReturnEmptyWhenCapacityRejectsEverySlot() {
        Optional<Parcours> result = plannerAvecCapacite((m, s, c) -> false, offre(10, 1))
                .planOrdonne(patient(), demande(true, specialite(1)));

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldAskCapacityWithOfferIdentifiersAndOnlyForValidSlots() {
        List<Intervalle<LocalDateTime>> demandes = new java.util.ArrayList<>();
        ControleCapacite espion = (m, s, c) -> {
            assertEquals(10, m);
            assertEquals(1, s);
            demandes.add(c);
            return true;
        };
        // window 08:00-12:00 but the patient is only available from 09:00
        premiereEtape(plannerAvecCapacite(espion, offre(10, 1, TOULOUSE, 8, 12)));

        for (Intervalle<LocalDateTime> c : demandes) {
            assertFalse(c.getDebut().isBefore(at(9)));
        }
        assertFalse(demandes.isEmpty());
    }

    @Test
    void shouldStillBlockPatientOccupationWhenCapacityAccepts() {
        ProfilPatient patient = patient();
        patient.ajouterOccupation(slot(9, 10));

        Recommendation etape = plannerAvecCapacite((m, s, c) -> true, offre(10, 1))
                .planOrdonne(patient, demande(true, specialite(1))).get().getEtapes().get(0);

        assertEquals(at(10), etape.getCreneau().getDebut());
    }

    @Test
    void shouldUseCapacityWhenReplanningAndReplacing() {
        ControleCapacite pasA9h = (m, s, c) -> !c.getDebut().equals(at(9));
        ParcoursPlanner planner = plannerAvecCapacite(pasA9h, offre(10, 1), offre(11, 1));
        Parcours parcours = planner.planOrdonne(patient(), demande(true, specialite(1))).get();
        assertEquals(at(10), parcours.getEtapes().get(0).getCreneau().getDebut());

        Recommendation replanned = planner.replanEtape(parcours, 1).get();
        assertEquals(at(10), replanned.getCreneau().getDebut());
        assertEquals(10, replanned.getOffre().getMedecinId());

        Recommendation replaced = planner.remplacerPraticien(parcours, 1).get();
        assertEquals(11, replaced.getOffre().getMedecinId());
        assertEquals(at(10), replaced.getCreneau().getDebut());
    }

    @Test
    void shouldLeavePathwayUnchangedWhenCapacityFailsDuringReplacement() {
        java.util.concurrent.atomic.AtomicBoolean enPanne = new java.util.concurrent.atomic.AtomicBoolean(false);
        ControleCapacite fragile = (m, s, c) -> {
            if (enPanne.get()) {
                throw new IllegalStateException("capacity service down");
            }
            return true;
        };
        ParcoursPlanner planner = plannerAvecCapacite(fragile, offre(10, 1), offre(11, 1));
        Parcours parcours = planner.planOrdonne(patient(), demande(true, specialite(1))).get();
        Recommendation avant = parcours.getEtapes().get(0);
        enPanne.set(true);

        assertThrows(IllegalStateException.class, () -> planner.remplacerPraticien(parcours, 1));
        assertSame(avant, parcours.getEtapes().get(0));
    }
}
