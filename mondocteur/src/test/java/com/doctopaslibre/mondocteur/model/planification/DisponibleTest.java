
package com.doctopaslibre.mondocteur.model.planification;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

class DisponibleTest {

    private final LocalDateTime start =
            LocalDateTime.of(2027, 1, 12, 9, 0);

    private final Disponible disponible = new Disponible(
            new Intervalle<>(start, start.plusHours(3)));

    @Test
    void shouldAcceptSlotFullyContainedInAvailability() {
        Intervalle<LocalDateTime> slot =
                new Intervalle<>(start.plusHours(1), start.plusHours(2));

        assertTrue(disponible.admet(slot));
    }

    @Test
    void shouldRejectSlotStartingBeforeAvailability() {
        Intervalle<LocalDateTime> slot =
                new Intervalle<>(start.minusMinutes(30), start.plusMinutes(30));

        assertFalse(disponible.admet(slot));
    }

    @Test
    void shouldRejectSlotEndingAfterAvailability() {
        Intervalle<LocalDateTime> slot =
                new Intervalle<>(start.plusHours(2), start.plusHours(4));

        assertFalse(disponible.admet(slot));
    }

    @Test
    void shouldAcceptSlotMatchingAvailabilityBoundaries() {
        Intervalle<LocalDateTime> slot =
                new Intervalle<>(start, start.plusHours(3));

        assertTrue(disponible.admet(slot));
    }

    @Test
    void shouldRejectNullSlot() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> disponible.admet(null));

        assertEquals(
                "A valid time slot is required",
                exception.getMessage());
    }

    @Test
    void shouldGenerateConsecutiveSlotsOfFixedDuration() {
        List<Intervalle<LocalDateTime>> slots =
                disponible.getCreneaux(Duration.ofHours(1));

        assertEquals(3, slots.size());

        assertEquals(start, slots.get(0).getDebut());
        assertEquals(start.plusHours(1), slots.get(0).getFin());

        assertEquals(start.plusHours(1), slots.get(1).getDebut());
        assertEquals(start.plusHours(2), slots.get(1).getFin());

        assertEquals(start.plusHours(2), slots.get(2).getDebut());
        assertEquals(start.plusHours(3), slots.get(2).getFin());
    }

    @Test
    void shouldIgnoreRemainingTimeShorterThanSlotDuration() {
        Disponible shortWindow = new Disponible(
                new Intervalle<>(start, start.plusMinutes(90)));

        List<Intervalle<LocalDateTime>> slots =
                shortWindow.getCreneaux(Duration.ofHours(1));

        assertEquals(1, slots.size());
        assertEquals(start, slots.get(0).getDebut());
        assertEquals(start.plusHours(1), slots.get(0).getFin());
    }

    @Test
    void shouldRejectNullDuration() {
        assertThrows(
                IllegalArgumentException.class,
                () -> disponible.getCreneaux(null));
    }

    @Test
    void shouldRejectZeroDuration() {
        assertThrows(
                IllegalArgumentException.class,
                () -> disponible.getCreneaux(Duration.ZERO));
    }

    @Test
    void shouldRejectNegativeDuration() {
        assertThrows(
                IllegalArgumentException.class,
                () -> disponible.getCreneaux(Duration.ofMinutes(-30)));
    }
}
