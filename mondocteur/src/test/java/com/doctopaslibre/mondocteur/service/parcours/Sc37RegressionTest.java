package com.doctopaslibre.mondocteur.service.parcours;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.doctopaslibre.mondocteur.entity.Diplomer;
import com.doctopaslibre.mondocteur.entity.Disponibilite;
import com.doctopaslibre.mondocteur.entity.Disponibilitepatient;
import com.doctopaslibre.mondocteur.entity.Document;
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
import com.doctopaslibre.mondocteur.model.parcours.Recommendation;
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
 * SC-3.7 regression (H6), from team entities: team entities → ParcoursDonneesService →
 * ParcoursPlanner.replanEtape.
 *
 * This is an adapter-to-planner regression, not a complete ParcoursService workflow:
 * SC-3.7 is an unordered pathway and ParcoursService refuses unordered requests
 * (unordered planning is not implemented). As in the original scenario, the two
 * proposed steps already exist; only step 1 is replanned.
 *
 * Duration: the adapter builds every offer with the provisional 30-minute slot (D3, the
 * team has no duration per specialty), so the new surgery slot is 09:00-09:30. The
 * original Lot 3 scenario used 60-minute surgery slots (09:00-10:00); the start time and
 * the preserved cardiology step are the same.
 */
class Sc37RegressionTest {

    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");
    private static final Clock HORLOGE = Clock.fixed(
            LocalDateTime.of(2027, 1, 11, 8, 0).atZone(PARIS).toInstant(), PARIS);
    private static final LocalDate JEUDI_14 = LocalDate.of(2027, 1, 14);
    private static final LocalDate MARDI_12 = LocalDate.of(2027, 1, 12);
    private static final int PATIENT = 19;
    private static final int CHIRURGIEN = 24;
    private static final int CARDIOLOGUE = 18;
    private static final int CHIRURGIE = 4;
    private static final int CARDIOLOGIE = 2;

    private ParcoursDonneesService donnees;
    private Specialite chirurgie;
    private Specialite cardiologie;

    @BeforeEach
    void setUp() {
        UtilisateurRepository utilisateurs = mock(UtilisateurRepository.class);
        SpecialiteRepository specialites = mock(SpecialiteRepository.class);
        PratiqueRepository pratiques = mock(PratiqueRepository.class);
        DisponibiliteRepository disponibilites = mock(DisponibiliteRepository.class);
        DisponibilitepatientRepository disponibilitesPatient = mock(DisponibilitepatientRepository.class);
        IndisponibiliteRepository indisponibilites = mock(IndisponibiliteRepository.class);
        DiplomerRepository diplomes = mock(DiplomerRepository.class);
        RendezvousRepository rendezvous = mock(RendezvousRepository.class);
        donnees = new ParcoursDonneesService(utilisateurs, specialites, pratiques, disponibilites,
                disponibilitesPatient, indisponibilites, diplomes, rendezvous);

        // pat-19 and the two practitioners (fictional)
        Utilisateur patient = utilisateur(PATIENT);
        Utilisateur chirurgien = utilisateur(CHIRURGIEN);
        Utilisateur cardiologue = utilisateur(CARDIOLOGUE);
        Utilisateur autrePatient = utilisateur(99);
        when(utilisateurs.findAll()).thenReturn(List.of(patient, chirurgien, cardiologue, autrePatient));

        chirurgie = specialite(CHIRURGIE);
        cardiologie = specialite(CARDIOLOGIE);
        when(specialites.findById(CHIRURGIE)).thenReturn(Optional.of(chirurgie));
        when(specialites.findById(CARDIOLOGIE)).thenReturn(Optional.of(cardiologie));
        when(pratiques.findAll()).thenReturn(List.of(
                pratique(chirurgien, chirurgie), pratique(cardiologue, cardiologie)));

        // available Monday to Friday 08:00-18:00
        List<Disponibilitepatient> semaine = new ArrayList<>();
        for (String jour : List.of("Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi")) {
            Disponibilitepatient d = new Disponibilitepatient();
            d.setId(semaine.size() + 1);
            d.setCode1(patient);
            d.setJoursemaine(jour);
            d.setHeuredebut(LocalTime.of(8, 0));
            d.setHeurefin(LocalTime.of(18, 0));
            semaine.add(d);
        }
        when(disponibilitesPatient.findAll()).thenReturn(semaine);

        // pra-f-surg: 14 January 08:00-12:00; pra-f-card-in: 12 January 14:00-15:00
        when(disponibilites.findAll()).thenReturn(List.of(
                fenetre(1, chirurgien, chirurgie, JEUDI_14, 8, 12, lieu(1, "43.830507", "1.3896")),
                fenetre(2, cardiologue, cardiologie, MARDI_12, 14, 15, lieu(2, "43.928533", "1.3896"))));

        // both practitioners verified (provisional rule D1)
        when(diplomes.findAll()).thenReturn(List.of(diplome(chirurgien, 1), diplome(cardiologue, 2)));

        // apt-sc37: another patient has taken the surgeon's 08:00-09:00
        Rendezvous rdv = new Rendezvous();
        rdv.setId(1);
        rdv.setCodePatien(autrePatient);
        rdv.setCodePersonnelsante(chirurgien);
        rdv.setCodespe(chirurgie);
        rdv.setDater(JEUDI_14);
        rdv.setHeured(LocalTime.of(8, 0));
        rdv.setDuree(60);
        when(rendezvous.findAll()).thenReturn(List.of(rdv));
    }

