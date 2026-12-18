
package com.doctopaslibre.mondocteur.model.planification;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CoordonneesTest {

    @Test
    void shouldReturnZeroForSameLocation() {
        Coordonnees lieu = new Coordonnees(43.6045, 1.4440);

        assertEquals(0.0, lieu.distanceKm(lieu), 0.0001);
    }

    @Test
    void shouldCalculateKnownDistance() {
        Coordonnees a = new Coordonnees(0, 0);
        Coordonnees b = new Coordonnees(0, 1);

        assertEquals(111.195, a.distanceKm(b), 0.01);
    }

    @Test
    void shouldReturnSameDistanceInBothDirections() {
        Coordonnees a = new Coordonnees(43.6045, 1.4440);
        Coordonnees b = new Coordonnees(48.8566, 2.3522);

        assertEquals(a.distanceKm(b), b.distanceKm(a), 0.0001);
    }

    @Test
    void shouldRejectNullLocation() {
        Coordonnees lieu = new Coordonnees(43.6045, 1.4440);

        assertThrows(IllegalArgumentException.class,
                () -> lieu.distanceKm(null));
    }

    @Test
    void shouldRejectInvalidLatitude() {
        assertThrows(IllegalArgumentException.class,
                () -> new Coordonnees(91, 1));

        assertThrows(IllegalArgumentException.class,
                () -> new Coordonnees(Double.NaN, 1));
    }

    @Test
    void shouldRejectInvalidLongitude() {
        assertThrows(IllegalArgumentException.class,
                () -> new Coordonnees(43, 181));

        assertThrows(IllegalArgumentException.class,
                () -> new Coordonnees(43, Double.POSITIVE_INFINITY));
    }
}
