package com.doctopaslibre.mondocteur.model.parcours;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


/**
 * Root object of a Sante+ pathway: the patient, the request (specialties and whether
 * their order is binding) and the proposed steps (Recommendation objects).
 * It lives in memory only: it is not the team entity Recomendation.
 */
public class Parcours {

    private final String code;
    private final ProfilPatient patient;
    private final DemandeParcours demande;
    private final LocalDateTime createdAt;
    private final List<Recommendation> etapes = new ArrayList<>();

    public Parcours(String code, ProfilPatient patient, DemandeParcours demande,
                    LocalDateTime createdAt) {

        if (code == null || patient == null || demande == null || createdAt == null) {
            throw new IllegalArgumentException("Pathway data is required");
        }

        this.code = code;
        this.patient = patient;
        this.demande = demande;
        this.createdAt = createdAt;
    }

    public String getCode() {
        return code;
    }

    public ProfilPatient getPatient() {
        return patient;
    }

    public DemandeParcours getDemande() {
        return demande;
    }

    // The request is the single source of truth for the ordered/unordered information.
    public boolean isOrdonne() {
        return demande.isOrdonne();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Exposes a read-only view to protect the internal collection.
    public List<Recommendation> getEtapes() {
        return Collections.unmodifiableList(etapes);
    }

    // Adds a step only if it belongs to this pathway and its rank is unique.
    public void ajouterEtape(Recommendation etape) {

        if (etape == null || etape.getParcours() != this) {
            throw new IllegalArgumentException(
                    "Recommendation must belong to this pathway");
        }

        for (Recommendation existing : etapes) {
            if (existing.getRang() == etape.getRang()) {
                throw new IllegalArgumentException(
                        "Recommendation rank already exists");
            }
        }

        etapes.add(etape);
        etapes.sort((a, b) ->
                Integer.compare(a.getRang(), b.getRang()));
    }

    // Replaces the step that has the same rank as the new one.
    public void remplacerEtape(Recommendation nouvelleEtape) {

        if (nouvelleEtape == null || nouvelleEtape.getParcours() != this) {
            throw new IllegalArgumentException(
                    "Replacement must belong to this pathway");
        }

        for (int i = 0; i < etapes.size(); i++) {
            if (etapes.get(i).getRang() == nouvelleEtape.getRang()) {
                etapes.set(i, nouvelleEtape);
                return;
            }
        }

        throw new IllegalArgumentException(
                "Recommendation rank not found");
    }
}
