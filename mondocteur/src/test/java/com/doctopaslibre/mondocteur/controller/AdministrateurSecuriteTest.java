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

import com.doctopaslibre.mondocteur.entity.Utilisateur;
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
        Utilisateur u = new Utilisateur();
        u.setId(code);
        u.setAdressemail(email);
        u.setRole(role);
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
        mvc.perform(get("/admin/utilisateurs/602/modifier")).andExpect(status().isOk());
        mvc.perform(post("/admin/utilisateurs/602/modifier").with(csrf())
                        .param("prenom", "Léa").param("nom", "Martin")
                        .param("adressemail", "nouveau@test.fr").param("abonement", "SANTE_PLUS")
                        .param("role", "ADMINISTRATEUR")) // doit être ignoré
           .andExpect(redirectedUrl("/admin/utilisateurs"));

        Utilisateur modifie = utilisateurRepository.findById(602).orElseThrow();
        org.junit.jupiter.api.Assertions.assertEquals("Martin", modifie.getNom());
        org.junit.jupiter.api.Assertions.assertEquals("nouveau@test.fr", modifie.getAdressemail());
        org.junit.jupiter.api.Assertions.assertEquals("PATIENT", modifie.getRole());
    }

    @Test
    @Transactional
    void unPatientConnecteRevientALAccueil() throws Exception {
        Utilisateur patient = new Utilisateur();
        patient.setId(500);
        patient.setAdressemail("patient@test.fr");
        patient.setMdp(passwordEncoder.encode("Patient#Docto2026"));
        patient.setRole("PATIENT");
        utilisateurRepository.save(patient);

        mvc.perform(formLogin("/connexion").userParameter("email").passwordParam("motDePasse")
                        .user("patient@test.fr").password("Patient#Docto2026"))
           .andExpect(authenticated().withRoles("PATIENT"))
           .andExpect(redirectedUrl("/"));
    }
}
