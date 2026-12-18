package com.doctopaslibre.mondocteur.service.parcours;

import java.time.LocalDateTime;

import com.doctopaslibre.mondocteur.model.planification.Intervalle;

/**
 * Booking handoff boundary (P.S.8 belongs to David, not to Lot 3).
 *
 * Minimal information a booking needs from a confirmed recommendation. No team class
 * implements this yet, so ParcoursService reports the dependency as missing. Lot 3
 * never creates, changes or cancels an appointment itself.
 */
public interface PriseRendezVous {

    void reserver(Integer patientId, Integer medecinId, Integer specialiteId,
                  Intervalle<LocalDateTime> creneau);
}
