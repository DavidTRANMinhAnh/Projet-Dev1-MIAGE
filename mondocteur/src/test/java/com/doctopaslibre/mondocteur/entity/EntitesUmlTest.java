package com.doctopaslibre.mondocteur.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.doctopaslibre.mondocteur.model.Calendrier;
import com.doctopaslibre.mondocteur.model.StatutVerification;

/** Méthodes du diagramme UML qui ont une vraie logique dans les entités. */
class EntitesUmlTest {

    private static final LocalDate LUNDI = LocalDate.of(2027, 1, 4);

    @Test
    void disponibiliteContientEtGenereLesCreneaux() {
        Disponibilite d = new Disponibilite();
        d.setDated(LUNDI);
        d.setHeuredebut(LocalTime.of(9, 0));
        d.setHeurefin(LocalTime.of(10, 0));

        assertTrue(d.contient(new Calendrier(LUNDI, LocalTime.of(9, 30), 30)));
        assertFalse(d.contient(new Calendrier(LUNDI, LocalTime.of(9, 45), 30)));
        assertFalse(d.contient(new Calendrier(LUNDI.plusDays(1), LocalTime.of(9, 0), 30)));
        assertEquals(3, d.genererCreneaux(20).size());
        assertEquals(2, d.genererCreneaux(25).size());
    }

    @Test
    void disponibilitePatientParJourDeSemaine() {
        Disponibilitepatient d = new Disponibilitepatient();
        d.setJoursemaine("lundi");
        d.setHeuredebut(LocalTime.of(9, 0));
        d.setHeurefin(LocalTime.of(12, 0));

        assertTrue(d.contient(new Calendrier(LUNDI.plusWeeks(1), LocalTime.of(10, 0), 30)));
        assertFalse(d.contient(new Calendrier(LUNDI.plusDays(1), LocalTime.of(10, 0), 30)));
    }

    @Test
    void indisponibiliteCouvreLaPeriode() {
        Indisponibilite i = new Indisponibilite();
        i.setDatedebut(LUNDI);
        i.setDatefin(LUNDI.plusDays(4));

        assertTrue(i.couvre(new Calendrier(LUNDI.plusDays(2), LocalTime.of(15, 0), 30)));
        assertFalse(i.couvre(new Calendrier(LUNDI.plusDays(5), LocalTime.of(15, 0), 30)));

        i.setHeuredebut(LocalTime.of(14, 0));
        i.setHeurefin(LocalTime.of(16, 0));
        assertTrue(i.couvre(new Calendrier(LUNDI, LocalTime.of(13, 45), 30)));
        assertFalse(i.couvre(new Calendrier(LUNDI, LocalTime.of(16, 0), 30)));
    }

    @Test
    void lieuDistanceParisLyon() {
        Lieu paris = new Lieu();
        paris.setLatitude("48.8566");
        paris.setLongitude("2.3522");

        double km = paris.distanceVers(45.7640, 4.8357);
        assertTrue(km > 380 && km < 400, "distance Paris-Lyon : " + km);
    }

    @Test
    void seConnecterAvecEmpreinteBcrypt() {
        Patient p = new Patient();
        p.setAdressemail("jean@test.fr");
        p.setMdp(new BCryptPasswordEncoder().encode("Secret1!"));

        assertTrue(p.seConnecter(" Jean@test.fr ", "Secret1!"));
        assertFalse(p.seConnecter("jean@test.fr", "mauvais"));
        assertFalse(p.seConnecter(null, "Secret1!"));
    }

    @Test
    void moderateurRefuseUnRppsInvalide() {
        Medecin m = new Medecin();
        m.setNumeroRpps("123");

        assertFalse(new Moderateur().verifierMedecin(m));
        assertEquals(StatutVerification.REFUSE, m.getStatutVerification());
    }

    @Test
    void documentValide() {
        Document d = new Document();
        assertFalse(d.estVerifie());
        d.valider();
        assertTrue(d.estVerifie());
    }
}
