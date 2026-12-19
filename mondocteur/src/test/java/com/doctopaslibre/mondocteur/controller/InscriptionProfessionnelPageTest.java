package com.doctopaslibre.mondocteur.controller;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** Inscription professionnelle : le RPPS s'affiche pour un médecin, la raison sociale pour un laboratoire. */
@SpringBootTest
@AutoConfigureMockMvc
class InscriptionProfessionnelPageTest {

    @Autowired private MockMvc mvc;

    // Vrai si la balise d'ouverture du bloc porte l'attribut hidden
    private static boolean cache(String html, String id) {
        return Pattern.compile("<div[^>]*id=\"" + id + "\"[^>]*\\shidden").matcher(html).find();
    }

    @Test
    void parDefautMedecinLeRppsEstVisibleEtLaRaisonSocialeCachee() throws Exception {
        String html = mvc.perform(get("/inscription/professionnel")).andReturn().getResponse().getContentAsString();

        assertTrue(cache(html, "blocRaisonSociale"));
        assertFalse(cache(html, "blocRpps"));
    }

    @Test
    void apresUneErreurAvecLaboratoireCestLInverse() throws Exception {
        // CGU non cochées : le formulaire revient avec une erreur et le choix "Laboratoire" gardé
        String html = mvc.perform(post("/inscription/professionnel").with(csrf())
                        .param("role", "LABORATOIRE").param("prenom", "Anne").param("nom", "Petit")
                        .param("email", "labo@test.fr").param("raisonSociale", "Labo Petit")
                        .param("motDePasse", "Labo#Docto2026").param("confirmation", "Labo#Docto2026"))
                .andReturn().getResponse().getContentAsString();

        assertFalse(cache(html, "blocRaisonSociale"));
        assertTrue(cache(html, "blocRpps"));
    }
}
