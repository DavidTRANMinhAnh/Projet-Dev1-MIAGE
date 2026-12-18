package com.doctopaslibre.mondocteur.model.parcours;

import java.time.LocalDateTime;

import com.doctopaslibre.mondocteur.model.planification.Intervalle;

/**
 * Lot 3 capacity hook used by ParcoursPlanner during the candidate search.
 *
 * It answers one question: can this practitioner-specialty offering accept one more
 * appointment during this slot? Counting the existing appointments against the capacity
 * is the job of the appointment module (David), never of Lot 3. The planner only skips
 * the slots that are refused and keeps searching.
 */
public interface ControleCapacite {

    boolean accepte(Integer medecinId, Integer specialiteId, Intervalle<LocalDateTime> creneau);
}
