
package com.doctopaslibre.mondocteur.model.planification;

import static org.junit.jupiter.api.Assertions.*;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

class DisponiblePatientTest {

    private final DisponiblePatient patientAvailability =
            new DisponiblePatient(
                    DayOfWeek.MONDAY,
                    new Intervalle<>(
                            LocalTime.of(10, 0),
                            LocalTime.of(12, 0)));

    @Test
    void shouldAcceptSlotWithinPatientAvailability() {
        Intervalle<LocalDateTime> slot = new Intervalle<>(
                LocalDateTime.of(2027, 1, 11, 10, 30),
                LocalDateTime.of(2027, 1, 11, 11, 0));

        assertTrue(patientAvailability.admet(slot));
    }

    @Test
    void shouldRejectSlotOnDifferentDayOfWeek() {
        Intervalle<LocalDateTime> slot = new Intervalle<>(
                LocalDateTime.of(2027, 1, 12, 10, 30),
                LocalDateTime.of(2027, 1, 12, 11, 0));

        assertFalse(patientAvailability.admet(slot));
    }

    @Test
    void shouldRejectSlotStartingBeforePatientAvailability() {
        Intervalle<LocalDateTime> slot = new Intervalle<>(
                LocalDateTime.of(2027, 1, 11, 9, 30),
                LocalDateTime.of(2027, 1, 11, 10, 30));

        assertFalse(patientAvailability.admet(slot));
    }

    @Test
    void shouldRejectSlotEndingAfterPatientAvailability() {
        Intervalle<LocalDateTime> slot = new Intervalle<>(
                LocalDateTime.of(2027, 1, 11, 11, 30),
                LocalDateTime.of(2027, 1, 11, 12, 30));

        assertFalse(patientAvailability.admet(slot));
    }

    @Test
    void shouldAcceptSlotMatchingAvailabilityBoundaries() {
        Intervalle<LocalDateTime> slot = new Intervalle<>(
                LocalDateTime.of(2027, 1, 11, 10, 0),
                LocalDateTime.of(2027, 1, 11, 12, 0));

        assertTrue(patientAvailability.admet(slot));
    }

    @Test
    void shouldRejectSlotStartingOneMinuteBeforeAvailability() {
        DisponiblePatient availability = new DisponiblePatient(
                DayOfWeek.MONDAY,
                new Intervalle<>(
                        LocalTime.of(10, 1),
                        LocalTime.of(12, 0)));

        Intervalle<LocalDateTime> slot = new Intervalle<>(
                LocalDateTime.of(2027, 1, 11, 10, 0),
                LocalDateTime.of(2027, 1, 11, 10, 30));

        assertFalse(availability.admet(slot));
    }

    @Test
    void shouldRejectSlotCrossingMidnight() {
        Intervalle<LocalDateTime> slot = new Intervalle<>(
                LocalDateTime.of(2027, 1, 11, 23, 30),
                LocalDateTime.of(2027, 1, 12, 0, 30));

        assertFalse(patientAvailability.admet(slot));
    }

    @Test
    void shouldRejectNullSlot() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> patientAvailability.admet(null));

        assertEquals(
                "A valid time slot is required",
                exception.getMessage());
    }
}
