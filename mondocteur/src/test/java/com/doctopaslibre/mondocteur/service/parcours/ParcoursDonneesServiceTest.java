package com.doctopaslibre.mondocteur.service.parcours;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.doctopaslibre.mondocteur.entity.Diplomer;
import com.doctopaslibre.mondocteur.entity.Disponibilite;
import com.doctopaslibre.mondocteur.entity.Disponibilitepatient;
import com.doctopaslibre.mondocteur.entity.Document;
import com.doctopaslibre.mondocteur.entity.Indisponibilite;
import com.doctopaslibre.mondocteur.entity.Lieu;
import com.doctopaslibre.mondocteur.entity.Pratique;
import com.doctopaslibre.mondocteur.entity.PratiqueId;
import com.doctopaslibre.mondocteur.entity.Rendezvous;
import com.doctopaslibre.mondocteur.entity.Specialite;
import com.doctopaslibre.mondocteur.entity.Patient;
import com.doctopaslibre.mondocteur.entity.Utilisateur;
import com.doctopaslibre.mondocteur.model.parcours.DemandeParcours;
import com.doctopaslibre.mondocteur.model.parcours.OffrePraticien;
import com.doctopaslibre.mondocteur.model.parcours.Parcours;
import com.doctopaslibre.mondocteur.model.parcours.ParcoursPlanner;
import com.doctopaslibre.mondocteur.model.parcours.ProfilPatient;
import com.doctopaslibre.mondocteur.model.planification.Coordonnees;
import com.doctopaslibre.mondocteur.model.planification.Intervalle;
import com.doctopaslibre.mondocteur.model.planification.Zone;
import com.doctopaslibre.mondocteur.repository.DiplomerRepository;
import com.doctopaslibre.mondocteur.repository.DisponibiliteRepository;
import com.doctopaslibre.mondocteur.repository.DisponibilitepatientRepository;
import com.doctopaslibre.mondocteur.repository.IndisponibiliteRepository;
import com.doctopaslibre.mondocteur.repository.PratiqueRepository;
import com.doctopaslibre.mondocteur.repository.RendezvousRepository;
import com.doctopaslibre.mondocteur.repository.SpecialiteRepository;
import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;

/**
 * H4 tests: the repositories are mocked, all data is fictional. The mocks return
 * empty lists by default, so each test only declares the data it needs.
 */
class ParcoursDonneesServiceTest {

    // 2027-01-11 is a Monday
    private static final LocalDate LUNDI = LocalDate.of(2027, 1, 11);
    private static final LocalDate LUNDI_SUIVANT = LUNDI.plusDays(7);
    private static final int PATIENT = 1;
    private static final int MEDECIN = 10;
    private static final int CARDIO = 1;
    private static final int DERMATO = 2;

    private UtilisateurRepository utilisateurRepository;
    private SpecialiteRepository specialiteRepository;
    private PratiqueRepository pratiqueRepository;
    private DisponibiliteRepository disponibiliteRepository;
    private DisponibilitepatientRepository disponibilitepatientRepository;
    private IndisponibiliteRepository indisponibiliteRepository;
    private DiplomerRepository diplomerRepository;
    private RendezvousRepository rendezvousRepository;
    private ParcoursDonneesService service;

    private Utilisateur patient;
    private Utilisateur medecin;
    private Specialite cardio;
    private Specialite dermato;

    @BeforeEach
    void setUp() {
        utilisateurRepository = mock(UtilisateurRepository.class);
        specialiteRepository = mock(SpecialiteRepository.class);
        pratiqueRepository = mock(PratiqueRepository.class);
        disponibiliteRepository = mock(DisponibiliteRepository.class);
        disponibilitepatientRepository = mock(DisponibilitepatientRepository.class);
        indisponibiliteRepository = mock(IndisponibiliteRepository.class);
        diplomerRepository = mock(DiplomerRepository.class);
        rendezvousRepository = mock(RendezvousRepository.class);
        service = new ParcoursDonneesService(utilisateurRepository, specialiteRepository,
                pratiqueRepository, disponibiliteRepository, disponibilitepatientRepository,
                indisponibiliteRepository, diplomerRepository, rendezvousRepository);

        patient = utilisateur(PATIENT);
        medecin = utilisateur(MEDECIN);
        cardio = specialite(CARDIO);
        dermato = specialite(DERMATO);
        when(utilisateurRepository.findAll()).thenReturn(List.of(patient, medecin));
    }

