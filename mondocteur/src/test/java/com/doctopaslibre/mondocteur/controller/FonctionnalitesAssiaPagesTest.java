package com.doctopaslibre.mondocteur.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import com.doctopaslibre.mondocteur.entity.Lieu;
import com.doctopaslibre.mondocteur.entity.Medecin;
import com.doctopaslibre.mondocteur.entity.Moderateur;
import com.doctopaslibre.mondocteur.entity.Patient;
import com.doctopaslibre.mondocteur.entity.Rendezvous;
import com.doctopaslibre.mondocteur.entity.Specialite;
import com.doctopaslibre.mondocteur.model.StatutVerification;
import com.doctopaslibre.mondocteur.repository.DiplomerRepository;
import com.doctopaslibre.mondocteur.repository.LieuRepository;
import com.doctopaslibre.mondocteur.repository.MedecinRepository;
import com.doctopaslibre.mondocteur.repository.RendezvousRepository;
import com.doctopaslibre.mondocteur.repository.SpecialiteRepository;
import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;

/**
 * Pages des fonctionnalités d'Assia avec la vraie sécurité, les vrais templates et la base H2 de test :
 * dépôt d'un diplôme, vérification par le modérateur, politique, chirurgie, historique.
 */
@SpringBootTest(properties = "app.diplomes.dossier=target/diplomes-test")
@AutoConfigureMockMvc
@Transactional
class FonctionnalitesAssiaPagesTest {

    private static final RequestPostProcessor MEDECIN = user("dr.martin@test.fr").roles("MEDECIN");
    private static final RequestPostProcessor MODERATEUR = user("vincent@test.fr").roles("MODERATEUR");
    private static final RequestPostProcessor PATIENT = user("camille@test.fr").roles("PATIENT");

    @Autowired private MockMvc mvc;
    @Autowired private EntityManager entityManager;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private UtilisateurRepository utilisateurRepository;
    @Autowired private MedecinRepository medecinRepository;
    @Autowired private DiplomerRepository diplomerRepository;
    @Autowired private LieuRepository lieuRepository;
    @Autowired private SpecialiteRepository specialiteRepository;
    @Autowired private RendezvousRepository rendezvousRepository;

    private Medecin martin() {
        Medecin m = new Medecin();
        m.setId(701);
        m.setAdressemail("dr.martin@test.fr");
        m.setPrenom("Paul");
        m.setNom("Martin");
        m.setNumeroRpps("10001234567");
        return utilisateurRepository.save(m);
    }

    private void vincent() {
        Moderateur m = new Moderateur();
        m.setId(702);
        m.setAdressemail("vincent@test.fr");
        utilisateurRepository.save(m);
    }

