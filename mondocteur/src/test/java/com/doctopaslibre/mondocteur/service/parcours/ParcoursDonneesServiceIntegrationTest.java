package com.doctopaslibre.mondocteur.service.parcours;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.doctopaslibre.mondocteur.entity.Diplomer;
import com.doctopaslibre.mondocteur.entity.DiplomerId;
import com.doctopaslibre.mondocteur.entity.Disponibilite;
import com.doctopaslibre.mondocteur.entity.Document;
import com.doctopaslibre.mondocteur.entity.Lieu;
import com.doctopaslibre.mondocteur.entity.Pratique;
import com.doctopaslibre.mondocteur.entity.PratiqueId;
import com.doctopaslibre.mondocteur.entity.Rendezvous;
import com.doctopaslibre.mondocteur.entity.Specialite;
import com.doctopaslibre.mondocteur.entity.Patient;
import com.doctopaslibre.mondocteur.entity.Medecin;
import com.doctopaslibre.mondocteur.entity.Utilisateur;
import com.doctopaslibre.mondocteur.model.parcours.OffrePraticien;
import com.doctopaslibre.mondocteur.model.planification.Intervalle;
import com.doctopaslibre.mondocteur.repository.DiplomerRepository;
import com.doctopaslibre.mondocteur.repository.DisponibiliteRepository;
import com.doctopaslibre.mondocteur.repository.DocumentRepository;
import com.doctopaslibre.mondocteur.repository.LieuRepository;
import com.doctopaslibre.mondocteur.repository.PratiqueRepository;
import com.doctopaslibre.mondocteur.repository.RendezvousRepository;
import com.doctopaslibre.mondocteur.repository.SpecialiteRepository;
import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;

/**
 * Wiring test against the real team repositories (in-memory H2 of the team test
 * configuration): checks that the adapter reads real JPA entities, including their
 * lazy relations. Fictional data, identifiers chosen to avoid other tests.
 */
@SpringBootTest
class ParcoursDonneesServiceIntegrationTest {

    @Autowired
    private ParcoursDonneesService service;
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
    private RendezvousRepository rendezvousRepository;
    @Autowired
    private DocumentRepository documentRepository;
    @Autowired
    private DiplomerRepository diplomerRepository;

    @Test
    void shouldReadOffersAndOccupationFromTheRealRepositories() {
        Utilisateur medecin = new Medecin();
        medecin.setId(9001);
        utilisateurRepository.save(medecin);
        Utilisateur patient = new Patient();
        patient.setId(9002);
        utilisateurRepository.save(patient);
        Specialite cardio = new Specialite();
        cardio.setId(9001);
        specialiteRepository.save(cardio);

        PratiqueId pratiqueId = new PratiqueId();
        pratiqueId.setCode(9001);
        pratiqueId.setCodespe(9001);
        Pratique pratique = new Pratique();
        pratique.setId(pratiqueId);
        pratique.setCode(medecin);
        pratique.setCodespe(cardio);
        pratiqueRepository.save(pratique);

        Lieu lieu = new Lieu();
        lieu.setId(9001);
        lieu.setLatitude("43.6045");
        lieu.setLongitude("1.4440");
        lieuRepository.save(lieu);

        LocalDate lundi = LocalDate.of(2027, 1, 11);
        Disponibilite dispo = new Disponibilite();
        dispo.setId(9001);
        dispo.setJoursemaine("Lundi");
        dispo.setHeuredebut(LocalTime.of(9, 0));
        dispo.setHeurefin(LocalTime.of(12, 0));
        dispo.setCodelieu(lieu);
        dispo.setCode1(medecin);
        dispo.setCodespe(cardio);
        disponibiliteRepository.save(dispo);

        Rendezvous rdv = new Rendezvous();
        rdv.setId(9001);
        rdv.setDater(lundi);
        rdv.setHeured(LocalTime.of(9, 0));
        rdv.setDuree(30);
        rdv.setCodelieu(lieu);
        rdv.setCodePersonnelsante(medecin);
        rdv.setCodePatien(patient);
        rdv.setCodespe(cardio);
        rendezvousRepository.save(rdv);

        List<OffrePraticien> offres = service.chargerOffres(List.of(cardio), lundi, lundi.plusDays(1));

        OffrePraticien offre = null;
        for (OffrePraticien candidate : offres) {
            if (candidate.getMedecinId() == 9001) {
                offre = candidate;
            }
        }
        assertNotNull(offre);
        assertEquals(1, offre.getDisponibles().size());
        assertTrue(offre.getLieuDuCreneau(new Intervalle<>(lundi.atTime(9, 0), lundi.atTime(9, 30))).isPresent());
        assertTrue(offre.estOccupe(new Intervalle<>(lundi.atTime(9, 0), lundi.atTime(9, 30))));
        assertFalse(offre.estOccupe(new Intervalle<>(lundi.atTime(10, 0), lundi.atTime(10, 30))));
        assertFalse(offre.isVerifie());
        assertTrue(service.construireProfilPatient(9002, null, null).getDisponibilites().isEmpty());
    }

    @Test
    void shouldReadVerificationFromTheRealDiplomaDocuments() {
        Utilisateur medecin = new Medecin();
        medecin.setId(9101);
        utilisateurRepository.save(medecin);
        Document document = new Document();
        document.setId(9101);
        document.setVerifier(true);
        documentRepository.save(document);
        DiplomerId id = new DiplomerId();
        id.setCode(9101);
        id.setId(9101);
        Diplomer diplome = new Diplomer();
        diplome.setId(id);
        diplome.setCode(medecin);
        diplome.setId1(document);
        diplomerRepository.save(diplome);

        assertTrue(service.estVerifie(9101));
        assertFalse(service.estVerifie(9102));
    }
}
