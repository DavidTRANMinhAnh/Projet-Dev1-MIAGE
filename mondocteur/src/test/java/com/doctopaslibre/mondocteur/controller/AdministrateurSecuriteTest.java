package com.doctopaslibre.mondocteur.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.doctopaslibre.mondocteur.entity.Medecin;
import com.doctopaslibre.mondocteur.entity.Patient;
import com.doctopaslibre.mondocteur.entity.Utilisateur;
import com.doctopaslibre.mondocteur.model.Role;
import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;
import com.doctopaslibre.mondocteur.service.AdministrateurService;

/**
 * Vérifie que /admin est bien protégé, avec la vraie configuration de sécurité
 * et la base H2 de test (src/test/resources/application.properties).
 */
@SpringBootTest
@AutoConfigureMockMvc
class AdministrateurSecuriteTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private AdministrateurService administrateurService;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void unVisiteurEstRenvoyeVersLaConnexion() throws Exception {
        mvc.perform(get("/admin/utilisateurs"))
           .andExpect(status().is3xxRedirection())
           .andExpect(redirectedUrl("/connexion"));
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void unPatientEstRefuse() throws Exception {
        mvc.perform(get("/admin/utilisateurs")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void unPatientNePeutPasCreerDAdministrateur() throws Exception {
        mvc.perform(post("/admin/administrateurs").with(csrf())
                        .param("email", "pirate@test.fr").param("motDePasse", "Pirate#Docto2026"))
           .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@test.fr", roles = "ADMINISTRATEUR")
    void uneActionAdminSansJetonCsrfEstRefusee() throws Exception {
        mvc.perform(post("/admin/administrateurs")
                        .param("email", "pirate@test.fr").param("motDePasse", "Pirate#Docto2026"))
           .andExpect(status().isForbidden());
    }

    @Test
    void unVisiteurNAccedePasAuxDisponibilites() throws Exception {
        mvc.perform(get("/patient/disponibilites"))
           .andExpect(redirectedUrl("/connexion"));
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void unPatientVoitSonEspaceEtLeLienDepuisLAccueil() throws Exception {
        mvc.perform(get("/patient")).andExpect(status().isOk());
        mvc.perform(get("/")).andExpect(content().string(containsString("href=\"/patient\"")));
    }

    @Test
    @WithMockUser(roles = "MEDECIN")
    void unMedecinNAccedePasALEspacePatient() throws Exception {
        mvc.perform(get("/patient")).andExpect(status().isForbidden());
        mvc.perform(get("/medecin")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "MODERATEUR")
    void unModerateurVoitSonEspace() throws Exception {
        mvc.perform(get("/moderateur")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "LABORATOIRE")
    void unLaboratoireVoitSonEspace() throws Exception {
        mvc.perform(get("/laboratoire")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin@test.fr", roles = "ADMINISTRATEUR")
    void unAdministrateurVoitLaPage() throws Exception {
        mvc.perform(get("/admin/utilisateurs")).andExpect(status().isOk());
    }

    @Test
    void unVisiteurVoitLaPageDeConnexion() throws Exception {
        mvc.perform(get("/connexion")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "patient@test.fr", roles = "PATIENT")
    void unPatientDejaConnecteNeRevoitPasLaConnexion() throws Exception {
        mvc.perform(get("/connexion")).andExpect(redirectedUrl("/"));
    }

    @Test
    @WithMockUser(username = "admin@test.fr", roles = "ADMINISTRATEUR")
    void unAdminDejaConnecteEstRenvoyeVersLAdministration() throws Exception {
        mvc.perform(get("/connexion")).andExpect(redirectedUrl("/admin/utilisateurs"));
    }

    @Test
    @WithMockUser(username = "patient@test.fr", roles = "PATIENT")
    void lAccueilAfficheLaDeconnexionQuandOnEstConnecte() throws Exception {
        mvc.perform(get("/"))
           .andExpect(status().isOk())
           .andExpect(content().string(containsString("Se déconnecter")))
           .andExpect(content().string(not(containsString("Se connecter"))));
    }

    @Test
    void lAccueilResteOuvert() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
    }

    @Test
    @Transactional
    void connexionAvecUnAdministrateurEnregistreEnBase() throws Exception {
        administrateurService.creerAdministrateur("chef@test.fr", "Admin#Docto2026");

        mvc.perform(formLogin("/connexion").userParameter("email").passwordParam("motDePasse")
                        .user("chef@test.fr").password("Admin#Docto2026"))
           .andExpect(authenticated().withRoles("ADMINISTRATEUR"))
           .andExpect(redirectedUrl("/admin/utilisateurs")); // un admin arrive sur l'administration

        mvc.perform(formLogin("/connexion").userParameter("email").passwordParam("motDePasse")
                        .user("chef@test.fr").password("mauvais"))
           .andExpect(unauthenticated());
    }

    private void enregistrer(Integer code, String email, String role, String prenom, String nom) {
        Utilisateur u = Utilisateur.nouveau(Role.valueOf(role));
        u.setId(code);
        u.setAdressemail(email);
        u.setPrenom(prenom);
        u.setNom(nom);
        utilisateurRepository.save(u);
    }

    @Test
    @Transactional
    @WithMockUser(username = "camille@test.fr", roles = "PATIENT")
    void lEnteteAfficheLePrenomEtLeNom() throws Exception {
        enregistrer(600, "camille@test.fr", "PATIENT", "Camille", "Durand");
        mvc.perform(get("/"))
           .andExpect(content().string(containsString("Camille Durand")))
           .andExpect(content().string(containsString("appelez le")));
    }

    @Test
    @Transactional
    @WithMockUser(username = "medecin@test.fr", roles = "MEDECIN")
    void unMedecinVoitSonAgenda() throws Exception {
        enregistrer(601, "medecin@test.fr", "MEDECIN", null, null);
        mvc.perform(get("/medecin/agenda"))
           .andExpect(status().isOk())
           .andExpect(content().string(containsString("Mes vacances")));
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void unPatientNAccedePasALAgendaMedecin() throws Exception {
        mvc.perform(get("/medecin/agenda")).andExpect(status().isForbidden());
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin@test.fr", roles = "ADMINISTRATEUR")
    void unAdministrateurModifieLesInformationsDUnCompte() throws Exception {
        enregistrer(602, "ancien@test.fr", "PATIENT", null, null);
        mvc.perform(get("/admin/utilisateurs/602/modifier"))
           .andExpect(status().isOk())
           .andExpect(content().string(containsString("Numéro Sécurité Sociale")))
           .andExpect(content().string(containsString("Date de naissance")))
           .andExpect(content().string(not(containsString("Numéro RPPS")))); // compte patient
        mvc.perform(post("/admin/utilisateurs/602/modifier").with(csrf())
                        .param("prenom", "Léa").param("nom", "Martin")
                        .param("adressemail", "nouveau@test.fr").param("abonement", "SANTE_PLUS")
                        .param("role", "ADMINISTRATEUR")) // doit être ignoré
           .andExpect(redirectedUrl("/admin/utilisateurs"));

        Utilisateur modifie = utilisateurRepository.findById(602).orElseThrow();
        org.junit.jupiter.api.Assertions.assertEquals("Martin", modifie.getNom());
        org.junit.jupiter.api.Assertions.assertEquals("nouveau@test.fr", modifie.getAdressemail());
        org.junit.jupiter.api.Assertions.assertEquals("PATIENT", modifie.getRole());

        // La liste affiche l'identifiant du prototype et l'abonnement (patient seulement)
        mvc.perform(get("/admin/utilisateurs"))
           .andExpect(status().isOk())
           .andExpect(content().string(containsString("PAT-602")))
           .andExpect(content().string(containsString("SANTE_PLUS")));
    }

    // ----- Inscription -----

    @Test
    void unVisiteurVoitLesDeuxPortailsDInscriptionEtLesCgu() throws Exception {
        mvc.perform(get("/inscription")).andExpect(status().isOk());
        mvc.perform(get("/inscription/professionnel"))
           .andExpect(status().isOk())
           .andExpect(content().string(containsString("Numéro RPPS")));
        mvc.perform(get("/cgu")).andExpect(status().isOk());
    }

    @Test
    @Transactional
    void sInscrireSansAccepterLesCguEstRefuse() throws Exception {
        mvc.perform(post("/inscription").with(csrf())
                        .param("prenom", "Camille").param("nom", "Durand").param("email", "sanscgu@test.fr")
                        .param("motDePasse", "Patient#Docto2026").param("confirmation", "Patient#Docto2026"))
           .andExpect(status().isOk())
           .andExpect(content().string(containsString("conditions générales")));
        org.junit.jupiter.api.Assertions.assertFalse(utilisateurRepository.existsByAdressemailIgnoreCase("sanscgu@test.fr"));
    }

    @Test
    @Transactional
    void unPatientSInscritPuisSeConnecte() throws Exception {
        mvc.perform(post("/inscription").with(csrf())
                        .param("prenom", "Camille").param("nom", "Durand").param("dateNaissance", "1990-05-17")
                        .param("email", "nouveau.patient@test.fr")
                        .param("motDePasse", "Patient#Docto2026").param("confirmation", "Patient#Docto2026")
                        .param("cgu", "true"))
           .andExpect(redirectedUrl("/connexion?inscrit"));

        mvc.perform(formLogin("/connexion").userParameter("email").passwordParam("motDePasse")
                        .user("nouveau.patient@test.fr").password("Patient#Docto2026"))
           .andExpect(authenticated().withRoles("PATIENT"));
    }

    @Test
    @Transactional
    void lePortailProNeDonneJamaisLeRoleAdministrateur() throws Exception {
        mvc.perform(post("/inscription/professionnel").with(csrf())
                        .param("role", "ADMINISTRATEUR")
                        .param("prenom", "Pirate").param("nom", "Pirate").param("email", "pirate.pro@test.fr")
                        .param("motDePasse", "Pirate#Docto2026").param("confirmation", "Pirate#Docto2026")
                        .param("cgu", "true"))
           .andExpect(status().isOk());
        org.junit.jupiter.api.Assertions.assertFalse(utilisateurRepository.existsByAdressemailIgnoreCase("pirate.pro@test.fr"));
    }

    @Test
    @Transactional
    void unMedecinSInscritAvecSonNumeroRpps() throws Exception {
        mvc.perform(post("/inscription/professionnel").with(csrf())
                        .param("role", "MEDECIN").param("numeroRpps", "10101010101")
                        .param("prenom", "Paul").param("nom", "Martin").param("email", "dr.martin@test.fr")
                        .param("motDePasse", "Medecin#Docto2026").param("confirmation", "Medecin#Docto2026")
                        .param("cgu", "true"))
           .andExpect(redirectedUrl("/connexion?inscrit&medecin"));
        Utilisateur medecin = utilisateurRepository.findByAdressemailIgnoreCase("dr.martin@test.fr").orElseThrow();
        org.junit.jupiter.api.Assertions.assertEquals("MEDECIN", medecin.getRole());
        org.junit.jupiter.api.Assertions.assertEquals("10101010101", ((Medecin) medecin).getNumeroRpps());
    }

    @Test
    @Transactional
    void unPatientConnecteRevientALAccueil() throws Exception {
        Utilisateur patient = new Patient();
        patient.setId(500);
        patient.setAdressemail("patient@test.fr");
        patient.setMdp(passwordEncoder.encode("Patient#Docto2026"));
        utilisateurRepository.save(patient);

        mvc.perform(formLogin("/connexion").userParameter("email").passwordParam("motDePasse")
                        .user("patient@test.fr").password("Patient#Docto2026"))
           .andExpect(authenticated().withRoles("PATIENT"))
           .andExpect(redirectedUrl("/"));
    }
}
