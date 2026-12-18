package com.doctopaslibre.mondocteur.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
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

import com.doctopaslibre.mondocteur.dto.DisponibiliteDto;
import com.doctopaslibre.mondocteur.entity.Disponibilite;
import com.doctopaslibre.mondocteur.entity.Indisponibilite;
import com.doctopaslibre.mondocteur.entity.Medecin;
import com.doctopaslibre.mondocteur.entity.Utilisateur;
import com.doctopaslibre.mondocteur.repository.DisponibiliteRepository;
import com.doctopaslibre.mondocteur.repository.IndisponibiliteRepository;
import com.doctopaslibre.mondocteur.repository.LieuRepository;
import com.doctopaslibre.mondocteur.repository.SpecialiteRepository;
import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;

/**
 * Tests unitaires de l'agenda du médecin (créneaux et vacances), repositories simulés.
 */
@ExtendWith(MockitoExtension.class)
class MedecinAgendaServiceTest {

    private static final String EMAIL = "medecin@test.fr";
    private static final LocalDate DANS_UN_MOIS = LocalDate.now().plusMonths(1);

    @Mock private DisponibiliteRepository disponibiliteRepository;
    @Mock private IndisponibiliteRepository indisponibiliteRepository;
    @Mock private UtilisateurRepository utilisateurRepository;
    @Mock private LieuRepository lieuRepository;
    @Mock private SpecialiteRepository specialiteRepository;

    private MedecinAgendaService service;
    private Utilisateur medecin;

    @BeforeEach
    void setUp() {
        service = new MedecinAgendaService(disponibiliteRepository, indisponibiliteRepository,
                utilisateurRepository, lieuRepository, specialiteRepository);
        medecin = new Medecin();
        medecin.setId(1);
        // lenient : enVacances() reçoit directement le médecin, sans passer par l'e-mail
        lenient().when(utilisateurRepository.findByAdressemailIgnoreCase(EMAIL)).thenReturn(Optional.of(medecin));
    }

    private Indisponibilite vacances(LocalDate debut, LocalDate fin) {
        Indisponibilite v = new Indisponibilite();
        v.setId(7);
        v.setDatedebut(debut);
        v.setDatefin(fin);
        v.setCode1(medecin);
        return v;
    }

    private DisponibiliteDto creneau(LocalDate date) {
        DisponibiliteDto dto = new DisponibiliteDto();
        dto.setDateD(date);
        dto.setHeureDebut(LocalTime.of(9, 0));
        dto.setHeureFin(LocalTime.of(12, 0));
        return dto;
    }

    @Test
    void enVacancesInclutLePremierEtLeDernierJour() {
        when(indisponibiliteRepository.findByCode1(medecin))
                .thenReturn(List.of(vacances(DANS_UN_MOIS, DANS_UN_MOIS.plusDays(6))));

        assertTrue(service.enVacances(medecin, DANS_UN_MOIS));
        assertTrue(service.enVacances(medecin, DANS_UN_MOIS.plusDays(6)));
        assertFalse(service.enVacances(medecin, DANS_UN_MOIS.plusDays(7)));
        assertFalse(service.enVacances(medecin, DANS_UN_MOIS.minusDays(1)));
    }

    @Test
    void refuserUnCreneauPendantLesVacances() {
        when(indisponibiliteRepository.findByCode1(medecin))
                .thenReturn(List.of(vacances(DANS_UN_MOIS, DANS_UN_MOIS.plusDays(6))));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.ajouterCreneau(creneau(DANS_UN_MOIS.plusDays(2)), 1, 1, EMAIL));
        assertEquals("Cette date tombe pendant vos vacances.", e.getMessage());
        verify(disponibiliteRepository, never()).save(any());
    }

    @Test
    void refuserUnCreneauDontLaFinEstAvantLeDebut() {
        DisponibiliteDto dto = creneau(DANS_UN_MOIS);
        dto.setHeureFin(LocalTime.of(8, 0));
        assertThrows(IllegalArgumentException.class, () -> service.ajouterCreneau(dto, 1, 1, EMAIL));
        verify(disponibiliteRepository, never()).save(any());
    }

    @Test
    void refuserDesVacancesQuiFinissentAvantDeCommencer() {
        assertThrows(IllegalArgumentException.class,
                () -> service.ajouterVacances(DANS_UN_MOIS, DANS_UN_MOIS.minusDays(1), 1, EMAIL));
        verify(indisponibiliteRepository, never()).save(any());
    }

    @Test
    void refuserDesVacancesQuiChevauchentDautres() {
        when(indisponibiliteRepository.findByCode1(medecin))
                .thenReturn(List.of(vacances(DANS_UN_MOIS, DANS_UN_MOIS.plusDays(6))));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.ajouterVacances(DANS_UN_MOIS.plusDays(6), DANS_UN_MOIS.plusDays(10), 1, EMAIL));
        assertEquals("Ces dates chevauchent des vacances déjà enregistrées.", e.getMessage());
    }

    @Test
    void neJamaisSupprimerLeCreneauDUnAutreMedecin() {
        Utilisateur autre = new Medecin();
        autre.setId(2);
        Disponibilite creneauAutre = new Disponibilite();
        creneauAutre.setId(3);
        creneauAutre.setCode1(autre);
        when(disponibiliteRepository.findById(3)).thenReturn(Optional.of(creneauAutre));

        service.supprimerCreneau(3, EMAIL);

        verify(disponibiliteRepository, never()).delete(any());
    }
}
