package com.doctopaslibre.mondocteur.model.parcours;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import com.doctopaslibre.mondocteur.entity.Specialite;
import com.doctopaslibre.mondocteur.model.planification.Disponible;
import com.doctopaslibre.mondocteur.model.planification.Intervalle;
import com.doctopaslibre.mondocteur.model.planification.Zone;

/**
 * Plans and replans medical pathways from domain objects supplied by the caller.
 *
 * It only recommends: it never creates, confirms or cancels an appointment. Existing
 * appointments are consumed as occupation intervals held by ProfilPatient and
 * OffrePraticien; the caller decides which team appointments count as occupied.
 * It reads no repository and has no dependency on controllers or persistence.
 */
public class ParcoursPlanner {

    // Unknown distance sorts after every known distance; it is never treated as zero.
    private static final double DISTANCE_INCONNUE = Double.POSITIVE_INFINITY;

    private final List<OffrePraticien> offres;
    private final Clock clock;
    private final Supplier<String> codeGenerator;
    private final ControleCapacite controleCapacite;

    /** Planner without capacity hook: an existing appointment of the practitioner blocks the slot. */
    public ParcoursPlanner(
            List<OffrePraticien> offres,
            Clock clock,
            Supplier<String> codeGenerator) {

        this(offres, clock, codeGenerator, null);
    }

    /**
     * Planner with an optional capacity hook (null = no hook). With a hook, the hook alone
     * decides whether the practitioner can take the slot: the existing appointments of the
     * offer are not used, so a multi-appointment specialty can accept an overlapping slot.
     */
    public ParcoursPlanner(
            List<OffrePraticien> offres,
            Clock clock,
            Supplier<String> codeGenerator,
            ControleCapacite controleCapacite) {

        if (offres == null || clock == null || codeGenerator == null) {
            throw new IllegalArgumentException(
                    "Planner dependencies are required");
        }

        this.offres = new ArrayList<>(offres);
        this.clock = clock;
        this.codeGenerator = codeGenerator;
        this.controleCapacite = controleCapacite;
    }

    /**
     * Generates an ordered pathway: the steps follow the order of the request.
     * An unordered request is rejected (unordered planning is not implemented).
     *
     * @return the pathway, or empty if a complete pathway cannot be built
     */
    public Optional<Parcours> planOrdonne(
            ProfilPatient patient, DemandeParcours demande) {

        if (patient == null || demande == null) {
            throw new IllegalArgumentException(
                    "Patient and request are required");
        }

        if (!demande.isOrdonne()) {
            throw new IllegalArgumentException(
                    "An ordered request is required");
        }

        // Without declared patient availability, no slot can be proposed.
        if (patient.getDisponibilites().isEmpty()
                || demande.getOrientations().isEmpty()) {
            return Optional.empty();
        }

        Parcours parcours = new Parcours(
                codeGenerator.get(), patient, demande, LocalDateTime.now(clock));

        for (int rang = 1; rang <= demande.getOrientations().size(); rang++) {

            Specialite specialite = demande.getOrientations().get(rang - 1);

            Optional<Candidate> candidate =
                    findCandidate(parcours, specialite, rang, null);

            if (candidate.isEmpty()) {
                return Optional.empty();
            }

            Candidate selected = candidate.get();

            parcours.ajouterEtape(new Recommendation(
                    codeGenerator.get(),
                    parcours,
                    rang,
                    specialite,
                    selected.offre(),
                    selected.creneau(),
                    Recommendation.Statut.PROPOSED
            ));
        }

        return Optional.of(parcours);
    }

    /**
     * Recalculates one step (for example when its slot is no longer free) while
     * preserving the other steps. The current practitioner may be proposed again.
     */
    public Optional<Recommendation> replanEtape(Parcours parcours, int rang) {
        return replacer(parcours, rang, false);
    }

    /**
     * Replaces the practitioner of one step: same rank and specialty, another
     * practitioner. The other steps are preserved.
     */
    public Optional<Recommendation> remplacerPraticien(Parcours parcours, int rang) {
        return replacer(parcours, rang, true);
    }

    // Shared by replanEtape and remplacerPraticien; the new step replaces the old one.
    private Optional<Recommendation> replacer(
            Parcours parcours, int rang, boolean autrePraticien) {

        if (parcours == null) {
            throw new IllegalArgumentException("A parcours is required");
        }

        Recommendation old = null;
        for (Recommendation etape : parcours.getEtapes()) {
            if (etape.getRang() == rang) {
                old = etape;
            }
        }

        if (old == null) {
            throw new IllegalArgumentException("Step rank not found");
        }

        Integer medecinExclu = null;
        if (autrePraticien) {
            medecinExclu = old.getOffre().getMedecinId();
        }

        Optional<Candidate> candidate =
                findCandidate(parcours, old.getSpecialite(), rang, medecinExclu);

        if (candidate.isEmpty()) {
            return Optional.empty();
        }

        Candidate selected = candidate.get();

        // The recommendation is immutable: a new one replaces the old one.
        Recommendation replacement = new Recommendation(
                codeGenerator.get(),
                parcours,
                rang,
                old.getSpecialite(),
                selected.offre(),
                selected.creneau(),
                Recommendation.Statut.PROPOSED
        );

        parcours.remplacerEtape(replacement);

        return Optional.of(replacement);
    }

