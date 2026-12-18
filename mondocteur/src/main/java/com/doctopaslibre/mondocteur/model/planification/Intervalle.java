package com.doctopaslibre.mondocteur.model.planification;

import java.time.Duration;
import java.time.temporal.Temporal;

/**
 * Immutable time interval [debut, fin).
 *
 * Generic on purpose: the same interval logic serves
 *  - Intervalle<LocalDateTime> : concrete dates (practitioner availability, appointments, pathway steps),
 *  - Intervalle<LocalTime>     : weekly clock ranges (recurring patient availability).
 * Mixing the two kinds is rejected by the compiler.
 *
 * Not to be confused with the team class model.Calendrier, which describes one
 * slot on a single day (date, start time, duration in minutes). Intervalle is
 * generic and can span several days or hold only clock times.
 */
public final class Intervalle<T extends Temporal & Comparable<? super T>> {

    private final T debut;
    private final T fin;

    public Intervalle(T debut, T fin) {
        if (debut == null || fin == null) {
            throw new IllegalArgumentException("debut and fin are required");
        }
        if (fin.compareTo(debut) <= 0) {
            throw new IllegalArgumentException("fin must be after debut");
        }
        this.debut = debut;
        this.fin = fin;
    }

    public T getDebut() { return debut; }

    public T getFin() { return fin; }

    /** Replaces the former getHeureFin() / duree attribute. */
    public Duration getDuree() {
        return Duration.between(debut, fin);
    }


    /**
     * Checks whether this interval overlaps with another interval.
     * Both intervals follow the half-open interval convention [start, end).
     *
     * @param autre the interval to compare with
     * @return true if the intervals overlap, false otherwise
     * @throws IllegalArgumentException if autre is null
     **/

    public boolean chevauche(Intervalle<T> autre) {
        
        if(autre == null) {throw new IllegalArgumentException("autre is required");}

        return this.debut.compareTo(autre.fin)<0 && autre.debut.compareTo(this.fin) < 0;
    }


    /**
     * Checks whether this interval contains another interval.
     * The current interval must fully contain the other interval.
     *
     * @param autre the interval to check
     * @return true if this interval contains autre, false otherwise
     * @throws IllegalArgumentException if autre is null
     */

    public boolean contient(Intervalle<T> autre) {

        if(autre == null) {throw new IllegalArgumentException("autre is required");}

        return this.debut.compareTo(autre.debut)<=0 && this.fin.compareTo(autre.fin) >= 0;
    }
}
