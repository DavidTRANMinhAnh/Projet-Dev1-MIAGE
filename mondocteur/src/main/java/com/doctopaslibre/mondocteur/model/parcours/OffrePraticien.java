package com.doctopaslibre.mondocteur.model.parcours;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.doctopaslibre.mondocteur.entity.Pratique;
import com.doctopaslibre.mondocteur.entity.Specialite;
import com.doctopaslibre.mondocteur.model.planification.Coordonnees;
import com.doctopaslibre.mondocteur.model.planification.Disponible;
import com.doctopaslibre.mondocteur.model.planification.Indisponiblite;
import com.doctopaslibre.mondocteur.model.planification.Intervalle;

/**
 * What one practitioner offers for one specialty, as seen by the pathway planning.
 * It wraps the team relation Pratique (practitioner x specialty, never modified)
 * and adds what Pratique does not hold: the slot duration, the concrete availability
 * windows (each with its own location), the unavailability periods and the intervals
 * already occupied by appointments.
 *
 * Verification: the team model has no verification flag on the practitioner. The caller
 * computes it and passes it in; the rule proposed for the data adapter is in the H2 report.
 */
public class OffrePraticien {

    private final Pratique pratique;
    private final boolean verifie;
    private final Duration dureeCreneau;
    private final List<Disponible> disponibles = new ArrayList<>();
    private final List<Indisponiblite> indisponibilites = new ArrayList<>();
    private final List<Intervalle<LocalDateTime>> occupations = new ArrayList<>();

    public OffrePraticien(Pratique pratique, boolean verifie, Duration dureeCreneau) {
        if (pratique == null || pratique.getId() == null) {
            throw new IllegalArgumentException("pratique with an identifier is required");
        }
        if (dureeCreneau == null || dureeCreneau.isZero() || dureeCreneau.isNegative()) {
            throw new IllegalArgumentException("A positive duration is required");
        }
        this.pratique = pratique;
        this.verifie = verifie;
        this.dureeCreneau = dureeCreneau;
    }

    public void ajouterDisponible(Disponible disponible) {
        if (disponible == null) {
            throw new IllegalArgumentException("disponible is required");
        }
        disponibles.add(disponible);
    }

    public void ajouterIndisponibilite(Indisponiblite indisponibilite) {
        if (indisponibilite == null) {
            throw new IllegalArgumentException("indisponibilite is required");
        }
        indisponibilites.add(indisponibilite);
    }

    /** Adds the interval of an existing appointment of this practitioner. */
    public void ajouterOccupation(Intervalle<LocalDateTime> occupation) {
        if (occupation == null) {
            throw new IllegalArgumentException("occupation is required");
        }
        occupations.add(occupation);
    }

    /** True if this offer is for the given specialty (compared by identifier). */
    public boolean proposeSpecialite(Specialite specialite) {
        if (specialite == null) {
            throw new IllegalArgumentException("specialite is required");
        }
        return Objects.equals(pratique.getId().getCodespe(), specialite.getId());
    }

    /** True if one availability window fully contains the slot. */
    public boolean estDisponible(Intervalle<LocalDateTime> creneau) {
        if (creneau == null) {
            throw new IllegalArgumentException("creneau is required");
        }
        for (Disponible disponible : disponibles) {
            if (disponible.admet(creneau)) {
                return true;
            }
        }
        return false;
    }

    /** True if no unavailability period overlaps the slot. */
    public boolean estLibreDeContraintes(Intervalle<LocalDateTime> creneau) {
        if (creneau == null) {
            throw new IllegalArgumentException("creneau is required");
        }
        for (Indisponiblite indisponibilite : indisponibilites) {
            if (!indisponibilite.admet(creneau)) {
                return false;
            }
        }
        return true;
    }

    /** True if the slot overlaps an existing appointment of this practitioner. */
    public boolean estOccupe(Intervalle<LocalDateTime> creneau) {
        if (creneau == null) {
            throw new IllegalArgumentException("creneau is required");
        }
        for (Intervalle<LocalDateTime> occupation : occupations) {
            if (occupation.chevauche(creneau)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Location of the availability window that contains the slot (the first one if
     * several do). Empty when that window has no known location: nothing is
     * substituted. Throws IllegalArgumentException when no window contains the slot.
     */
    public Optional<Coordonnees> getLieuDuCreneau(Intervalle<LocalDateTime> creneau) {
        if (creneau == null) {
            throw new IllegalArgumentException("creneau is required");
        }
        for (Disponible disponible : disponibles) {
            if (disponible.admet(creneau)) {
                return Optional.ofNullable(disponible.getLieu());
            }
        }
        throw new IllegalArgumentException("No availability contains this slot");
    }

    /** Identifier of the practitioner (read from the composite key, no database access). */
    public Integer getMedecinId() {
        return pratique.getId().getCode();
    }

    public Pratique getPratique() {
        return pratique;
    }

    public boolean isVerifie() {
        return verifie;
    }

    public Duration getDureeCreneau() {
        return dureeCreneau;
    }

    public List<Disponible> getDisponibles() {
        return Collections.unmodifiableList(disponibles);
    }
}
