package com.doctopaslibre.mondocteur.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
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
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.doctopaslibre.mondocteur.dto.DisponibiliteDto;
import com.doctopaslibre.mondocteur.entity.Disponibilitepatient;
import com.doctopaslibre.mondocteur.entity.Utilisateur;
import com.doctopaslibre.mondocteur.model.Calendrier;
import com.doctopaslibre.mondocteur.repository.DisponibilitepatientRepository;
import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;

/**
 * Tests unitaires du DisponibiliteService.
 * Pas besoin de démarrer Spring ni la base : les repositories sont remplacés
 * par des "mocks" Mockito, dont on choisit les réponses.
 */
@ExtendWith(MockitoExtension.class)
class DisponibiliteServiceTest {

    // Le lundi 14 décembre 2026, utilisé pour les tests de contient
    private static final LocalDate LUNDI = LocalDate.of(2026, 12, 14);

    @Mock
    private DisponibilitepatientRepository disponibiliteRepository;

    @Mock
    private UtilisateurRepository utilisateurRepository;

    private DisponibiliteService service;

    @BeforeEach
    void setUp() {
        service = new DisponibiliteService(disponibiliteRepository, utilisateurRepository);
    }

    // Crée un patient avec l'abonnement donné
    private Utilisateur patient(Integer code, String abonnement) {
        Utilisateur u = new Utilisateur();
        u.setId(code);
        u.setAbonement(abonnement);
        return u;
    }

    // Crée une disponibilité saisie dans le formulaire par le patient 1
    private DisponibiliteDto creer(String debut, String fin) {
        DisponibiliteDto dto = new DisponibiliteDto();
        dto.setCodePatient(1);
        dto.setJourSemaine("Lundi");
        dto.setHeureDebut(LocalTime.parse(debut));
        dto.setHeureFin(LocalTime.parse(fin));
        return dto;
    }

    // Disponibilité du lundi 09:00-12:00 (jour de la semaine, sans date précise)
    private Disponibilitepatient dispoLundiMatin() {
        Disponibilitepatient dispo = new Disponibilitepatient();
        dispo.setId(10);
        dispo.setJoursemaine("Lundi");
        dispo.setHeuredebut(LocalTime.of(9, 0));
        dispo.setHeurefin(LocalTime.of(12, 0));
        return dispo;
    }

    // ----- definirDisponibilites -----

    @Test
    void enregistrerUneDisponibiliteValidePourUnPatientSantePlus() {
        Utilisateur p1 = patient(1, "SANTE_PLUS");
        when(utilisateurRepository.findById(1)).thenReturn(Optional.of(p1));
        // La plus grande disponibilité existante a le code 41
        Disponibilitepatient derniere = dispoLundiMatin();
        derniere.setId(41);
        when(disponibiliteRepository.findTopByOrderByIdDesc()).thenReturn(Optional.of(derniere));

        service.definirDisponibilites(creer("09:00", "12:00"));

        ArgumentCaptor<Disponibilitepatient> capture = ArgumentCaptor.forClass(Disponibilitepatient.class);
        verify(disponibiliteRepository).save(capture.capture());
        Disponibilitepatient enregistree = capture.getValue();
        assertEquals(42, enregistree.getId()); // plus grand code + 1
        assertEquals("Lundi", enregistree.getJoursemaine());
        assertEquals(LocalTime.of(9, 0), enregistree.getHeuredebut());
        assertEquals(LocalTime.of(12, 0), enregistree.getHeurefin());
        assertSame(p1, enregistree.getCode1());
    }

    @Test
    void refuserUnPatientNonSantePlus() {
        when(utilisateurRepository.findById(1)).thenReturn(Optional.of(patient(1, "STANDARD")));

        assertThrows(IllegalArgumentException.class, () -> service.definirDisponibilites(creer("09:00", "12:00")));
        verify(disponibiliteRepository, never()).save(any());
    }

    @Test
    void refuserUnPatientInexistant() {
        when(utilisateurRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.definirDisponibilites(creer("09:00", "12:00")));
        verify(disponibiliteRepository, never()).save(any());
    }

    @Test
    void refuserHeureFinAvantHeureDebut() {
        assertThrows(IllegalArgumentException.class, () -> service.definirDisponibilites(creer("14:00", "10:00")));
        verify(disponibiliteRepository, never()).save(any());
    }

    @Test
    void refuserHeureFinEgaleHeureDebut() {
        assertThrows(IllegalArgumentException.class, () -> service.definirDisponibilites(creer("10:00", "10:00")));
        verify(disponibiliteRepository, never()).save(any());
    }

    // ----- modifier / trouver -----

    // Formulaire de modification de la disponibilité "D1" par le patient 1
    private DisponibiliteDto modification(String debut, String fin) {
        DisponibiliteDto dto = creer(debut, fin);
        dto.setCode(10);
        dto.setJourSemaine("Mardi");
        return dto;
    }

    @Test
    void modifierUneDisponibiliteExistante() {
        Utilisateur p1 = patient(1, "SANTE_PLUS");
        Disponibilitepatient existante = dispoLundiMatin();
        existante.setCode1(p1);
        when(utilisateurRepository.findById(1)).thenReturn(Optional.of(p1));
        when(disponibiliteRepository.findById(10)).thenReturn(Optional.of(existante));

        service.modifier(modification("14:00", "18:00"));

        ArgumentCaptor<Disponibilitepatient> capture = ArgumentCaptor.forClass(Disponibilitepatient.class);
        verify(disponibiliteRepository).save(capture.capture());
        Disponibilitepatient enregistree = capture.getValue();
        assertEquals(10, enregistree.getId()); // même code : UPDATE, pas de nouvelle ligne
        assertEquals("Mardi", enregistree.getJoursemaine());
        assertEquals(LocalTime.of(14, 0), enregistree.getHeuredebut());
        assertEquals(LocalTime.of(18, 0), enregistree.getHeurefin());
        assertSame(p1, enregistree.getCode1());
    }