    // Finds the best offer and slot for the step with the given rank.
    // The step already stored with this rank (if any) is ignored.
    // medecinExclu (may be null) is a practitioner that must not be proposed.
    private Optional<Candidate> findCandidate(
            Parcours parcours, Specialite specialite, int rang, Integer medecinExclu) {

        ProfilPatient patient = parcours.getPatient();

        LocalDateTime earliestStart = LocalDateTime.now(clock);
        LocalDateTime latestEnd = LocalDateTime.MAX;

        // Only an ordered pathway imposes a sequence between its steps.
        if (parcours.isOrdonne()) {
            for (Recommendation etape : parcours.getEtapes()) {
                if (etape.getRang() < rang
                        && etape.getCreneau().getFin().isAfter(earliestStart)) {
                    earliestStart = etape.getCreneau().getFin();
                }
                if (etape.getRang() > rang
                        && etape.getCreneau().getDebut().isBefore(latestEnd)) {
                    latestEnd = etape.getCreneau().getDebut();
                }
            }
        }

        List<Candidate> candidates = new ArrayList<>();

        for (OffrePraticien offre : offres) {

            // The verification rule is provisional (see the H2 report).
            if (!offre.isVerifie() || !offre.proposeSpecialite(specialite)) {
                continue;
            }

            if (medecinExclu != null && medecinExclu.equals(offre.getMedecinId())) {
                continue;
            }

            // Slots are generated from the availability windows, so each slot is
            // inside a window. The location is that of the window, not of the practitioner.
            for (Disponible disponible : offre.getDisponibles()) {

                if (!respecteZonePreferee(patient, disponible)) {
                    continue;
                }

                double distance = distanceKm(patient, disponible);

                for (Intervalle<LocalDateTime> creneau :
                        disponible.getCreneaux(offre.getDureeCreneau())) {

                    if (creneau.getDebut().isBefore(earliestStart)
                            || creneau.getFin().isAfter(latestEnd)
                            || !patient.estDisponible(creneau)
                            || !offre.estLibreDeContraintes(creneau)
                            || patient.estOccupe(creneau)
                            || overlapsPathwayStep(parcours, creneau, rang)
                            || !practitionerCanTake(offre, creneau)) {
                        continue;
                    }

                    candidates.add(new Candidate(offre, creneau, distance));
                }
            }
        }

        // Earliest start, then smallest known distance, then smallest practitioner id
        // (numeric comparison). Equal candidates keep the order of the offers list.
        return candidates.stream().min(
                Comparator.comparing(
                        (Candidate c) -> c.creneau().getDebut())
                        .thenComparingDouble(Candidate::distance)
                        .thenComparing(c -> c.offre().getMedecinId())
        );
    }

    // Capacity check, done last so that the hook is only asked about otherwise valid slots.
    // Without hook: any existing appointment of the offer blocks the slot (capacity 1 fallback).
    private boolean practitionerCanTake(OffrePraticien offre, Intervalle<LocalDateTime> creneau) {

        if (controleCapacite == null) {
            return !offre.estOccupe(creneau);
        }
        return controleCapacite.accepte(
                offre.getMedecinId(), offre.getPratique().getId().getCodespe(), creneau);
    }

    // Without a preferred zone there is no geographical filtering. With a zone, a window
    // whose location is unknown cannot be verified, so it is rejected.
    private boolean respecteZonePreferee(ProfilPatient patient, Disponible disponible) {

        Optional<Zone> zone = patient.getZonePreferee();

        if (zone.isEmpty()) {
            return true;
        }
        if (disponible.getLieu() == null) {
            return false;
        }
        return zone.get().contient(disponible);
    }

    // Distance from the patient position to the window location; unknown if either is missing.
    private double distanceKm(ProfilPatient patient, Disponible disponible) {

        if (patient.getLieu() == null || disponible.getLieu() == null) {
            return DISTANCE_INCONNUE;
        }
        return patient.distanceVers(disponible);
    }

    // Excludes overlapping steps of the same pathway, except the step with the given rank.
    private boolean overlapsPathwayStep(
            Parcours parcours, Intervalle<LocalDateTime> creneau, int rang) {

        for (Recommendation etape : parcours.getEtapes()) {
            if (etape.getRang() != rang && etape.getCreneau().chevauche(creneau)) {
                return true;
            }
        }
        return false;
    }

    // Internal data structure for a feasible offer and time-slot pair.
    private record Candidate(
            OffrePraticien offre,
            Intervalle<LocalDateTime> creneau,
            double distance) {
    }
}
