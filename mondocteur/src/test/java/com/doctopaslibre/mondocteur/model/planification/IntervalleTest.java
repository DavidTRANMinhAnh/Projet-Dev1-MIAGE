
package com.doctopaslibre.mondocteur.model.planification;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

class IntervalleTest {

    // ==========================================
    // 1. Overlap tests
    // ==========================================

    @Test
    void shouldDetectOverlappingIntervals() {
        Intervalle<LocalDateTime> a = new Intervalle<>(
                LocalDateTime.of(2027, 1, 12, 9, 0),
                LocalDateTime.of(2027, 1, 12, 10, 0));

        Intervalle<LocalDateTime> b = new Intervalle<>(
                LocalDateTime.of(2027, 1, 12, 9, 30),
                LocalDateTime.of(2027, 1, 12, 10, 30));

        assertTrue(a.chevauche(b));
        assertTrue(b.chevauche(a));
    }

    @Test
    void shouldNotDetectAdjacentIntervalsAsOverlapping() {
        Intervalle<LocalTime> a = new Intervalle<>(
                LocalTime.of(9, 0),
                LocalTime.of(9, 30));

        Intervalle<LocalTime> b = new Intervalle<>(
                LocalTime.of(9, 30),
                LocalTime.of(10, 0));

        assertFalse(a.chevauche(b));
        assertFalse(b.chevauche(a));
    }

    @Test
    void shouldNotDetectIndependentIntervalsAsOverlapping() {
        Intervalle<LocalTime> a = new Intervalle<>(
                LocalTime.of(9, 0),
                LocalTime.of(9, 30));

        Intervalle<LocalTime> b = new Intervalle<>(
                LocalTime.of(10, 0),
                LocalTime.of(10, 30));

        assertFalse(a.chevauche(b));
    }

    @Test
    void shouldDetectEqualIntervalsAsOverlapping() {
        Intervalle<LocalTime> a = new Intervalle<>(
                LocalTime.of(9, 0),
                LocalTime.of(10, 0));

        Intervalle<LocalTime> b = new Intervalle<>(
                LocalTime.of(9, 0),
                LocalTime.of(10, 0));

        assertTrue(a.chevauche(b));
    }


    // ==========================================
    // 2. Containment tests
    // ==========================================

    @Test
    void shouldDetectFullContainment() {
        Intervalle<LocalTime> a = new Intervalle<>(
                LocalTime.of(9, 0),
                LocalTime.of(12, 0));

        Intervalle<LocalTime> b = new Intervalle<>(
                LocalTime.of(10, 0),
                LocalTime.of(11, 0));

        assertTrue(a.contient(b));
        assertFalse(b.contient(a));
    }

    @Test
    void shouldDetectEqualIntervalsAsContainingEachOther() {
        Intervalle<LocalTime> a = new Intervalle<>(
                LocalTime.of(9, 0),
                LocalTime.of(10, 0));

        Intervalle<LocalTime> b = new Intervalle<>(
                LocalTime.of(9, 0),
                LocalTime.of(10, 0));

        assertTrue(a.contient(b));
        assertTrue(b.contient(a));
    }

    @Test
    void shouldNotDetectPartialOverlapAsContainment() {
        Intervalle<LocalTime> a = new Intervalle<>(
                LocalTime.of(9, 0),
                LocalTime.of(10, 0));

        Intervalle<LocalTime> b = new Intervalle<>(
                LocalTime.of(9, 30),
                LocalTime.of(10, 30));

        assertFalse(a.contient(b));
        assertFalse(b.contient(a));
    }

    // Case 1: Same starting point
    @Test
    void shouldAcceptEqualStartingPointForContainment() {
        Intervalle<LocalTime> a = new Intervalle<>(
                LocalTime.of(9, 0),
                LocalTime.of(12, 0));

        Intervalle<LocalTime> b = new Intervalle<>(
                LocalTime.of(9, 0),
                LocalTime.of(10, 0));

        assertTrue(a.contient(b));
    }

    // Case 2: Same ending point
    @Test
    void shouldAcceptEqualEndingPointForContainment() {
        Intervalle<LocalTime> a = new Intervalle<>(
                LocalTime.of(9, 0),
                LocalTime.of(12, 0));

        Intervalle<LocalTime> b = new Intervalle<>(
                LocalTime.of(10, 0),
                LocalTime.of(12, 0));

        assertTrue(a.contient(b));
    }

    // Case 3: B extends before A
    @Test
    void shouldRejectIntervalStartingBeforeCurrentInterval() {
        Intervalle<LocalTime> a = new Intervalle<>(
                LocalTime.of(9, 0),
                LocalTime.of(12, 0));

        Intervalle<LocalTime> b = new Intervalle<>(
                LocalTime.of(8, 0),
                LocalTime.of(10, 0));

        assertFalse(a.contient(b));
    }

    // Case 4: B extends after A
    @Test
    void shouldRejectIntervalEndingAfterCurrentInterval() {
        Intervalle<LocalTime> a = new Intervalle<>(
                LocalTime.of(9, 0),
                LocalTime.of(12, 0));

        Intervalle<LocalTime> b = new Intervalle<>(
                LocalTime.of(10, 0),
                LocalTime.of(13, 0));

        assertFalse(a.contient(b));
    }

    // Case 5: Completely independent intervals
    @Test
    void shouldRejectIndependentIntervalAsContainment() {
        Intervalle<LocalTime> a = new Intervalle<>(
                LocalTime.of(9, 0),
                LocalTime.of(12, 0));

        Intervalle<LocalTime> b = new Intervalle<>(
                LocalTime.of(13, 0),
                LocalTime.of(14, 0));

        assertFalse(a.contient(b));
    }


    // ==========================================
    // 3. Null argument tests
    // ==========================================

    @Test
    void shouldRejectNullInOverlap() {
        Intervalle<LocalTime> a = new Intervalle<>(
                LocalTime.of(9, 0),
                LocalTime.of(10, 0));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> a.chevauche(null));

        assertEquals(
                "autre is required",
                exception.getMessage());
    }

    @Test
    void shouldRejectNullInContainment() {
        Intervalle<LocalTime> a = new Intervalle<>(
                LocalTime.of(9, 0),
                LocalTime.of(10, 0));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> a.contient(null));

        assertEquals(
                "autre is required",
                exception.getMessage());
    }


    // ==========================================
    // 4. Logical properties
    // ==========================================

    @Test
    void overlapShouldBeSymmetric() {
        Intervalle<LocalTime> a = new Intervalle<>(
                LocalTime.of(9, 0),
                LocalTime.of(10, 0));

        Intervalle<LocalTime> b = new Intervalle<>(
                LocalTime.of(9, 30),
                LocalTime.of(10, 30));

        assertEquals(a.chevauche(b), b.chevauche(a));
    }

    @Test
    void containmentShouldImplyOverlap() {
        Intervalle<LocalTime> a = new Intervalle<>(
                LocalTime.of(9, 0),
                LocalTime.of(12, 0));

        Intervalle<LocalTime> b = new Intervalle<>(
                LocalTime.of(10, 0),
                LocalTime.of(11, 0));

        assertTrue(a.contient(b));
        assertTrue(a.chevauche(b));
    }
}