    // ---------------------------------------------------------------- fixtures

    private static Utilisateur utilisateur(int id) {
        Utilisateur u = new Patient();
        u.setId(id);
        return u;
    }

    private static Specialite specialite(int id) {
        Specialite s = new Specialite();
        s.setId(id);
        return s;
    }

    private static Pratique pratique(Utilisateur medecin, Specialite specialite) {
        PratiqueId id = new PratiqueId();
        id.setCode(medecin.getId());
        id.setCodespe(specialite.getId());
        Pratique p = new Pratique();
        p.setId(id);
        p.setCode(medecin);
        p.setCodespe(specialite);
        return p;
    }

    private static Lieu lieu(String latitude, String longitude) {
        Lieu l = new Lieu();
        l.setId(1);
        l.setLatitude(latitude);
        l.setLongitude(longitude);
        return l;
    }

    private Disponibilite dispoMedecin(Specialite spe, LocalDate date, String jour, int debut, int fin, Lieu lieu) {
        Disponibilite d = new Disponibilite();
        d.setId(1);
        d.setCode1(medecin);
        d.setCodespe(spe);
        d.setDated(date);
        d.setJoursemaine(jour);
        d.setHeuredebut(LocalTime.of(debut, 0));
        d.setHeurefin(LocalTime.of(fin, 0));
        d.setCodelieu(lieu);
        return d;
    }

    private Disponibilitepatient dispoPatient(LocalDate date, String jour, int debut, int fin) {
        Disponibilitepatient d = new Disponibilitepatient();
        d.setId(1);
        d.setCode1(patient);
        d.setDated(date);
        d.setJoursemaine(jour);
        d.setHeuredebut(LocalTime.of(debut, 0));
        d.setHeurefin(LocalTime.of(fin, 0));
        return d;
    }

    private Rendezvous rdv(Utilisateur pat, Utilisateur med, Specialite spe, LocalDate date, int heure, Integer duree) {
        Rendezvous r = new Rendezvous();
        r.setId(1);
        r.setCodePatien(pat);
        r.setCodePersonnelsante(med);
        r.setCodespe(spe);
        r.setDater(date);
        r.setHeured(LocalTime.of(heure, 0));
        r.setDuree(duree);
        return r;
    }

    private static Intervalle<LocalDateTime> creneau(LocalDate date, int debut, int fin) {
        return new Intervalle<>(date.atTime(debut, 0), date.atTime(fin, 0));
    }

    private OffrePraticien uneOffre() {
        when(pratiqueRepository.findAll()).thenReturn(List.of(pratique(medecin, cardio)));
        return service.chargerOffres(List.of(cardio), LUNDI, LUNDI_SUIVANT.plusDays(1)).get(0);
    }

    private Document document(Boolean verifier) {
        Document d = new Document();
        d.setId(1);
        d.setVerifier(verifier);
        return d;
    }

    private Diplomer diplome(Utilisateur u, Document d) {
        Diplomer dip = new Diplomer();
        dip.setCode(u);
        dip.setId1(d);
        return dip;
    }

    // ------------------------------------------------------- 1. patient profile

    @Test
    void shouldBuildPatientProfileFromUser() {
        Coordonnees position = new Coordonnees(43.6, 1.44);
        Zone zone = new Zone(position, 10);

        ProfilPatient profil = service.construireProfilPatient(PATIENT, position, zone);

        assertSame(patient, profil.getUtilisateur());
        assertSame(position, profil.getLieu());
        assertTrue(profil.getZonePreferee().isPresent());
    }

    @Test
    void shouldKeepPositionAndZoneUnknownWhenCallerHasNone() {
        ProfilPatient profil = service.construireProfilPatient(PATIENT, null, null);

        assertNull(profil.getLieu());
        assertTrue(profil.getZonePreferee().isEmpty());
    }

