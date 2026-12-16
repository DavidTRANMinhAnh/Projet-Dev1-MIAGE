package com.doctopaslibre.mondocteur.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.doctopaslibre.mondocteur.dto.DisponibiliteDto;

/**
 * Tests unitaires simples du DisponibiliteService.
 * Pas besoin de démarrer Spring : on crée le service avec "new".
 */
class DisponibiliteServiceTest {

    private DisponibiliteService service;

    @BeforeEach
    void setUp() {
        // Un service neuf (liste vide) avant chaque test
        service = new DisponibiliteService();
    }

    // Petite méthode utilitaire pour créer une disponibilité du patient n°1
    private DisponibiliteDto creer(String debut, String fin) {
        DisponibiliteDto dto = new DisponibiliteDto();
        dto.setCodepatient(1);
        dto.setJoursemaine("Lundi");
        dto.setHeuredebut(LocalTime.parse(debut));
        dto.setHeurefin(LocalTime.parse(fin));
        return dto;
    }

    @Test
    void ajouterUneDisponibiliteValide() {
        service.ajouter(creer("09:00", "12:00"));
        assertEquals(1, service.lister().size());
    }

    @Test
    void refuserHeureFinAvantHeureDebut() {
        assertThrows(IllegalArgumentException.class, () -> service.ajouter(creer("14:00", "10:00")));
        assertEquals(0, service.lister().size());
    }

    @Test
    void refuserHeureFinEgaleHeureDebut() {
        assertThrows(IllegalArgumentException.class, () -> service.ajouter(creer("10:00", "10:00")));
    }

    @Test
    void supprimerUneDisponibilite() {
        service.ajouter(creer("09:00", "12:00"));
        service.ajouter(creer("14:00", "18:00"));
        service.supprimer(0);
        assertEquals(1, service.lister().size());
        assertEquals(LocalTime.parse("14:00"), service.lister().get(0).getHeuredebut());
    }

    @Test
    void supprimerUnIndexInexistantNeFaitRien() {
        service.ajouter(creer("09:00", "12:00"));
        service.supprimer(5);
        assertEquals(1, service.lister().size());
    }
}
