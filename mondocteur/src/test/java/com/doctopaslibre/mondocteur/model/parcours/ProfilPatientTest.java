package com.doctopaslibre.mondocteur.model.parcours;

import static org.junit.jupiter.api.Assertions.*;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

import com.doctopaslibre.mondocteur.entity.Patient;
import com.doctopaslibre.mondocteur.entity.Utilisateur;
import com.doctopaslibre.mondocteur.model.planification.Coordonnees;
import com.doctopaslibre.mondocteur.model.planification.Disponible;
import com.doctopaslibre.mondocteur.model.planification.DisponiblePatient;
import com.doctopaslibre.mondocteur.model.planification.Intervalle;
import com.doctopaslibre.mondocteur.model.planification.Zone;

class ProfilPatientTest {

    // 2026-12-21 is a Monday.
    private static final LocalDateTime MONDAY_9 = LocalDateTime.of(2026, 12, 21, 9, 0);

    private Utilisateur utilisateur() {
        Utilisateur utilisateur = new Patient();
        utilisateur.setId(1);
        return utilisateur;
    }

    private ProfilPatient profil() {
        return new ProfilPatient(utilisateur(), null, null);
    }

    private Intervalle<LocalDateTime> slot(int startHour, int endHour) {
        return new Intervalle<>(MONDAY_9.withHour(startHour), MONDAY_9.withHour(endHour));
    }

    private DisponiblePatient mondayMorning() {
        return new DisponiblePatient(DayOfWeek.MONDAY,
                new Intervalle<>(LocalTime.of(9, 0), LocalTime.of(12, 0)));
    }

    @Test
    void shouldBeAvailableInsideDeclaredAvailability() {
        ProfilPatient profil = profil();
        profil.ajouterDisponibilite(mondayMorning());

        assertTrue(profil.estDisponible(slot(9, 10)));
    }

    @Test
    void shouldBeAvailableThroughConcreteWindow() {
        ProfilPatient profil = profil();
        profil.ajouterDisponibilite(new Disponible(slot(14, 18)));

        assertTrue(profil.estDisponible(slot(15, 16)));
    }

    @Test
    void shouldNotBeAvailableOutsideDeclaredAvailability() {
        ProfilPatient profil = profil();
        profil.ajouterDisponibilite(mondayMorning());

        assertFalse(profil.estDisponible(slot(13, 14)));
    }

    @Test
    void shouldNotBeAvailableWithoutAnyDeclaredAvailability() {
        assertFalse(profil().estDisponible(slot(9, 10)));
    }

    @Test
    void shouldBeAvailableWhenOneOfSeveralRulesAccepts() {
        ProfilPatient profil = profil();
        profil.ajouterDisponibilite(new DisponiblePatient(DayOfWeek.TUESDAY,
                new Intervalle<>(LocalTime.of(9, 0), LocalTime.of(12, 0))));
        profil.ajouterDisponibilite(mondayMorning());

        assertTrue(profil.estDisponible(slot(10, 11)));
    }

    @Test
    void shouldBeOccupiedWhenSlotOverlapsExistingAppointment() {
        ProfilPatient profil = profil();
        profil.ajouterOccupation(slot(9, 10));

        assertTrue(profil.estOccupe(slot(9, 11)));
    }

    @Test
    void shouldNotBeOccupiedWhenSlotOnlyTouchesExistingAppointment() {
        ProfilPatient profil = profil();
        profil.ajouterOccupation(slot(9, 10));

        assertFalse(profil.estOccupe(slot(10, 11)));
    }

    @Test
    void shouldNotBeOccupiedWithoutExistingAppointments() {
        assertFalse(profil().estOccupe(slot(9, 10)));
    }

    @Test
    void shouldAllowMissingPositionAndZone() {
        ProfilPatient profil = profil();

        assertNull(profil.getLieu());
        assertTrue(profil.getZonePreferee().isEmpty());
    }

    @Test
    void shouldExposePositionAndPreferredZone() {
        Coordonnees position = new Coordonnees(43.6045, 1.4440);
        Zone zone = new Zone(position, 10);

        ProfilPatient profil = new ProfilPatient(utilisateur(), position, zone);

        assertSame(position, profil.getLieu());
        assertSame(zone, profil.getZonePreferee().get());
    }

    @Test
    void shouldKeepTheAccountByReference() {
        Utilisateur utilisateur = utilisateur();

        assertSame(utilisateur, new ProfilPatient(utilisateur, null, null).getUtilisateur());
    }

    @Test
    void shouldRejectNullAccount() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProfilPatient(null, null, null));
    }

    @Test
    void shouldRejectNullArguments() {
        ProfilPatient profil = profil();

        assertThrows(IllegalArgumentException.class, () -> profil.ajouterDisponibilite(null));
        assertThrows(IllegalArgumentException.class, () -> profil.ajouterOccupation(null));
        assertThrows(IllegalArgumentException.class, () -> profil.estDisponible(null));
        assertThrows(IllegalArgumentException.class, () -> profil.estOccupe(null));
    }

    @Test
    void shouldExposeReadOnlyAvailabilities() {
        ProfilPatient profil = profil();

        assertThrows(UnsupportedOperationException.class,
                () -> profil.getDisponibilites().add(mondayMorning()));
    }
}
