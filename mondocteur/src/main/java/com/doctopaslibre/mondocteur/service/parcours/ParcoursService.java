package com.doctopaslibre.mondocteur.service.parcours;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.doctopaslibre.mondocteur.model.Abonnement;
import com.doctopaslibre.mondocteur.model.parcours.ControleCapacite;
import com.doctopaslibre.mondocteur.model.parcours.DemandeParcours;
import com.doctopaslibre.mondocteur.model.parcours.OffrePraticien;
import com.doctopaslibre.mondocteur.model.parcours.Parcours;
import com.doctopaslibre.mondocteur.model.parcours.ParcoursPlanner;
import com.doctopaslibre.mondocteur.model.parcours.ProfilPatient;
import com.doctopaslibre.mondocteur.model.parcours.Recommendation;
import com.doctopaslibre.mondocteur.model.planification.Coordonnees;
import com.doctopaslibre.mondocteur.model.planification.Zone;

/**
 * Application service of Lot 3 (H5): orchestrates the pathway workflow.
 *
 * It coordinates ParcoursDonneesService (data), ParcoursPlanner (algorithm) and the
 * optional external contracts (capacity, rating, booking). It does not read
 * repositories, rank candidates, count capacity or create appointments. The capacity
 * contract, when connected, is given to the planner and used during the candidate search. The service is
 * stateless: the caller keeps the Parcours between calls (the team has no table for a
 * pathway proposal).
 */
@Service
public class ParcoursService {

    /** Provisional planning horizon (days after today), the team defines none. */
    public static final int HORIZON_JOURS_PAR_DEFAUT = 30;

    /** Result of the handoff to the booking module. */
    public enum Transmission {
        TRANSMIS,
        SERVICE_RESERVATION_ABSENT
    }

    private final ParcoursDonneesService donnees;
    private final Clock clock;
    private final Optional<CapaciteRendezVous> capacite;
    private final Optional<EvaluationPraticien> evaluation;
    private final Optional<PriseRendezVous> reservation;

    /** Paris time: slot times are local date-times in France [provisional]. */
    private static final ZoneId FUSEAU = ZoneId.of("Europe/Paris");

    /**
     * Constructor used by Spring (decision D15: no Clock bean). The three optional
     * contracts have no implementation in the team code yet.
     */
    @Autowired
    public ParcoursService(ParcoursDonneesService donnees,
                           Optional<CapaciteRendezVous> capacite,
                           Optional<EvaluationPraticien> evaluation,
                           Optional<PriseRendezVous> reservation) {
        this(donnees, Clock.system(FUSEAU), capacite, evaluation, reservation);
    }

    /** Constructor with an explicit clock, for tests. */
    public ParcoursService(ParcoursDonneesService donnees, Clock clock,
                           Optional<CapaciteRendezVous> capacite,
                           Optional<EvaluationPraticien> evaluation,
                           Optional<PriseRendezVous> reservation) {
        if (donnees == null || clock == null || capacite == null
                || evaluation == null || reservation == null) {
            throw new IllegalArgumentException("Service dependencies are required");
        }
        this.donnees = donnees;
        this.clock = clock;
        this.capacite = capacite;
        this.evaluation = evaluation;
        this.reservation = reservation;
    }

    // ------------------------------------------------------------ propose

    /** Proposes a pathway over the default horizon. */
    public PropositionParcours proposerParcours(Integer patientId, PrescriptionParcours prescription,
                                                Coordonnees position, Zone zonePreferee) {
        return proposerParcours(patientId, prescription, position, zonePreferee, HORIZON_JOURS_PAR_DEFAUT);
    }