    // ------------------------------------------------------------------ fixtures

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

    private static Lieu lieu(int id, String latitude, String longitude) {
        Lieu l = new Lieu();
        l.setId(id);
        l.setLatitude(latitude);
        l.setLongitude(longitude);
        return l;
    }

    private static Disponibilite fenetre(int id, Utilisateur medecin, Specialite spe, LocalDate date,
                                         int debut, int fin, Lieu lieu) {
        Disponibilite d = new Disponibilite();
        d.setId(id);
        d.setCode1(medecin);
        d.setCodespe(spe);
        d.setDated(date);
        d.setHeuredebut(LocalTime.of(debut, 0));
        d.setHeurefin(LocalTime.of(fin, 0));
        d.setCodelieu(lieu);
        return d;
    }

    private static Diplomer diplome(Utilisateur medecin, int documentId) {
        Document document = new Document();
        document.setId(documentId);
        document.setVerifier(true);
        Diplomer diplome = new Diplomer();
        diplome.setCode(medecin);
        diplome.setId1(document);
        return diplome;
    }

    private static OffrePraticien offreDe(List<OffrePraticien> offres, int medecinId) {
        for (OffrePraticien offre : offres) {
            if (offre.getMedecinId() == medecinId) {
                return offre;
            }
        }
        throw new IllegalStateException("offer not found");
    }

    /** The pathway as proposed before apt-sc37 was booked (unordered, 2 PROPOSED steps). */
    private Parcours parcoursPropose(ProfilPatient profil, List<OffrePraticien> offres) {
        DemandeParcours demande = donnees.construireDemande(List.of(CHIRURGIE, CARDIOLOGIE), false);
        Parcours parcours = new Parcours("pwy-sc37", profil, demande, LocalDateTime.of(2027, 1, 10, 18, 0));
        parcours.ajouterEtape(new Recommendation("step-1", parcours, 1, chirurgie,
                offreDe(offres, CHIRURGIEN),
                new Intervalle<>(JEUDI_14.atTime(8, 0), JEUDI_14.atTime(9, 0)),
                Recommendation.Statut.PROPOSED));
        parcours.ajouterEtape(new Recommendation("step-2", parcours, 2, cardiologie,
                offreDe(offres, CARDIOLOGUE),
                new Intervalle<>(MARDI_12.atTime(14, 0), MARDI_12.atTime(14, 30)),
                Recommendation.Statut.PROPOSED));
        return parcours;
    }

    // --------------------------------------------------------------------- tests

    @Test
    void shouldReplanTheSurgeryStepFromTeamEntities() {
        Coordonnees domicile = new Coordonnees(43.8395, 1.3896);
        ProfilPatient profil = donnees.construireProfilPatient(PATIENT, domicile, new Zone(domicile, 10));
        List<OffrePraticien> offres = donnees.chargerOffres(
                List.of(chirurgie, cardiologie), LocalDate.of(2027, 1, 11), LocalDate.of(2027, 1, 18));
        Parcours parcours = parcoursPropose(profil, offres);
        Recommendation etapeCardiologie = parcours.getEtapes().get(1);

        Optional<Recommendation> nouvelle =
                new ParcoursPlanner(offres, HORLOGE, () -> "step-1b").replanEtape(parcours, 1);

        assertTrue(nouvelle.isPresent());
        assertEquals(CHIRURGIEN, nouvelle.get().getOffre().getMedecinId());
        assertEquals(JEUDI_14.atTime(9, 0), nouvelle.get().getCreneau().getDebut());
        assertEquals(JEUDI_14.atTime(9, 30), nouvelle.get().getCreneau().getFin());
        assertEquals(Recommendation.Statut.PROPOSED, nouvelle.get().getStatut());
        assertSame(nouvelle.get(), parcours.getEtapes().get(0));
        assertSame(etapeCardiologie, parcours.getEtapes().get(1));
    }

    @Test
    void shouldLetACapacityHookReopenTheOccupiedSurgerySlot() {
        // mocked capacity decision (no real capacity service exists): one place left at 08:00
        Coordonnees domicile = new Coordonnees(43.8395, 1.3896);
        ProfilPatient profil = donnees.construireProfilPatient(PATIENT, domicile, new Zone(domicile, 10));
        List<OffrePraticien> offres = donnees.chargerOffres(
                List.of(chirurgie, cardiologie), LocalDate.of(2027, 1, 11), LocalDate.of(2027, 1, 18));
        Parcours parcours = parcoursPropose(profil, offres);
        Recommendation etapeCardiologie = parcours.getEtapes().get(1);

        Recommendation nouvelle = new ParcoursPlanner(offres, HORLOGE, () -> "step-1c",
                (medecinId, specialiteId, creneau) -> true).replanEtape(parcours, 1).get();

        assertEquals(JEUDI_14.atTime(8, 0), nouvelle.getCreneau().getDebut());
        assertSame(etapeCardiologie, parcours.getEtapes().get(1));
    }
}
