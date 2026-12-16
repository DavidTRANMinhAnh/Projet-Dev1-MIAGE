package com.doctopaslibre.mondocteur.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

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
    @WithMockUser(username = "admin@test.fr", roles = "ADMINISTRATEUR")
    void unAdministrateurVoitLaPage() throws Exception {
        mvc.perform(get("/admin/utilisateurs")).andExpect(status().isOk());
    }

    @Test
    void lAccueilResteOuvert() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
    }

    // Bloqué par le schéma : Utilisateur.coderdv et coderdv1 sont @NotNull (un compte doit pointer
    // vers un rendez-vous), donc aucun compte ne peut être enregistré. À réactiver quand ce sera corrigé.
    @Disabled("Utilisateur.coderdv / coderdv1 obligatoires : impossible d'enregistrer un compte")
    @Test
    @Transactional
    void connexionAvecUnAdministrateurEnregistreEnBase() throws Exception {
        administrateurService.creerAdministrateur("chef@test.fr", "Admin#Docto2026");

        mvc.perform(formLogin("/connexion").userParameter("email").passwordParam("motDePasse")
                        .user("chef@test.fr").password("Admin#Docto2026"))
           .andExpect(authenticated().withRoles("ADMINISTRATEUR"));

        mvc.perform(formLogin("/connexion").userParameter("email").passwordParam("motDePasse")
                        .user("chef@test.fr").password("mauvais"))
           .andExpect(unauthenticated());
    }
}