    /**
     * Proposes an ordered pathway for a Sante+ patient.
     *
     * @param position      patient position, null if unknown (H3 missing-location policy applies)
     * @param zonePreferee  preferred zone, null if none
     * @param horizonJours  number of days planned from today (must be positive)
     * @throws IllegalArgumentException for a missing argument, a non-positive horizon,
     *         an empty specialty list, an unknown patient or an unknown specialty
     */
    public PropositionParcours proposerParcours(Integer patientId, PrescriptionParcours prescription,
                                                Coordonnees position, Zone zonePreferee, int horizonJours) {
        if (patientId == null || prescription == null) {
            throw new IllegalArgumentException("patientId and prescription are required");
        }
        if (horizonJours <= 0) {
            throw new IllegalArgumentException("The planning horizon must be positive");
        }
        if (prescription.getSpecialiteIds().isEmpty()) {
            throw new IllegalArgumentException("At least one specialty is required");
        }

        ProfilPatient profil = donnees.construireProfilPatient(patientId, position, zonePreferee);
        // A missing subscription is never treated as eligible.
        // Only a Patient has a subscription: any other account is never Santé+.
        if (!(profil.getUtilisateur() instanceof com.doctopaslibre.mondocteur.entity.Patient p)
                || !Abonnement.SANTE_PLUS.correspond(p.getAbonement())) {
            return refus(PropositionParcours.Statut.NON_SANTE_PLUS);
        }

        DemandeParcours demande = donnees.construireDemande(
                prescription.getSpecialiteIds(), prescription.isOrdonne());
        // Unordered planning is not implemented and an unordered request is never turned into an ordered one.
        if (!demande.isOrdonne()) {
            return refus(PropositionParcours.Statut.NON_ORDONNE_NON_SUPPORTE);
        }

        LocalDate debut = LocalDate.now(clock);
        List<OffrePraticien> offres = donnees.chargerOffres(
                demande.getOrientations(), debut, debut.plusDays(horizonJours));

        Optional<Parcours> resultat;
        try {
            resultat = creerPlanner(offres).planOrdonne(profil, demande);
        } catch (RuntimeException e) {
            if (capacite.isEmpty() || e instanceof IllegalArgumentException) {
                throw e;
            }
            // Fail closed: when the capacity service fails, no slot is proposed.
            return refus(PropositionParcours.Statut.CAPACITE_INDISPONIBLE);
        }
        if (resultat.isEmpty()) {
            return refus(PropositionParcours.Statut.AUCUN_PARCOURS);
        }
        Parcours parcours = resultat.get();
        return new PropositionParcours(PropositionParcours.Statut.PROPOSE,
                parcours, capacite.isPresent(), lireNotes(parcours));
    }

    // ------------------------------------------------- patient validation

    /**
     * The patient validates the whole pathway: every PROPOSED step becomes CONFIRMED.
     * CONFIRMED is the patient's acceptance of a recommendation, not an appointment.
     *
     * @throws IllegalStateException if a step was rejected
     */
    public void confirmerParcours(Parcours parcours) {
        if (parcours == null) {
            throw new IllegalArgumentException("A parcours is required");
        }
        for (Recommendation etape : parcours.getEtapes()) {
            if (etape.getStatut() == Recommendation.Statut.REJECTED) {
                throw new IllegalStateException("A rejected step cannot be confirmed");
            }
        }
        // Copy the list: replacing a step changes the pathway list.
        List<Recommendation> etapes = new ArrayList<>(parcours.getEtapes());
        for (Recommendation etape : etapes) {
            if (etape.getStatut() == Recommendation.Statut.PROPOSED) {
                parcours.remplacerEtape(new Recommendation(
                        etape.getCode(), parcours, etape.getRang(), etape.getSpecialite(),
                        etape.getOffre(), etape.getCreneau(), Recommendation.Statut.CONFIRMED));
            }
        }
    }

    // ------------------------------------------------ replanning and replacement

    /**
     * Replans one step (for example when its slot is no longer free): same rank and
     * specialty; the same practitioner may be proposed again. The offers are reloaded,
     * then the H3 replanning logic runs.
     *
     * @return the new PROPOSED step, or empty when no slot is possible: the pathway is unchanged
     * @throws IllegalArgumentException if the rank does not exist
     * @throws IllegalStateException if the capacity service fails (the pathway is unchanged)
     */
    public Optional<Recommendation> replanifierEtape(Parcours parcours, int rang) {
        ParcoursPlanner planner = plannerPourEtape(parcours, rang);
        try {
            return planner.replanEtape(parcours, rang);
        } catch (RuntimeException e) {
            throw capaciteIndisponible(e);
        }
    }

