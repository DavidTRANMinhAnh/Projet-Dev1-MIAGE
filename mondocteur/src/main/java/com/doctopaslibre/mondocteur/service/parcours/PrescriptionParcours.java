package com.doctopaslibre.mondocteur.service.parcours;

import java.util.ArrayList;
import java.util.List;

/**
 * Input contract: what Lot 3 needs from the digital prescription (M.8, P.S+.8).
 *
 * The team prescription code (Prescrit, Ordonancer, PrescriptionService) does not expose
 * the requested specialists, their order or the ordered flag, and Lot 3 does not
 * implement the prescription. The prescription module (or the caller) fills this object;
 * Lot 3 never creates a prescription.
 */
public class PrescriptionParcours {

    private final List<Integer> specialiteIds;
    private final boolean ordonne;

    /** specialiteIds is in prescription order; it may be empty here, the service rejects it. */
    public PrescriptionParcours(List<Integer> specialiteIds, boolean ordonne) {
        if (specialiteIds == null) {
            throw new IllegalArgumentException("specialiteIds is required");
        }
        this.specialiteIds = new ArrayList<>(specialiteIds);
        this.ordonne = ordonne;
    }

    public List<Integer> getSpecialiteIds() {
        return new ArrayList<>(specialiteIds);
    }

    public boolean isOrdonne() {
        return ordonne;
    }
}