    @Test
    void shouldRejectUnknownPatient() {
        assertThrows(IllegalArgumentException.class, () -> service.construireProfilPatient(99, null, null));
        assertThrows(IllegalArgumentException.class, () -> service.construireProfilPatient(null, null, null));
    }

    // -------------------------------------------------- 2. patient availability

    @Test
    void shouldMapWeeklyPatientAvailability() {
        when(disponibilitepatientRepository.findAll()).thenReturn(List.of(dispoPatient(null, "Lundi", 9, 12)));

        ProfilPatient profil = service.construireProfilPatient(PATIENT, null, null);

        assertTrue(profil.estDisponible(creneau(LUNDI, 9, 10)));
        assertTrue(profil.estDisponible(creneau(LUNDI_SUIVANT, 10, 12)));
        assertFalse(profil.estDisponible(creneau(LUNDI, 12, 13)));
        assertFalse(profil.estDisponible(creneau(LUNDI.plusDays(1), 9, 10)));
    }

    @Test
    void shouldMapDatedPatientAvailabilityAsOneTimeWindow() {
        when(disponibilitepatientRepository.findAll()).thenReturn(List.of(dispoPatient(LUNDI, null, 9, 12)));

        ProfilPatient profil = service.construireProfilPatient(PATIENT, null, null);

        assertTrue(profil.estDisponible(creneau(LUNDI, 9, 10)));
        assertFalse(profil.estDisponible(creneau(LUNDI_SUIVANT, 9, 10)));
    }

    @Test
    void shouldIgnoreAvailabilityOfAnotherPatient() {
        Disponibilitepatient autre = dispoPatient(null, "Lundi", 9, 12);
        autre.setCode1(utilisateur(2));
        when(disponibilitepatientRepository.findAll()).thenReturn(List.of(autre));

        assertFalse(service.construireProfilPatient(PATIENT, null, null)
                .estDisponible(creneau(LUNDI, 9, 10)));
    }

    @Test
    void shouldSkipPatientAvailabilityThatCannotBeRead() {
        Disponibilitepatient sansDebut = dispoPatient(null, "Lundi", 9, 12);
        sansDebut.setHeuredebut(null);
        Disponibilitepatient horairesInverses = dispoPatient(null, "Lundi", 12, 9);
        Disponibilitepatient jourInconnu = dispoPatient(null, "Someday", 9, 12);
        Disponibilitepatient sansJourNiDate = dispoPatient(null, null, 9, 12);
        when(disponibilitepatientRepository.findAll())
                .thenReturn(List.of(sansDebut, horairesInverses, jourInconnu, sansJourNiDate));

        assertTrue(service.construireProfilPatient(PATIENT, null, null).getDisponibilites().isEmpty());
    }

    @Test
    void shouldAcceptDayNameInAnyCase() {
        when(disponibilitepatientRepository.findAll()).thenReturn(List.of(dispoPatient(null, "  lUNDI ", 9, 12)));

        assertTrue(service.construireProfilPatient(PATIENT, null, null)
                .estDisponible(creneau(LUNDI, 9, 10)));
    }

    // ---------------------------------------------------- 3. patient occupation

    @Test
    void shouldMapPatientAppointmentsToOccupation() {
        when(rendezvousRepository.findAll()).thenReturn(List.of(
                rdv(patient, medecin, cardio, LUNDI, 9, 30),
                rdv(utilisateur(2), medecin, cardio, LUNDI, 14, 30)));

        ProfilPatient profil = service.construireProfilPatient(PATIENT, null, null);

        assertTrue(profil.estOccupe(new Intervalle<>(LUNDI.atTime(9, 10), LUNDI.atTime(9, 20))));
        assertFalse(profil.estOccupe(new Intervalle<>(LUNDI.atTime(9, 30), LUNDI.atTime(10, 0))));
        assertFalse(profil.estOccupe(creneau(LUNDI, 14, 15)));
    }

    @Test
    void shouldSkipAppointmentWithoutUsableDuration() {
        when(rendezvousRepository.findAll()).thenReturn(List.of(
                rdv(patient, medecin, cardio, LUNDI, 9, null),
                rdv(patient, medecin, cardio, LUNDI, 10, 0)));

        assertFalse(service.construireProfilPatient(PATIENT, null, null)
                .estOccupe(creneau(LUNDI, 9, 12)));
    }

