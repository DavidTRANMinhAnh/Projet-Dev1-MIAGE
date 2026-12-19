package com.doctopaslibre.mondocteur.service.parcours;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import com.doctopaslibre.mondocteur.entity.Diplomer;
import com.doctopaslibre.mondocteur.entity.DiplomerId;
import com.doctopaslibre.mondocteur.entity.Disponibilite;
import com.doctopaslibre.mondocteur.entity.Disponibilitepatient;
import com.doctopaslibre.mondocteur.entity.Document;
import com.doctopaslibre.mondocteur.entity.Lieu;
import com.doctopaslibre.mondocteur.entity.Pratique;
import com.doctopaslibre.mondocteur.entity.PratiqueId;
import com.doctopaslibre.mondocteur.entity.Specialite;
import com.doctopaslibre.mondocteur.entity.Patient;
import com.doctopaslibre.mondocteur.entity.Medecin;
import com.doctopaslibre.mondocteur.entity.Utilisateur;
import com.doctopaslibre.mondocteur.model.parcours.Recommendation;
import com.doctopaslibre.mondocteur.repository.DiplomerRepository;
import com.doctopaslibre.mondocteur.repository.DisponibiliteRepository;
import com.doctopaslibre.mondocteur.repository.DisponibilitepatientRepository;
import com.doctopaslibre.mondocteur.repository.DocumentRepository;
import com.doctopaslibre.mondocteur.repository.LieuRepository;
import com.doctopaslibre.mondocteur.repository.PratiqueRepository;
import com.doctopaslibre.mondocteur.repository.SpecialiteRepository;
import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;

/**
 * Whole workflow on the real Spring context and the team repositories (H2 in memory),
 * fictional data. No capacity, rating or booking service exists in the team code, so
 * the three optional contracts are absent here. The Spring bean is built through the
 * application constructor (Europe/Paris system clock); the workflow test uses the test
 * constructor with a clock fixed to a Monday and the real data adapter bean.
 */
@SpringBootTest
class ParcoursServiceIntegrationTest {

    // Decision D15: no Clock bean. The fixed clock goes through the test constructor.
    private static final Clock HORLOGE = Clock.fixed(Instant.parse("2026-12-21T08:00:00Z"), ZoneId.of("UTC"));

    @Autowired
    private ApplicationContext context;
    @Autowired
    private ParcoursService serviceSpring;
    @Autowired
    private ParcoursDonneesService donnees;
    @Autowired
    private UtilisateurRepository utilisateurRepository;
    @Autowired
    private SpecialiteRepository specialiteRepository;
    @Autowired
    private PratiqueRepository pratiqueRepository;
    @Autowired
    private LieuRepository lieuRepository;
    @Autowired
    private DisponibiliteRepository disponibiliteRepository;
    @Autowired
    private DisponibilitepatientRepository disponibilitepatientRepository;
    @Autowired
    private DocumentRepository documentRepository;
    @Autowired
    private DiplomerRepository diplomerRepository;

    @Test
    void shouldCreateTheServiceWithoutAnyClockBean() {
        assertEquals(0, context.getBeanNamesForType(Clock.class).length);
        assertNotNull(serviceSpring);
    }

    @Test
    void shouldProposeConfirmAndReportTheMissingBookingServiceOnRealData() {
        ParcoursService service = new ParcoursService(donnees, HORLOGE,
                Optional.empty(), Optional.empty(), Optional.empty());
        Patient patient = new Patient();
        patient.setId(9201);
        patient.setAbonement("SANTE_PLUS");
        utilisateurRepository.save(patient);
        Utilisateur medecin = new Medecin();
        medecin.setId(9202);
        utilisateurRepository.save(medecin);
        Specialite specialite = new Specialite();
        specialite.setId(9201);
        specialiteRepository.save(specialite);

        PratiqueId pratiqueId = new PratiqueId();
        pratiqueId.setCode(9202);
        pratiqueId.setCodespe(9201);
        Pratique pratique = new Pratique();
        pratique.setId(pratiqueId);
        pratique.setCode(medecin);
        pratique.setCodespe(specialite);
        pratiqueRepository.save(pratique);

        Document document = new Document();
        document.setId(9201);
        document.setVerifier(true);
        documentRepository.save(document);
        DiplomerId diplomerId = new DiplomerId();
        diplomerId.setCode(9202);
        diplomerId.setId(9201);
        Diplomer diplome = new Diplomer();
        diplome.setId(diplomerId);
        diplome.setCode(medecin);
        diplome.setId1(document);
        diplomerRepository.save(diplome);

        Lieu lieu = new Lieu();
        lieu.setId(9201);
        lieu.setLatitude("43.6045");
        lieu.setLongitude("1.4440");
        lieuRepository.save(lieu);

        Disponibilite dispoMedecin = new Disponibilite();
        dispoMedecin.setId(9201);
        dispoMedecin.setJoursemaine("Lundi");
        dispoMedecin.setHeuredebut(LocalTime.of(9, 0));
        dispoMedecin.setHeurefin(LocalTime.of(12, 0));
        dispoMedecin.setCodelieu(lieu);
        dispoMedecin.setCode1(medecin);
        dispoMedecin.setCodespe(specialite);
        disponibiliteRepository.save(dispoMedecin);

        Disponibilitepatient dispoPatient = new Disponibilitepatient();
        dispoPatient.setId(9201);
        dispoPatient.setJoursemaine("Lundi");
        dispoPatient.setHeuredebut(LocalTime.of(10, 0));
        dispoPatient.setHeurefin(LocalTime.of(12, 0));
        dispoPatient.setCode1(patient);
        disponibilitepatientRepository.save(dispoPatient);

        PropositionParcours proposition = service.proposerParcours(
                9201, new PrescriptionParcours(List.of(9201), true), null, null);

        assertEquals(PropositionParcours.Statut.PROPOSE, proposition.getStatut());
        assertFalse(proposition.isCapaciteVerifiee());
        Recommendation etape = proposition.getParcours().get().getEtapes().get(0);
        assertEquals(9202, etape.getOffre().getMedecinId());
        assertEquals(LocalDate.of(2026, 12, 21).atTime(10, 0), etape.getCreneau().getDebut());

        service.confirmerParcours(proposition.getParcours().get());
        assertTrue(proposition.getParcours().get().getEtapes().get(0).getStatut()
                == Recommendation.Statut.CONFIRMED);
        assertEquals(ParcoursService.Transmission.SERVICE_RESERVATION_ABSENT,
                service.transmettreAuxReservations(proposition.getParcours().get()));
    }

    @Test
    void shouldRefuseAPatientWithoutSantePlusOnRealData() {
        Utilisateur patient = new Patient();
        patient.setId(9211);
        utilisateurRepository.save(patient);
        Specialite specialite = new Specialite();
        specialite.setId(9211);
        specialiteRepository.save(specialite);

        PropositionParcours proposition = serviceSpring.proposerParcours(
                9211, new PrescriptionParcours(List.of(9211), true), null, null);

        assertEquals(PropositionParcours.Statut.NON_SANTE_PLUS, proposition.getStatut());
    }
}
