package com.doctopaslibre.mondocteur.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.doctopaslibre.mondocteur.entity.Administrateur;
import com.doctopaslibre.mondocteur.entity.Laboratoire;
import com.doctopaslibre.mondocteur.entity.Medecin;
import com.doctopaslibre.mondocteur.entity.Moderateur;
import com.doctopaslibre.mondocteur.entity.Patient;
import com.doctopaslibre.mondocteur.entity.Utilisateur;
import com.doctopaslibre.mondocteur.model.Role;
import com.doctopaslibre.mondocteur.model.StatutVerification;
import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;

import jakarta.persistence.EntityManager;

/**
 * Inscription avec le modèle du prototype (Utilisateur abstraite et ses sous-classes,
 * dans la table utilisateur), sur H2.
 * flush + clear : on relit vraiment la base, pas l'objet gardé en mémoire.
 */
@SpringBootTest
@Transactional
class InscriptionServiceTest {

    private static final String MDP = "Patient#Docto2026";
    private static final LocalDate NAISSANCE = LocalDate.of(1990, 5, 17);

    @Autowired
    private InscriptionService inscriptionService;
    @Autowired
    private AdministrateurService administrateurService;
    @Autowired
    private UtilisateurRepository utilisateurRepository;
    @Autowired
    private EntityManager entityManager;

    private Utilisateur relire(Integer code) {
        entityManager.flush();
        entityManager.clear();
        return utilisateurRepository.findById(code).orElseThrow();
    }

    @Test
    void chaqueRoleDonneSaSousClasseEtSonIdentifiant() {
        assertInstanceOf(Patient.class, Utilisateur.nouveau(Role.PATIENT));
        assertInstanceOf(Medecin.class, Utilisateur.nouveau(Role.MEDECIN));
        assertInstanceOf(Moderateur.class, Utilisateur.nouveau(Role.MODERATEUR));
        assertInstanceOf(Laboratoire.class, Utilisateur.nouveau(Role.LABORATOIRE));
        assertInstanceOf(Administrateur.class, Utilisateur.nouveau(Role.ADMINISTRATEUR));

        Utilisateur moderateur = Utilisateur.nouveau(Role.MODERATEUR);
        moderateur.setId(4);
        assertEquals("MODERATEUR", moderateur.getRole());
        assertEquals("MOD-4", moderateur.getIdentifiant());
    }

    @Test
    void unPatientInscritEstReluCommePatientAvecSaDateEtLesCgu() {
        Utilisateur cree = inscriptionService.inscrire(Role.PATIENT, "Léa", "Martin", NAISSANCE,
                "lea@exemple.fr", MDP, MDP, null, null, true);

        Patient patient = assertInstanceOf(Patient.class, relire(cree.getId()));
        assertEquals(NAISSANCE, patient.getDateNaissance());
        assertTrue(patient.isCguAcceptees());
        assertEquals("SANTE", patient.getAbonement()); // créé en santé (gratuit), comme dans le prototype
        assertEquals("PATIENT", patient.getRole());
        assertEquals("PAT-" + cree.getId(), patient.getIdentifiant());
    }

    @Test
    void unMedecinInscritEstEnAttente() {
        Utilisateur cree = inscriptionService.inscrire(Role.MEDECIN, "Paul", "Durand", null,
                "paul@exemple.fr", MDP, MDP, "123 456 789 01", null, true);

        Medecin medecin = assertInstanceOf(Medecin.class, relire(cree.getId()));
        assertSame(StatutVerification.EN_ATTENTE, medecin.getStatutVerification());
        assertFalse(medecin.estValide());
        assertEquals("12345678901", medecin.getNumeroRpps());
        assertEquals("MED-" + cree.getId(), medecin.getIdentifiant());
    }

    @Test
    void unLaboratoireInscritGardeSaRaisonSociale() {
        Utilisateur cree = inscriptionService.inscrire(Role.LABORATOIRE, "Anne", "Petit", null,
                "labo@exemple.fr", MDP, MDP, null, "  Labo Centre  ", true);

        Laboratoire laboratoire = assertInstanceOf(Laboratoire.class, relire(cree.getId()));
        assertEquals("Labo Centre", laboratoire.getRaisonSociale());
        assertEquals("LAB-" + cree.getId(), laboratoire.getIdentifiant());
    }

    @Test
    void unLaboratoireSansRaisonSocialeEstRefuse() {
        assertThrows(IllegalArgumentException.class, () -> inscriptionService.inscrire(Role.LABORATOIRE,
                "Anne", "Petit", null, "labo@exemple.fr", MDP, MDP, null, " ", true));
        assertFalse(utilisateurRepository.existsByAdressemailIgnoreCase("labo@exemple.fr"));
    }

    @Test
    void unPatientSansDateDeNaissanceOuNeDansLeFuturEstRefuse() {
        assertThrows(IllegalArgumentException.class, () -> inscriptionService.inscrire(Role.PATIENT,
                "Léa", "Martin", null, "lea@exemple.fr", MDP, MDP, null, null, true));
        assertThrows(IllegalArgumentException.class, () -> inscriptionService.inscrire(Role.PATIENT,
                "Léa", "Martin", LocalDate.now().plusDays(1), "lea@exemple.fr", MDP, MDP, null, null, true));
        assertFalse(utilisateurRepository.existsByAdressemailIgnoreCase("lea@exemple.fr"));
    }

    @Test
    void changerLeRoleChangeLaClasseRelue() {
        Utilisateur cree = inscriptionService.inscrire(Role.PATIENT, "Léa", "Martin", NAISSANCE,
                "lea@exemple.fr", MDP, MDP, null, null, true);
        entityManager.flush();

        administrateurService.changerRole(cree.getId(), "MEDECIN", "admin@exemple.fr");

        Medecin relu = assertInstanceOf(Medecin.class, relire(cree.getId()));
        assertEquals("MEDECIN", relu.getRole());
        assertSame(StatutVerification.EN_ATTENTE, relu.getStatutVerification());
    }
}