    // ------------------------------------------- 4. practitioner offers, specialty

    @Test
    void shouldBuildOneOfferPerRequestedPractitionerSpecialty() {
        Pratique cardiologie = pratique(medecin, cardio);
        Pratique dermatologie = pratique(medecin, dermato);
        when(pratiqueRepository.findAll()).thenReturn(List.of(cardiologie, dermatologie));

        List<OffrePraticien> offres = service.chargerOffres(List.of(cardio), LUNDI, LUNDI_SUIVANT);

        assertEquals(1, offres.size());
        assertSame(cardiologie, offres.get(0).getPratique());
        assertEquals(MEDECIN, offres.get(0).getMedecinId());
        assertTrue(offres.get(0).proposeSpecialite(cardio));
        assertFalse(offres.get(0).proposeSpecialite(dermato));
    }

    @Test
    void shouldBuildOffersForSeveralSpecialties() {
        when(pratiqueRepository.findAll()).thenReturn(List.of(
                pratique(medecin, cardio), pratique(medecin, dermato)));

        assertEquals(2, service.chargerOffres(List.of(cardio, dermato), LUNDI, LUNDI_SUIVANT).size());
    }

    @Test
    void shouldReturnNoOfferWhenNobodyPractisesTheSpecialty() {
        when(pratiqueRepository.findAll()).thenReturn(List.of(pratique(medecin, dermato)));

        assertTrue(service.chargerOffres(List.of(cardio), LUNDI, LUNDI_SUIVANT).isEmpty());
    }

    @Test
    void shouldUseTheProvisionalDefaultSlotDuration() {
        assertEquals(Duration.ofMinutes(30), uneOffre().getDureeCreneau());
    }

    @Test
    void shouldRejectInvalidArgumentsForOffers() {
        assertThrows(IllegalArgumentException.class, () -> service.chargerOffres(null, LUNDI, LUNDI_SUIVANT));
        assertThrows(IllegalArgumentException.class, () -> service.chargerOffres(List.of(cardio), null, LUNDI_SUIVANT));
        assertThrows(IllegalArgumentException.class, () -> service.chargerOffres(List.of(cardio), LUNDI, LUNDI));
    }

    // ------------------------------------------ 5. practitioner availability

    @Test
    void shouldExpandWeeklyAvailabilityOverTheHorizon() {
        when(disponibiliteRepository.findAll()).thenReturn(List.of(dispoMedecin(cardio, null, "Lundi", 9, 12, null)));
        when(pratiqueRepository.findAll()).thenReturn(List.of(pratique(medecin, cardio)));

        // two Mondays: 11 and 18 January (the horizon end is exclusive)
        OffrePraticien offre = service.chargerOffres(List.of(cardio), LUNDI, LUNDI_SUIVANT.plusDays(1)).get(0);
        assertEquals(2, offre.getDisponibles().size());
        assertTrue(offre.estDisponible(creneau(LUNDI, 9, 10)));
        assertTrue(offre.estDisponible(creneau(LUNDI_SUIVANT, 11, 12)));

        OffrePraticien courte = service.chargerOffres(List.of(cardio), LUNDI, LUNDI_SUIVANT).get(0);
        assertEquals(1, courte.getDisponibles().size());
    }

    @Test
    void shouldMapDatedAvailabilityOnlyInsideTheHorizon() {
        when(disponibiliteRepository.findAll()).thenReturn(List.of(
                dispoMedecin(cardio, LUNDI, null, 9, 12, null),
                dispoMedecin(cardio, LUNDI.minusDays(1), null, 9, 12, null),
                dispoMedecin(cardio, LUNDI_SUIVANT, null, 9, 12, null)));
        when(pratiqueRepository.findAll()).thenReturn(List.of(pratique(medecin, cardio)));

        OffrePraticien offre = service.chargerOffres(List.of(cardio), LUNDI, LUNDI_SUIVANT).get(0);

        assertEquals(1, offre.getDisponibles().size());
        assertEquals(LUNDI.atTime(9, 0), offre.getDisponibles().get(0).getPlage().getDebut());
    }

