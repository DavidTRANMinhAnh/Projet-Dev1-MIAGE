
package com.doctopaslibre.mondocteur.model.planification;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class IndisponibliteTest {

    private final LocalDateTime start =
            LocalDateTime.of(2027, 1, 12, 10, 0);

    private final Indisponiblite indisponibilite =
            new Indisponiblite(
                    new Intervalle<>(start, start.plusHours(1)));

    @Test
    void shouldAcceptSlotBeforeUnavailability() {
        Intervalle<LocalDateTime> slot =
                new Intervalle<>(start.minusHours(1), start);

        assertTrue(indisponibilite.admet(slot));
    }

    @Test
    void shouldAcceptSlotAfterUnavailability() {
        Intervalle<LocalDateTime> slot =
                new Intervalle<>(start.plusHours(1), start.plusHours(2));

        assertTrue(indisponibilite.admet(slot));
    }

    @Test
    void shouldRejectPartiallyOverlappingSlot() {
        Intervalle<LocalDateTime> slot =
                new Intervalle<>(start.minusMinutes(30), start.plusMinutes(30));

        assertFalse(indisponibilite.admet(slot));
    }

    @Test
    void shouldRejectSlotFullyInsideUnavailability() {
        Intervalle<LocalDateTime> slot =
                new Intervalle<>(start.plusMinutes(15), start.plusMinutes(45));

        assertFalse(indisponibilite.admet(slot));
    }

    @Test
    void shouldRejectSlotContainingEntireUnavailability() {
        Intervalle<LocalDateTime> slot =
                new Intervalle<>(start.minusHours(1), start.plusHours(2));

        assertFalse(indisponibilite.admet(slot));
    }

    @Test
    void shouldAcceptSlotAdjacentToUnavailabilityStart() {
        Intervalle<LocalDateTime> slot =
                new Intervalle<>(start.minusHours(1), start);

        assertTrue(indisponibilite.admet(slot));
    }

    @Test
    void shouldAcceptSlotAdjacentToUnavailabilityEnd() {
        Intervalle<LocalDateTime> slot =
                new Intervalle<>(start.plusHours(1), start.plusHours(2));

        assertTrue(indisponibilite.admet(slot));
    }

    @Test
    void shouldRejectNullSlot() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> indisponibilite.admet(null));

        assertEquals(
                "A valid time slot is required",
                exception.getMessage());
    }
}
