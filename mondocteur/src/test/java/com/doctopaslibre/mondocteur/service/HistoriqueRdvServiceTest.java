package com.doctopaslibre.mondocteur.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.doctopaslibre.mondocteur.entity.Medecin;
import com.doctopaslibre.mondocteur.entity.Patient;
import com.doctopaslibre.mondocteur.entity.Rendezvous;
import com.doctopaslibre.mondocteur.model.StatutRdv;
import com.doctopaslibre.mondocteur.repository.RendezvousRepository;
import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;

/** US.P.S.9 : historique des rendez-vous (critères de AppTestChirurgieHistorique du prototype). */
@ExtendWith(MockitoExtension.class)
class HistoriqueRdvServiceTest {

    private static final String EMAIL = "camille@mail.fr";

    @Mock private RendezvousRepository rendezvousRepository;
    @Mock private UtilisateurRepository utilisateurRepository;

    private HistoriqueRdvService service;
    private Patient camille;
    private Medecin martin;

    @BeforeEach
    void setUp() {
        service = new HistoriqueRdvService(rendezvousRepository, utilisateurRepository);
        camille = new Patient();
        martin = new Medecin();
        martin.setPrenom("Paul");
        martin.setNom("Martin");
    }

    private Rendezvous rdv(String date, int heure, String motif) {
        Rendezvous r = new Rendezvous();
        r.setDater(LocalDate.parse(date));
        r.setHeured(LocalTime.of(heure, 0));
        r.setCodePersonnelsante(martin);
        r.setCodePatien(camille);
        r.setMotif(motif);
        return r;
    }

    @Test
    void historiqueVideAuDepart() {
        when(utilisateurRepository.findByAdressemailIgnoreCase(EMAIL)).thenReturn(Optional.of(camille));
        when(rendezvousRepository.findByCodePatien(camille)).thenReturn(List.of());
        assertTrue(service.historique(EMAIL).isEmpty());
    }

    @Test
    void lePlusRecentDAbordEtLHeureLaPlusTardiveLeMemeJour() {
        Rendezvous r1 = rdv("2026-12-20", 14, "Controle du coeur");
        Rendezvous r2 = rdv("2026-12-10", 9, "Douleur au genou");
        Rendezvous r3 = rdv("2027-01-05", 11, null);
        Rendezvous r5 = rdv("2026-12-20", 16, "Suivi");
        when(utilisateurRepository.findByAdressemailIgnoreCase(EMAIL)).thenReturn(Optional.of(camille));
        when(rendezvousRepository.findByCodePatien(camille)).thenReturn(List.of(r1, r2, r3, r5));

        assertEquals(List.of(r3, r5, r1, r2), service.historique(EMAIL));
    }

    @Test
    void ligneDeLHistorique() {
        Rendezvous r1 = rdv("2026-12-20", 14, "Controle du coeur");
        String ligne = r1.resume();

        assertTrue(ligne.contains("20/12/2026"));
        assertTrue(ligne.contains("14:00"));
        assertTrue(ligne.contains("Dr Paul Martin"));
        assertTrue(ligne.contains("Controle du coeur"));
        assertEquals(StatutRdv.A_VENIR, r1.getStatut());
        assertTrue(ligne.contains("à venir"));
        assertTrue(rdv("2027-01-05", 11, null).resume().contains("motif non précisé"));
    }

    @Test
    void statutsEnFrancais() {
        Rendezvous r = rdv("2026-12-20", 14, "Suivi");
        r.setStatut(StatutRdv.ANNULE_PAR_PATIENT);
        assertTrue(r.resume().contains("annulé par le patient"));
        r.setStatut(null); // ignoré
        assertEquals(StatutRdv.ANNULE_PAR_PATIENT, r.getStatut());
        r.setStatut(StatutRdv.TERMINE);
        assertEquals("terminé", r.libelleStatut());
        r.setStatut(StatutRdv.MANQUE);
        assertEquals("manqué", r.libelleStatut());
        r.setStatut(StatutRdv.ANNULE_PAR_MEDECIN);
        assertEquals("annulé par le médecin", r.libelleStatut());
    }

    @Test
    void unAutreCompteQuUnPatientNAPasDHistorique() {
        when(utilisateurRepository.findByAdressemailIgnoreCase(EMAIL)).thenReturn(Optional.of(martin));
        assertThrows(IllegalArgumentException.class, () -> service.historique(EMAIL));
    }
}
