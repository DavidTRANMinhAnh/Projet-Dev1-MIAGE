package com.doctopaslibre.mondocteur.model.planification;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

/** New H1 tests: optional location of Disponible and its Locatable behavior. */
class DisponibleLocalisationTest {

    private final LocalDateTime start = LocalDateTime.of(2027, 1, 12, 9, 0);
    private final Intervalle<LocalDateTime> plage = new Intervalle<>(start, start.plusHours(2));

    @Test
    void shouldKeepLocationWhenProvided() {
        Coordonnees lieu = new Coordonnees(43.6045, 1.4440);
        Disponible disponible = new Disponible(plage, lieu);

        assertSame(lieu, disponible.getLieu());
        assertSame(plage, disponible.getPlage());
    }

    @Test
    void shouldHaveNoLocationWithOriginalConstructor() {
        Disponible disponible = new Disponible(plage);

        assertNull(disponible.getLieu());
        assertTrue(disponible.admet(new Intervalle<>(start, start.plusHours(1))));
    }

    @Test
    void shouldBehaveTheSameTemporallyWithOrWithoutLocation() {
        Disponible sans = new Disponible(plage);
        Disponible avec = new Disponible(plage, new Coordonnees(0, 0));
        Intervalle<LocalDateTime> slot = new Intervalle<>(start.plusMinutes(30), start.plusHours(3));

        assertEquals(sans.admet(slot), avec.admet(slot));
        assertEquals(sans.getCreneaux(Duration.ofMinutes(30)).size(),
                avec.getCreneaux(Duration.ofMinutes(30)).size());
    }

    @Test
    void shouldCalculateDistanceBetweenTwoLocatableAvailabilities() {
        Disponible a = new Disponible(plage, new Coordonnees(0, 0));
        Disponible b = new Disponible(plage, new Coordonnees(0, 1));

        assertEquals(111.19, a.distanceVers(b), 0.1);
    }

    @Test
    void shouldRejectDistanceWithMissingLocationWithoutNullPointerException() {
        Disponible avec = new Disponible(plage, new Coordonnees(0, 0));
        Disponible sans = new Disponible(plage);

        assertThrows(IllegalArgumentException.class, () -> avec.distanceVers(sans));
        assertThrows(IllegalArgumentException.class, () -> sans.distanceVers(avec));
        assertThrows(IllegalArgumentException.class, () -> avec.distanceVers(null));
    }

    @Test
    void shouldRejectZoneCheckWithMissingLocationWithoutNullPointerException() {
        Zone zone = new Zone(new Coordonnees(43.6045, 1.4440), 10);

        assertThrows(IllegalArgumentException.class, () -> zone.contient(new Disponible(plage)));
    }

    @Test
    void shouldAcceptLocatedAvailabilityInsideZone() {
        Zone zone = new Zone(new Coordonnees(43.6045, 1.4440), 10);
        Disponible proche = new Disponible(plage, new Coordonnees(43.6145, 1.4440));
        Disponible loin = new Disponible(plage, new Coordonnees(43.7045, 1.4440));

        assertTrue(zone.contient(proche));
        assertFalse(zone.contient(loin));
    }
}