    @Test
    void shouldKeepAvailabilityOfEachSpecialtySeparate() {
        when(disponibiliteRepository.findAll()).thenReturn(List.of(dispoMedecin(dermato, LUNDI, null, 9, 12, null)));

        assertTrue(uneOffre().getDisponibles().isEmpty());
    }

    @Test
    void shouldIgnoreAvailabilityOfAnotherPractitioner() {
        Disponibilite autre = dispoMedecin(cardio, LUNDI, null, 9, 12, null);
        autre.setCode1(utilisateur(11));
        when(disponibiliteRepository.findAll()).thenReturn(List.of(autre));

        assertTrue(uneOffre().getDisponibles().isEmpty());
    }

    @Test
    void shouldSkipPractitionerAvailabilityThatCannotBeRead() {
        Disponibilite inversee = dispoMedecin(cardio, LUNDI, null, 12, 9, null);
        Disponibilite sansJour = dispoMedecin(cardio, null, null, 9, 12, null);
        when(disponibiliteRepository.findAll()).thenReturn(List.of(inversee, sansJour));

        assertTrue(uneOffre().getDisponibles().isEmpty());
    }

    // ------------------------------------------------ 6. / 7. geographical data

    @Test
    void shouldMapLocationOfAvailabilityWindow() {
        when(disponibiliteRepository.findAll()).thenReturn(List.of(
                dispoMedecin(cardio, LUNDI, null, 9, 12, lieu("43.6045", "1.4440"))));

        OffrePraticien offre = uneOffre();

        Coordonnees lieu = offre.getDisponibles().get(0).getLieu();
        assertEquals(43.6045, lieu.getLatitude(), 1e-9);
        assertEquals(1.4440, lieu.getLongitude(), 1e-9);
        assertTrue(offre.getLieuDuCreneau(creneau(LUNDI, 9, 10)).isPresent());
    }

    @Test
    void shouldLeaveLocationUnknownWhenLieuHasNoCoordinates() {
        when(disponibiliteRepository.findAll()).thenReturn(List.of(
                dispoMedecin(cardio, LUNDI, null, 9, 12, lieu(null, null))));

        OffrePraticien offre = uneOffre();

        assertNull(offre.getDisponibles().get(0).getLieu());
        assertTrue(offre.getLieuDuCreneau(creneau(LUNDI, 9, 10)).isEmpty());
    }

    @Test
    void shouldLeaveLocationUnknownWhenThereIsNoLieu() {
        when(disponibiliteRepository.findAll()).thenReturn(List.of(dispoMedecin(cardio, LUNDI, null, 9, 12, null)));

        assertNull(uneOffre().getDisponibles().get(0).getLieu());
    }

    @Test
    void shouldLeaveLocationUnknownWhenCoordinatesAreInvalid() {
        when(disponibiliteRepository.findAll()).thenReturn(List.of(
                dispoMedecin(cardio, LUNDI, null, 9, 12, lieu("north", "1.4")),
                dispoMedecin(cardio, LUNDI, null, 14, 16, lieu("143.6", "1.4"))));

        OffrePraticien offre = uneOffre();

        assertEquals(2, offre.getDisponibles().size());
        assertNull(offre.getDisponibles().get(0).getLieu());
        assertNull(offre.getDisponibles().get(1).getLieu());
    }

    // ------------------------------------------------ 8. practitioner occupation

    @Test
    void shouldMapPractitionerAppointmentsOfTheSameSpecialtyToOccupation() {
        when(rendezvousRepository.findAll()).thenReturn(List.of(
                rdv(patient, medecin, cardio, LUNDI, 9, 30),
                rdv(patient, medecin, dermato, LUNDI, 14, 30),
                rdv(patient, utilisateur(11), cardio, LUNDI, 16, 30)));

        OffrePraticien offre = uneOffre();

        assertTrue(offre.estOccupe(new Intervalle<>(LUNDI.atTime(9, 0), LUNDI.atTime(9, 30))));
        assertFalse(offre.estOccupe(creneau(LUNDI, 14, 15)));
        assertFalse(offre.estOccupe(creneau(LUNDI, 16, 17)));
    }

