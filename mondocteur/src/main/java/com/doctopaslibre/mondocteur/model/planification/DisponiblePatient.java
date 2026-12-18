package com.doctopaslibre.mondocteur.model.planification;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Weekly recurring availability of a patient.
 * Planning counterpart of the team entity Disponibilitepatient (day of week + clock range).
 * Not a subclass of Disponible: its shape (day of week + clock range) is different.
 */
public class DisponiblePatient implements TemporalConstraint {

    private final DayOfWeek jour;
    private final Intervalle<LocalTime> plage;

    public DisponiblePatient(DayOfWeek jour, Intervalle<LocalTime> plage) {
        this.jour = jour;
        this.plage = plage;
    }

    public DayOfWeek getJour() { return jour; }

    public Intervalle<LocalTime> getPlage() { return plage; }

    @Override
    public boolean admet(Intervalle<LocalDateTime> creneau) {
        if (creneau == null) {
            throw new IllegalArgumentException("A valid time slot is required");
        }

        LocalDateTime debut = creneau.getDebut();
        LocalDateTime fin = creneau.getFin();

        if (!debut.toLocalDate().equals(fin.toLocalDate())
                || debut.getDayOfWeek() != jour) {
            return false;
        }

        Intervalle<LocalTime> plageCandidate =
                new Intervalle<>(debut.toLocalTime(), fin.toLocalTime());

        return plage.contient(plageCandidate);
    }
}
