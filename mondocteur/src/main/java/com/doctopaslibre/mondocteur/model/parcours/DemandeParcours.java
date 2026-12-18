package com.doctopaslibre.mondocteur.model.parcours;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.doctopaslibre.mondocteur.entity.Specialite;

/**
 * Input contract between the prescription functionality and the pathway planning:
 * the specialties to visit (in prescription order) and whether that order is binding.
 *
 * The team prescription code does not expose this information yet, so the caller
 * builds this object. Nothing is stored or read from the database here.
 */
public class DemandeParcours {

    private final List<Specialite> orientations;
    private final boolean ordonne;

    public DemandeParcours(List<Specialite> orientations, boolean ordonne) {
        if (orientations == null) {
            throw new IllegalArgumentException("orientations is required");
        }
        for (Specialite specialite : orientations) {
            if (specialite == null) {
                throw new IllegalArgumentException("orientations must not contain null");
            }
        }

        // Defensive copy: later changes to the caller's list must not alter the request.
        this.orientations = new ArrayList<>(orientations);
        this.ordonne = ordonne;
    }

    /** Specialties in prescription order (read-only view). */
    public List<Specialite> getOrientations() {
        return Collections.unmodifiableList(orientations);
    }

    public boolean isOrdonne() {
        return ordonne;
    }
}