    /** Rendezvous has no status: every stored appointment is counted (documented limitation). */
    @Test
    void shouldCountEveryStoredAppointmentBecauseThereIsNoStatus() {
        Rendezvous note = rdv(patient, medecin, cardio, LUNDI, 9, 30);
        note.setNote("4");
        note.setPresent("absent");
        when(rendezvousRepository.findAll()).thenReturn(List.of(note));

        assertTrue(uneOffre().estOccupe(creneau(LUNDI, 9, 10)));
    }

    // ---------------------------------------------------- practitioner absence

    @Test
    void shouldMapUnavailabilityWithTimes() {
        when(disponibiliteRepository.findAll()).thenReturn(List.of(dispoMedecin(cardio, LUNDI, null, 9, 12, null)));
        when(indisponibiliteRepository.findAll()).thenReturn(List.of(
                indispo(cardio, LUNDI, LUNDI, LocalTime.of(10, 0), LocalTime.of(11, 0))));

        OffrePraticien offre = uneOffre();

        assertFalse(offre.estLibreDeContraintes(creneau(LUNDI, 10, 11)));
        assertTrue(offre.estLibreDeContraintes(creneau(LUNDI, 9, 10)));
    }

    @Test
    void shouldBlockWholeDaysWhenUnavailabilityHasNoTimes() {
        when(indisponibiliteRepository.findAll()).thenReturn(List.of(indispo(cardio, LUNDI, LUNDI_SUIVANT, null, null)));

        OffrePraticien offre = uneOffre();

        assertFalse(offre.estLibreDeContraintes(creneau(LUNDI, 8, 9)));
        assertFalse(offre.estLibreDeContraintes(creneau(LUNDI_SUIVANT, 17, 18)));
        assertTrue(offre.estLibreDeContraintes(creneau(LUNDI_SUIVANT.plusDays(1), 8, 9)));
    }

    @Test
    void shouldBlockOnlyTheStartDayWhenUnavailabilityHasNoEndDate() {
        when(indisponibiliteRepository.findAll()).thenReturn(List.of(indispo(cardio, LUNDI, null, null, null)));

        OffrePraticien offre = uneOffre();

        assertFalse(offre.estLibreDeContraintes(creneau(LUNDI, 8, 9)));
        assertTrue(offre.estLibreDeContraintes(creneau(LUNDI.plusDays(1), 8, 9)));
    }

    @Test
    void shouldIgnoreUnavailabilityOfAnotherSpecialtyOrWithoutStartDate() {
        when(indisponibiliteRepository.findAll()).thenReturn(List.of(
                indispo(dermato, LUNDI, LUNDI, null, null),
                indispo(cardio, null, null, null, null)));

        assertTrue(uneOffre().estLibreDeContraintes(creneau(LUNDI, 8, 9)));
    }

    private Indisponibilite indispo(Specialite spe, LocalDate debut, LocalDate fin, LocalTime hd, LocalTime hf) {
        Indisponibilite i = new Indisponibilite();
        i.setId(1);
        i.setCode1(medecin);
        i.setCodespe(spe);
        i.setDatedebut(debut);
        i.setDatefin(fin);
        i.setHeuredebut(hd);
        i.setHeurefin(hf);
        return i;
    }

    // -------------------------------------------------------- 9. verification

    @Test
    void shouldVerifyPractitionerWhenAllDocumentsAreVerified() {
        when(diplomerRepository.findAll()).thenReturn(List.of(
                diplome(medecin, document(true)), diplome(medecin, document(true))));

        assertTrue(service.estVerifie(MEDECIN));
    }

    @Test
    void shouldNotVerifyPractitionerWhenOneDocumentIsNotVerified() {
        when(diplomerRepository.findAll()).thenReturn(List.of(
                diplome(medecin, document(true)), diplome(medecin, document(false))));

        assertFalse(service.estVerifie(MEDECIN));
    }

