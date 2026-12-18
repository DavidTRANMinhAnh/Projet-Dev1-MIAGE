package com.doctopaslibre.mondocteur.model.planification;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Duration;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

/**
 * Initial Smoke Test for DoctoPasLibre - Lot 3.
 *
 * PURPOSE:
 * This test verifies that:
 * 1. Maven can compile the existing business classes.
 * 2. JUnit 5 is correctly integrated into the project.
 * 3. The test environment can access the Intervalle class.
 * 4. An existing Intervalle method returns the expected result.
 *
 * A smoke test is a basic test used to verify that the
 * essential technical components work before further development.
 *
 * IMPORTANT:
 * This test does not validate the complete Parcours algorithm.
 */
class SmokeTest {

    /**
     * Verifies the duration calculation of a Intervalle interval.
     *
     * Test scenario:
     * - Start: 12 January 2027 at 09:00
     * - End:   12 January 2027 at 09:30
     * - Expected duration: 30 minutes
     *
     * The test uses an existing Intervalle constructor and method.
     */
    @Test
    void shouldCalculateIntervalleDuration() {

        // Define the beginning of the test interval.
        LocalDateTime debut =
                LocalDateTime.of(2027, 1, 12, 9, 0);

        // Define the end of the test interval.
        LocalDateTime fin =
                LocalDateTime.of(2027, 1, 12, 9, 30);

        // Create a Intervalle interval using the existing business class.
        Intervalle<LocalDateTime> intervalle =
                new Intervalle<>(debut, fin);

        // Define the expected duration.
        Duration expectedDuration = Duration.ofMinutes(30);

        // Retrieve the actual duration calculated by Intervalle.
        Duration actualDuration = intervalle.getDuree();

        // Compare the expected result with the actual result.
        assertEquals(
                expectedDuration,
                actualDuration,
                "The Intervalle duration should be exactly 30 minutes."
        );
    }
}