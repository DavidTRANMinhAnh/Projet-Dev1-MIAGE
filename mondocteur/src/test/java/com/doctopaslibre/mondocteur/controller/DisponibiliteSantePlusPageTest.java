package com.doctopaslibre.mondocteur.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.doctopaslibre.mondocteur.entity.Patient;
import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;

/** "Mes disponibilités" (US.P.S+.6) : un patient sans Santé+ voit un message au lieu du formulaire. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DisponibiliteSantePlusPageTest {

    private static final String MESSAGE = "réservée aux abonnés Santé+";

    @Autowired private MockMvc mvc;
    @Autowired private UtilisateurRepository utilisateurRepository;

    private void patient(int code, String email, String abonnement) {
        Patient p = new Patient();
        p.setId(code);
        p.setAdressemail(email);
        p.setAbonement(abonnement);
        utilisateurRepository.save(p);
    }

    @Test
    void unPatientSanteVoitLeMessageEtPasLeFormulaire() throws Exception {
        patient(801, "sante@test.fr", "SANTE");

        mvc.perform(get("/patient/disponibilites").with(user("sante@test.fr").roles("PATIENT")))
           .andExpect(status().isOk())
           .andExpect(content().string(containsString(MESSAGE)))
           .andExpect(content().string(not(containsString("Ajouter un créneau"))));
        mvc.perform(get("/patient").with(user("sante@test.fr").roles("PATIENT")))
           .andExpect(content().string(containsString("Réservé aux abonnés Santé+")));
    }

    @Test
    void unPatientSantePlusVoitLeFormulaire() throws Exception {
        patient(802, "plus@test.fr", "SANTE_PLUS");

        mvc.perform(get("/patient/disponibilites").with(user("plus@test.fr").roles("PATIENT")))
           .andExpect(status().isOk())
           .andExpect(content().string(containsString("Ajouter un créneau")))
           .andExpect(content().string(not(containsString(MESSAGE))));
        mvc.perform(get("/patient").with(user("plus@test.fr").roles("PATIENT")))
           .andExpect(content().string(not(containsString("Réservé aux abonnés Santé+"))));
    }
}
