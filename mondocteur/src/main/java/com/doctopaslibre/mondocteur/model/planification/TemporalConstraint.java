package com.doctopaslibre.mondocteur.model.planification;

import java.time.LocalDateTime;

/**
 * Defines a temporal rule that accepts or rejects a concrete appointment slot.
 *
 * Implementations:
 * - Disponible: practitioner availability.
 * - DisponiblePatient: recurring patient availability.
 * - Indisponiblite: practitioner unavailability.
 *
 * @author DoctoPasLibre - Lot 3
 */
@FunctionalInterface
public interface TemporalConstraint {

    /**
     * Checks whether the given appointment slot satisfies this constraint.
     *
     * @param creneau the concrete appointment interval
     * @return true if the interval is accepted, false otherwise
     * @throws IllegalArgumentException if creneau is null
     */
    boolean admet(Intervalle<LocalDateTime> creneau);
}