    /**
     * The patient asks for another practitioner for one step (P.S+.12): the current
     * practitioner is excluded. The offers are reloaded, then the H3 replacement logic runs.
     *
     * @return the new PROPOSED step, or empty when no other practitioner is possible: the
     *         pathway is unchanged
     * @throws IllegalArgumentException if the rank does not exist
     * @throws IllegalStateException if the capacity service fails (the pathway is unchanged)
     */
    public Optional<Recommendation> remplacerPraticien(Parcours parcours, int rang) {
        ParcoursPlanner planner = plannerPourEtape(parcours, rang);
        try {
            return planner.remplacerPraticien(parcours, rang);
        } catch (RuntimeException e) {
            throw capaciteIndisponible(e);
        }
    }

    // ------------------------------------------------------ booking handoff

    /**
     * Hands the confirmed steps to the booking module, in rank order. Lot 3 creates no
     * appointment: the booking module decides what to do with each request.
     *
     * @throws IllegalStateException if a step is not CONFIRMED
     */
    public Transmission transmettreAuxReservations(Parcours parcours) {
        if (parcours == null) {
            throw new IllegalArgumentException("A parcours is required");
        }
        for (Recommendation etape : parcours.getEtapes()) {
            if (etape.getStatut() != Recommendation.Statut.CONFIRMED) {
                throw new IllegalStateException("Every step must be confirmed before the handoff");
            }
        }
        if (reservation.isEmpty()) {
            return Transmission.SERVICE_RESERVATION_ABSENT;
        }
        Integer patientId = parcours.getPatient().getUtilisateur().getId();
        for (Recommendation etape : parcours.getEtapes()) {
            reservation.get().reserver(patientId, etape.getOffre().getMedecinId(),
                    etape.getSpecialite().getId(), etape.getCreneau());
        }
        return Transmission.TRANSMIS;
    }

    // ---------------------------------------------------------------- helpers

    private ParcoursPlanner creerPlanner(List<OffrePraticien> offres) {
        ControleCapacite controle = null;
        if (capacite.isPresent()) {
            controle = capacite.get()::estCreneauDisponible;
        }
        return new ParcoursPlanner(offres, clock, () -> UUID.randomUUID().toString(), controle);
    }

    // Checks the arguments of a step use case and builds a planner on freshly loaded offers.
    private ParcoursPlanner plannerPourEtape(Parcours parcours, int rang) {
        if (parcours == null) {
            throw new IllegalArgumentException("A parcours is required");
        }
        boolean trouve = false;
        for (Recommendation etape : parcours.getEtapes()) {
            if (etape.getRang() == rang) {
                trouve = true;
            }
        }
        if (!trouve) {
            throw new IllegalArgumentException("Step rank not found");
        }
        LocalDate debut = LocalDate.now(clock);
        List<OffrePraticien> offres = donnees.chargerOffres(
                parcours.getDemande().getOrientations(), debut, debut.plusDays(HORIZON_JOURS_PAR_DEFAUT));
        return creerPlanner(offres);
    }

    // Only a failure of the connected capacity service is translated; anything else is rethrown.
    private RuntimeException capaciteIndisponible(RuntimeException e) {
        if (capacite.isEmpty() || e instanceof IllegalArgumentException) {
            return e;
        }
        return new IllegalStateException("Capacity service unavailable", e);
    }

    private PropositionParcours refus(PropositionParcours.Statut statut) {
        return new PropositionParcours(statut, null, false, new HashMap<>());
    }

    /** Ratings are only displayed; an unavailable service simply gives no rating. */
    private Map<Integer, Double> lireNotes(Parcours parcours) {
        Map<Integer, Double> notes = new HashMap<>();
        if (evaluation.isEmpty()) {
            return notes;
        }
        for (Recommendation etape : parcours.getEtapes()) {
            try {
                Optional<Double> note = evaluation.get().noteMoyenne(
                        etape.getOffre().getMedecinId(), etape.getSpecialite().getId());
                if (note.isPresent()) {
                    notes.put(etape.getRang(), note.get());
                }
            } catch (RuntimeException e) {
                // no rating for this step
            }
        }
        return notes;
    }
}
