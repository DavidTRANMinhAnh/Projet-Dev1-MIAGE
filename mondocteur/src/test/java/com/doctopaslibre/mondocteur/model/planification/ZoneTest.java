
package com.doctopaslibre.mondocteur.model.planification;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ZoneTest {

    private static class TestLocatable implements Locatable {

        private final Coordonnees lieu;

        TestLocatable(Coordonnees lieu) {
            this.lieu = lieu;
        }

        @Override
        public Coordonnees getLieu() {
            return lieu;
        }
    }

    @Test
    void shouldAcceptLocationInsideZone() {
        Zone zone = new Zone(new Coordonnees(43.6045, 1.4440), 10);
        Locatable cible = new TestLocatable(new Coordonnees(43.6145, 1.4440));

        assertTrue(zone.contient(cible));
    }

    @Test
    void shouldRejectLocationOutsideZone() {
        Zone zone = new Zone(new Coordonnees(43.6045, 1.4440), 10);
        Locatable cible = new TestLocatable(new Coordonnees(43.7045, 1.4440));

        assertFalse(zone.contient(cible));
    }

    @Test
    void shouldAcceptLocationOnBoundary() {
        Coordonnees centre = new Coordonnees(0, 0);
        Coordonnees cibleLieu = new Coordonnees(0, Math.toDegrees(1.0 / 6371.0));

        int rayon = 1;
        Zone zone = new Zone(centre, rayon);

        assertTrue(zone.contient(new TestLocatable(cibleLieu)));
    }

    @Test
    void shouldRejectNullCentre() {
        assertThrows(IllegalArgumentException.class,
                () -> new Zone(null, 10));
    }

    @Test
    void shouldRejectInvalidRadius() {
        Coordonnees centre = new Coordonnees(43.6045, 1.4440);

        assertThrows(IllegalArgumentException.class,
                () -> new Zone(centre, 0));

        assertThrows(IllegalArgumentException.class,
                () -> new Zone(centre, -5));
    }

    @Test
    void shouldRejectNullTarget() {
        Zone zone = new Zone(new Coordonnees(43.6045, 1.4440), 10);

        assertThrows(IllegalArgumentException.class,
                () -> zone.contient(null));
    }

    @Test
    void shouldRejectTargetWithoutLocation() {
        Zone zone = new Zone(new Coordonnees(43.6045, 1.4440), 10);
        Locatable cible = new TestLocatable(null);

        assertThrows(IllegalArgumentException.class,
                () -> zone.contient(cible));
    }
}