    @Test
    void refuserLaModificationDUneDisponibiliteInexistante() {
        when(utilisateurRepository.findById(1)).thenReturn(Optional.of(patient(1, "SANTE_PLUS")));
        when(disponibiliteRepository.findById(10)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.modifier(modification("14:00", "18:00")));
        verify(disponibiliteRepository, never()).save(any());
    }

    @Test
    void refuserLaModificationDeLaDisponibiliteDUnAutrePatient() {
        Disponibilitepatient deP2 = dispoLundiMatin();
        deP2.setCode1(patient(2, "SANTE_PLUS"));
        when(utilisateurRepository.findById(1)).thenReturn(Optional.of(patient(1, "SANTE_PLUS")));
        when(disponibiliteRepository.findById(10)).thenReturn(Optional.of(deP2));

        assertThrows(IllegalArgumentException.class, () -> service.modifier(modification("14:00", "18:00")));
        verify(disponibiliteRepository, never()).save(any());
    }

    @Test
    void refuserUneModificationAvecDesHeuresIncoherentes() {
        assertThrows(IllegalArgumentException.class, () -> service.modifier(modification("18:00", "14:00")));
        verify(disponibiliteRepository, never()).save(any());
    }

    @Test
    void trouverRenvoieLeDtoPrerempli() {
        Disponibilitepatient dispo = dispoLundiMatin();
        dispo.setCode1(patient(1, "SANTE_PLUS"));
        when(disponibiliteRepository.findById(10)).thenReturn(Optional.of(dispo));

        DisponibiliteDto dto = service.trouver(10);

        assertEquals(10, dto.getCode());
        assertEquals("Lundi", dto.getJourSemaine());
        assertEquals(LocalTime.of(9, 0), dto.getHeureDebut());
    }

    @Test
    void trouverUnCodeInconnuLeveUneErreur() {
        when(disponibiliteRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.trouver(99));
    }

    @Test
    void premiereDisponibiliteAvecLeCode1QuandLaTableEstVide() {
        when(utilisateurRepository.findById(1)).thenReturn(Optional.of(patient(1, "SANTE_PLUS")));
        when(disponibiliteRepository.findTopByOrderByIdDesc()).thenReturn(Optional.empty());

        service.definirDisponibilites(creer("09:00", "12:00"));

        ArgumentCaptor<Disponibilitepatient> capture = ArgumentCaptor.forClass(Disponibilitepatient.class);
        verify(disponibiliteRepository).save(capture.capture());
        assertEquals(1, capture.getValue().getId());
    }

    // ----- lister / supprimer -----

    @Test
    void listerConvertitLesEntitesEnDto() {
        Disponibilitepatient dispo = dispoLundiMatin();
        dispo.setCode1(patient(1, "SANTE_PLUS"));
        when(disponibiliteRepository.findAll()).thenReturn(List.of(dispo));

        List<DisponibiliteDto> liste = service.lister();

        assertEquals(1, liste.size());
        assertEquals(10, liste.get(0).getCode());
        assertEquals(1, liste.get(0).getCodePatient());
    }

    @Test
    void supprimerParCode() {
        service.supprimer(10);
        verify(disponibiliteRepository).deleteById(10);
    }

    // ----- contient -----

    @Test
    void contientUnCreneauDansLaDisponibilite() {
        // lundi 10:00 pendant 30 min, dans 09:00-12:00
        assertTrue(service.contient(dispoLundiMatin(), new Calendrier(LUNDI, LocalTime.of(10, 0), 30)));
    }

    @Test
    void contientUnCreneauQuiTouchePileLesBornes() {
        // 09:00-12:00 exactement : heureDebut <= heureD et heureFin <= heureFin
        assertTrue(service.contient(dispoLundiMatin(), new Calendrier(LUNDI, LocalTime.of(9, 0), 180)));
    }

    @Test
    void neContientPasUnCreneauQuiDeborde() {
        // 11:30 + 60 min = 12:30, après la fin 12:00
        assertFalse(service.contient(dispoLundiMatin(), new Calendrier(LUNDI, LocalTime.of(11, 30), 60)));
    }

    @Test
    void neContientPasUnCreneauQuiCommenceAvant() {
        assertFalse(service.contient(dispoLundiMatin(), new Calendrier(LUNDI, LocalTime.of(8, 30), 60)));
    }

    @Test
    void neContientPasUnCreneauLeMauvaisJour() {
        // mardi 15 décembre 2026, alors que la disponibilité est le lundi
        assertFalse(service.contient(dispoLundiMatin(), new Calendrier(LUNDI.plusDays(1), LocalTime.of(10, 0), 30)));
    }

    @Test
    void contientAvecUneDatePrecise() {
        Disponibilitepatient dispo = dispoLundiMatin();
        dispo.setJoursemaine(null);
        dispo.setDated(LUNDI);

        assertTrue(service.contient(dispo, new Calendrier(LUNDI, LocalTime.of(10, 0), 30)));
        assertFalse(service.contient(dispo, new Calendrier(LUNDI.plusWeeks(1), LocalTime.of(10, 0), 30)));
    }
}