    // Écrit en base puis vide le cache : les vérifications relisent vraiment les colonnes
    private void relire() {
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void depotPuisValidationParLeModerateur() throws Exception {
        Medecin martin = martin();
        vincent();

        mvc.perform(get("/medecin").with(MEDECIN)).andExpect(content().string(containsString("/medecin/diplomes")));
        mvc.perform(multipart("/medecin/diplomes")
                        .file(new MockMultipartFile("fichier", "doctorat.pdf", "application/pdf", "%PDF-1.4".getBytes()))
                        .with(MEDECIN).with(csrf()))
           .andExpect(flash().attribute("succes", containsString("Diplôme déposé")));
        mvc.perform(multipart("/medecin/diplomes")
                        .file(new MockMultipartFile("fichier", "diplome.docx", "application/octet-stream", "x".getBytes()))
                        .with(MEDECIN).with(csrf()))
           .andExpect(flash().attribute("erreur", containsString("Format refusé")));
        mvc.perform(get("/medecin/diplomes").with(MEDECIN))
           .andExpect(status().isOk())
           .andExpect(content().string(containsString("doctorat.pdf")))
           .andExpect(content().string(containsString("En attente de vérification")));

        Integer idDiplome = diplomerRepository.findByIdCode(701).get(0).getId().getId();
        mvc.perform(get("/medecin/diplomes/" + idDiplome + "/fichier").with(MEDECIN)).andExpect(status().isOk());

        // Le modérateur voit la demande, ne peut pas valider avant d'avoir vérifié le diplôme
        mvc.perform(get("/moderateur").with(MODERATEUR)).andExpect(content().string(not(containsString("arrivent bientôt"))));
        mvc.perform(get("/moderateur/demandes").with(MODERATEUR))
           .andExpect(status().isOk())
           .andExpect(content().string(containsString("Dr Paul Martin")));
        mvc.perform(post("/moderateur/demandes/medecins/701/valider").with(MODERATEUR).with(csrf()))
           .andExpect(flash().attribute("erreur", containsString("tous ses diplômes")));
        mvc.perform(post("/moderateur/demandes/medecins/701/refuser").param("motif", " ").with(MODERATEUR).with(csrf()))
           .andExpect(flash().attribute("erreur", containsString("motif")));
        mvc.perform(get("/moderateur/demandes/diplomes/" + idDiplome + "/fichier").with(MODERATEUR)).andExpect(status().isOk());
        mvc.perform(post("/moderateur/demandes/diplomes/" + idDiplome + "/verifier").with(MODERATEUR).with(csrf()));
        mvc.perform(post("/moderateur/demandes/medecins/701/valider").with(MODERATEUR).with(csrf()))
           .andExpect(flash().attribute("succes", containsString("Médecin validé")));

        relire();
        assertEquals(StatutVerification.VALIDE, medecinRepository.findById(martin.getId()).orElseThrow().getStatutVerification());
    }

    @Test
    void laFenetreDesDiplomesSAfficheTantQuAucunDiplomeNEstDepose() throws Exception {
        martin();

        mvc.perform(get("/medecin").with(MEDECIN))
           .andExpect(status().isOk())
           .andExpect(content().string(containsString("id=\"fenetreDiplomes\"")));

        // Dépôt depuis la fenêtre : retour sur l'espace, puis plus de fenêtre
        mvc.perform(multipart("/medecin/diplomes")
                        .file(new MockMultipartFile("fichier", "doctorat.pdf", "application/pdf", "%PDF-1.4".getBytes()))
                        .param("depuisEspace", "true").with(MEDECIN).with(csrf()))
           .andExpect(redirectedUrl("/medecin"))
           .andExpect(flash().attribute("succes", containsString("Diplôme déposé")));
        mvc.perform(get("/medecin").with(MEDECIN))
           .andExpect(content().string(not(containsString("id=\"fenetreDiplomes\""))));
    }

    @Test
    void unMedecinArriveSurSonEspaceApresLaConnexion() throws Exception {
        Medecin m = martin();
        m.setMdp(passwordEncoder.encode("Cardio#Docto2026"));
        utilisateurRepository.save(m);

        mvc.perform(formLogin("/connexion").userParameter("email").passwordParam("motDePasse")
                        .user("dr.martin@test.fr").password("Cardio#Docto2026"))
           .andExpect(redirectedUrl("/medecin"));
    }

    @Test
    void unMedecinNAccedePasAuxPagesDuModerateur() throws Exception {
        mvc.perform(get("/moderateur/demandes").with(MEDECIN)).andExpect(status().isForbidden());
        mvc.perform(get("/patient/historique").with(MEDECIN)).andExpect(status().isForbidden());
    }

    @Test
    void politiqueEtChirurgie() throws Exception {
        martin();

        mvc.perform(post("/medecin/politique").param("type", "BLOCAGE").param("delai", "-5").with(MEDECIN).with(csrf()))
           .andExpect(flash().attribute("erreur", containsString("délai")));
        mvc.perform(post("/medecin/politique").param("type", "SEANCE_DUE").param("delai", "48").with(MEDECIN).with(csrf()))
           .andExpect(flash().attribute("succes", containsString("enregistrée")));
        mvc.perform(get("/medecin/politique").with(MEDECIN))
           .andExpect(status().isOk())
           .andExpect(content().string(containsString("Séance due si annulation moins de 48 h")));

        mvc.perform(post("/medecin/chirurgie").param("types", "ORTHOPEDIQUE", "CARDIAQUE").with(MEDECIN).with(csrf()));
        mvc.perform(get("/medecin/chirurgie").with(MEDECIN))
           .andExpect(status().isOk())
           .andExpect(content().string(containsString("checked")));
        relire();
        assertEquals(2, medecinRepository.findById(701).orElseThrow().getTypesChirurgie().size());
    }

    @Test
    void historiqueDuPatient() throws Exception {
        Medecin martin = martin();
        Patient camille = new Patient();
        camille.setId(703);
        camille.setAdressemail("camille@test.fr");
        utilisateurRepository.save(camille);
        Lieu lieu = new Lieu();
        lieu.setId(701);
        lieuRepository.save(lieu);
        Specialite spe = new Specialite();
        spe.setId(701);
        specialiteRepository.save(spe);
        Rendezvous r = new Rendezvous();
        r.setId(701);
        r.setDater(LocalDate.of(2026, 12, 20));
        r.setHeured(LocalTime.of(14, 0));
        r.setDuree(30);
        r.setCodelieu(lieu);
        r.setCodespe(spe);
        r.setCodePersonnelsante(martin);
        r.setCodePatien(camille);
        r.setMotif("Controle du coeur");
        rendezvousRepository.save(r);

        mvc.perform(get("/patient").with(PATIENT)).andExpect(content().string(containsString("/patient/historique")));
        mvc.perform(get("/patient/historique").with(PATIENT))
           .andExpect(status().isOk())
           .andExpect(content().string(containsString("20/12/2026 14:00")))
           .andExpect(content().string(containsString("Dr Paul Martin")))
           .andExpect(content().string(containsString("Controle du coeur")))
           .andExpect(content().string(containsString("à venir")));
    }
}
