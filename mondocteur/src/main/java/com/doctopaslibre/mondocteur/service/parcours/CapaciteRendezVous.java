package com.doctopaslibre.mondocteur.service.parcours;

import java.time.LocalDateTime;

import com.doctopaslibre.mondocteur.model.planification.Intervalle;

/**
 * Integration contract for capacity validation (STEP 5).
 *
 * The capacity rule belongs to the appointment module (David): Lot 3 only asks the
 * question and uses the answer. No implementation exists in the team code yet, so
 * this contract is not wired anywhere in H4 (see the H4 report, section 7).
 */
public interface CapaciteRendezVous {

    /**
     * True if the practitioner-specialty offering can still accept an appointment
     * during the given slot.
     */
    boolean estCreneauDisponible(Integer medecinId, Integer specialiteId, Intervalle<LocalDateTime> creneau);
}
