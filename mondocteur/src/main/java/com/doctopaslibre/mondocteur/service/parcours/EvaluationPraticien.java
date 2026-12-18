package com.doctopaslibre.mondocteur.service.parcours;

import java.util.Optional;

/**
 * Integration contract for the rating of a practitioner-specialty offering (STEP 5).
 *
 * The rating data and its average belong to the team data layer: Lot 3 never computes
 * them. Lot 3 only decides how the result influences the ranking of the candidates.
 * No implementation exists in the team code yet (see the H4 report, section 8).
 */
public interface EvaluationPraticien {

    /** Average rating of the offering, or empty when it has not been rated. */
    Optional<Double> noteMoyenne(Integer medecinId, Integer specialiteId);
}