    @Test
    void shouldNotVerifyPractitionerWhenVerificationIsNull() {
        when(diplomerRepository.findAll()).thenReturn(List.of(diplome(medecin, document(null))));

        assertFalse(service.estVerifie(MEDECIN));
    }

    @Test
    void shouldNotVerifyPractitionerWithoutDiploma() {
        assertFalse(service.estVerifie(MEDECIN));
    }

    @Test
    void shouldIgnoreDocumentsOfOtherUsersWhenVerifying() {
        when(diplomerRepository.findAll()).thenReturn(List.of(
                diplome(medecin, document(true)), diplome(utilisateur(11), document(false))));

        assertTrue(service.estVerifie(MEDECIN));
    }

    @Test
    void shouldReportVerificationInTheOffer() {
        when(diplomerRepository.findAll()).thenReturn(List.of(diplome(medecin, document(true))));
        assertTrue(uneOffre().isVerifie());

        when(diplomerRepository.findAll()).thenReturn(List.of(diplome(medecin, document(false))));
        assertFalse(uneOffre().isVerifie());
    }

    // ----------------------------------------------------- 10. prescription

    @Test
    void shouldBuildOrderedRequestFromSpecialtyIds() {
        when(specialiteRepository.findById(CARDIO)).thenReturn(Optional.of(cardio));
        when(specialiteRepository.findById(DERMATO)).thenReturn(Optional.of(dermato));

        DemandeParcours demande = service.construireDemande(List.of(DERMATO, CARDIO), true);

        assertTrue(demande.isOrdonne());
        assertSame(dermato, demande.getOrientations().get(0));
        assertSame(cardio, demande.getOrientations().get(1));
    }

    @Test
    void shouldBuildUnorderedRequest() {
        when(specialiteRepository.findById(CARDIO)).thenReturn(Optional.of(cardio));

        assertFalse(service.construireDemande(List.of(CARDIO), false).isOrdonne());
    }

    @Test
    void shouldRejectUnknownOrNullSpecialtyInRequest() {
        when(specialiteRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.construireDemande(List.of(99), true));
        assertThrows(IllegalArgumentException.class, () -> service.construireDemande(java.util.Arrays.asList(CARDIO, null), true));
        assertThrows(IllegalArgumentException.class, () -> service.construireDemande(null, true));
    }

    // ------------------------------------ 11. adapter + planner (integration)

    @Test
    void shouldFeedTheOrderedPlannerFromTeamData() {
        Coordonnees toulouse = new Coordonnees(43.6045, 1.4440);
        when(specialiteRepository.findById(CARDIO)).thenReturn(Optional.of(cardio));
        when(pratiqueRepository.findAll()).thenReturn(List.of(pratique(medecin, cardio)));
        when(diplomerRepository.findAll()).thenReturn(List.of(diplome(medecin, document(true))));
        when(disponibilitepatientRepository.findAll()).thenReturn(List.of(dispoPatient(null, "Lundi", 9, 12)));
        when(disponibiliteRepository.findAll()).thenReturn(List.of(
                dispoMedecin(cardio, null, "Lundi", 9, 12, lieu("43.6045", "1.4440"))));
        // the first half hour of the practitioner is already taken
        when(rendezvousRepository.findAll()).thenReturn(List.of(
                rdv(utilisateur(2), medecin, cardio, LUNDI, 9, 30)));

        ProfilPatient profil = service.construireProfilPatient(PATIENT, toulouse, new Zone(toulouse, 10));
        List<OffrePraticien> offres = service.chargerOffres(List.of(cardio), LUNDI, LUNDI_SUIVANT);
        DemandeParcours demande = service.construireDemande(List.of(CARDIO), true);

        Clock horloge = Clock.fixed(LUNDI.minusDays(1).atTime(8, 0).atZone(ZoneId.of("UTC")).toInstant(), ZoneId.of("UTC"));
        Optional<Parcours> parcours = new ParcoursPlanner(offres, horloge, () -> "REC-1")
                .planOrdonne(profil, demande);

        assertTrue(parcours.isPresent());
        assertEquals(LUNDI.atTime(9, 30), parcours.get().getEtapes().get(0).getCreneau().getDebut());
    }
}
