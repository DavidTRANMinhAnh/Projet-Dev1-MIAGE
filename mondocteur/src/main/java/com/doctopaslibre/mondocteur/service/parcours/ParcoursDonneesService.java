package com.doctopaslibre.mondocteur.service.parcours;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.doctopaslibre.mondocteur.entity.Diplomer;
import com.doctopaslibre.mondocteur.entity.Disponibilite;
import com.doctopaslibre.mondocteur.entity.Disponibilitepatient;
import com.doctopaslibre.mondocteur.entity.Indisponibilite;
import com.doctopaslibre.mondocteur.entity.Lieu;
import com.doctopaslibre.mondocteur.entity.Pratique;
import com.doctopaslibre.mondocteur.entity.Rendezvous;
import com.doctopaslibre.mondocteur.entity.Specialite;
import com.doctopaslibre.mondocteur.entity.Utilisateur;
import com.doctopaslibre.mondocteur.model.parcours.DemandeParcours;
import com.doctopaslibre.mondocteur.model.parcours.OffrePraticien;
import com.doctopaslibre.mondocteur.model.parcours.ProfilPatient;
import com.doctopaslibre.mondocteur.model.planification.Coordonnees;
import com.doctopaslibre.mondocteur.model.planification.Disponible;
import com.doctopaslibre.mondocteur.model.planification.DisponiblePatient;
import com.doctopaslibre.mondocteur.model.planification.Indisponiblite;
import com.doctopaslibre.mondocteur.model.planification.Intervalle;
import com.doctopaslibre.mondocteur.model.planification.Zone;
import com.doctopaslibre.mondocteur.repository.DiplomerRepository;
import com.doctopaslibre.mondocteur.repository.DisponibiliteRepository;
import com.doctopaslibre.mondocteur.repository.DisponibilitepatientRepository;
import com.doctopaslibre.mondocteur.repository.IndisponibiliteRepository;
import com.doctopaslibre.mondocteur.repository.PratiqueRepository;
import com.doctopaslibre.mondocteur.repository.RendezvousRepository;
import com.doctopaslibre.mondocteur.repository.SpecialiteRepository;
import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;

/**
 * Data adapter of Lot 3 (H4): translates the team data into the Lot 3 domain objects
 * used by ParcoursPlanner.
 *
 * It only reads and converts. It does not book, cancel or count capacity, and it does
 * not compute ratings (see CapaciteRendezVous and EvaluationPraticien). Team
 * repositories are declared with String ids while the entities use Integer ids, so
 * findById cannot be used on them: like the existing team services, this class reads
 * with findAll() and filters in memory.
 *
 * Assumptions (to be confirmed with the team, see the H4 report):
 * - an availability with a date is a one-time window; without a date, joursemaine
 *   (French day name, e.g. "Lundi") is a weekly rule;
 * - the duration of an appointment is in minutes;
 * - every existing appointment counts as occupied: Rendezvous has no status field.
 */
@Service
@Transactional(readOnly = true)
public class ParcoursDonneesService {

    /** Provisional default (decision D3): the team has no slot duration. */
    public static final Duration DUREE_CRENEAU_PAR_DEFAUT = Duration.ofMinutes(30);

    private final UtilisateurRepository utilisateurRepository;
    private final SpecialiteRepository specialiteRepository;
    private final PratiqueRepository pratiqueRepository;
    private final DisponibiliteRepository disponibiliteRepository;
    private final DisponibilitepatientRepository disponibilitepatientRepository;
    private final IndisponibiliteRepository indisponibiliteRepository;
    private final DiplomerRepository diplomerRepository;
    private final RendezvousRepository rendezvousRepository;

    public ParcoursDonneesService(UtilisateurRepository utilisateurRepository,
                                  SpecialiteRepository specialiteRepository,
                                  PratiqueRepository pratiqueRepository,
                                  DisponibiliteRepository disponibiliteRepository,
                                  DisponibilitepatientRepository disponibilitepatientRepository,
                                  IndisponibiliteRepository indisponibiliteRepository,
                                  DiplomerRepository diplomerRepository,
                                  RendezvousRepository rendezvousRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.specialiteRepository = specialiteRepository;
        this.pratiqueRepository = pratiqueRepository;
        this.disponibiliteRepository = disponibiliteRepository;
        this.disponibilitepatientRepository = disponibilitepatientRepository;
        this.indisponibiliteRepository = indisponibiliteRepository;
        this.diplomerRepository = diplomerRepository;
        this.rendezvousRepository = rendezvousRepository;
    }

    // ------------------------------------------------------------------ patient

    /**
     * Builds the profile of a patient: declared availabilities and appointments.
     *
     * The team Utilisateur has no position and no preferred zone, so the caller
     * supplies them (both may be null = unknown).
     *
     * @throws IllegalArgumentException if the patient does not exist
     */
    public ProfilPatient construireProfilPatient(Integer patientId, Coordonnees position, Zone zonePreferee) {
        if (patientId == null) {
            throw new IllegalArgumentException("patientId is required");
        }
        Utilisateur patient = trouverUtilisateur(patientId);
        ProfilPatient profil = new ProfilPatient(patient, position, zonePreferee);

        for (Disponibilitepatient dispo : disponibilitepatientRepository.findAll()) {
            if (dispo.getCode1() == null || !patientId.equals(dispo.getCode1().getId())) {
                continue;
            }
            if (dispo.getHeuredebut() == null || dispo.getHeurefin() == null
                    || !dispo.getHeurefin().isAfter(dispo.getHeuredebut())) {
                continue;
            }
            if (dispo.getDated() != null) {
                // One-time window: a weekly rule would be wrong, so use a concrete window.
                profil.ajouterDisponibilite(new Disponible(new Intervalle<>(
                        dispo.getDated().atTime(dispo.getHeuredebut()),
                        dispo.getDated().atTime(dispo.getHeurefin()))));
            } else {
                DayOfWeek jour = lireJour(dispo.getJoursemaine());
                if (jour != null) {
                    profil.ajouterDisponibilite(new DisponiblePatient(
                            jour, new Intervalle<>(dispo.getHeuredebut(), dispo.getHeurefin())));
                }
            }
        }

        for (Rendezvous rdv : rendezvousRepository.findAll()) {
            if (rdv.getCodePatien() != null && patientId.equals(rdv.getCodePatien().getId())) {
                Intervalle<LocalDateTime> occupation = versOccupation(rdv);
                if (occupation != null) {
                    profil.ajouterOccupation(occupation);
                }
            }
        }
        return profil;
    }

    // ---------------------------------------------------------------- practitioner

    /**
     * Builds one offering for every practitioner-specialty (Pratique) that matches one
     * of the requested specialties.
     *
     * @param debut first day of the planning horizon (inclusive); weekly rules are
     *              expanded into concrete windows between debut and fin
     * @param fin   end of the planning horizon (exclusive)
     */
    public List<OffrePraticien> chargerOffres(List<Specialite> specialites, LocalDate debut, LocalDate fin) {
        if (specialites == null || debut == null || fin == null || !fin.isAfter(debut)) {
            throw new IllegalArgumentException("specialites and a valid horizon are required");
        }
        List<Disponibilite> disponibilites = disponibiliteRepository.findAll();
        List<Indisponibilite> indisponibilites = indisponibiliteRepository.findAll();
        List<Rendezvous> rendezvous = rendezvousRepository.findAll();

        List<OffrePraticien> offres = new ArrayList<>();
        for (Pratique pratique : pratiqueRepository.findAll()) {
            if (pratique.getId() == null || !estDemandee(pratique.getId().getCodespe(), specialites)) {
                continue;
            }
            Integer medecinId = pratique.getId().getCode();
            Integer specialiteId = pratique.getId().getCodespe();
            OffrePraticien offre = new OffrePraticien(
                    pratique, estVerifie(medecinId), DUREE_CRENEAU_PAR_DEFAUT);

            for (Disponibilite dispo : disponibilites) {
                if (appartient(dispo.getCode1(), dispo.getCodespe(), medecinId, specialiteId)) {
                    ajouterFenetres(offre, dispo, debut, fin);
                }
            }
            for (Indisponibilite indispo : indisponibilites) {
                if (appartient(indispo.getCode1(), indispo.getCodespe(), medecinId, specialiteId)) {
                    Intervalle<LocalDateTime> periode = versPeriode(indispo);
                    if (periode != null) {
                        offre.ajouterIndisponibilite(new Indisponiblite(periode));
                    }
                }
            }
            for (Rendezvous rdv : rendezvous) {
                if (appartient(rdv.getCodePersonnelsante(), rdv.getCodespe(), medecinId, specialiteId)) {
                    Intervalle<LocalDateTime> occupation = versOccupation(rdv);
                    if (occupation != null) {
                        offre.ajouterOccupation(occupation);
                    }
                }
            }
            offres.add(offre);
        }
        return offres;
    }

    /**
     * Provisional verification rule (decision D1, not a confirmed business rule): the
     * practitioner has at least one Diplomer document and every linked Document has
     * verifier = TRUE. A null value counts as not verified.
     */
    public boolean estVerifie(Integer medecinId) {
        int nombre = 0;
        for (Diplomer diplome : diplomerRepository.findAll()) {
            if (diplome.getCode() == null || !medecinId.equals(diplome.getCode().getId())) {
                continue;
            }
            nombre++;
            if (diplome.getId1() == null || !Boolean.TRUE.equals(diplome.getId1().getVerifier())) {
                return false;
            }
        }
        return nombre > 0;
    }

    // --------------------------------------------------------------- prescription

    /**
     * Builds a pathway request from specialty identifiers. The team prescription data
     * (Prescrit, Ordonancer) holds neither the specialist list nor the order, so the
     * caller supplies them (from M.8 / P.S+.8 when they exist).
     *
     * @throws IllegalArgumentException if an identifier is null or unknown
     */
    public DemandeParcours construireDemande(List<Integer> specialiteIds, boolean ordonne) {
        if (specialiteIds == null) {
            throw new IllegalArgumentException("specialiteIds is required");
        }
        List<Specialite> orientations = new ArrayList<>();
        for (Integer id : specialiteIds) {
            if (id == null) {
                throw new IllegalArgumentException("A specialty id is required");
            }
            Optional<Specialite> specialite = specialiteRepository.findById(id);
            if (specialite.isEmpty()) {
                throw new IllegalArgumentException("Unknown specialty id");
            }
            orientations.add(specialite.get());
        }
        return new DemandeParcours(orientations, ordonne);
    }

    // ------------------------------------------------------------------ helpers

    private Utilisateur trouverUtilisateur(Integer id) {
        for (Utilisateur utilisateur : utilisateurRepository.findAll()) {
            if (id.equals(utilisateur.getId())) {
                return utilisateur;
            }
        }
        throw new IllegalArgumentException("Unknown user id");
    }

    private boolean estDemandee(Integer specialiteId, List<Specialite> specialites) {
        for (Specialite specialite : specialites) {
            if (specialite != null && specialite.getId() != null && specialite.getId().equals(specialiteId)) {
                return true;
            }
        }
        return false;
    }

    private boolean appartient(Utilisateur medecin, Specialite specialite, Integer medecinId, Integer specialiteId) {
        return medecin != null && specialite != null
                && medecinId.equals(medecin.getId()) && specialiteId.equals(specialite.getId());
    }

    /** Adds the concrete windows of one Disponibilite row (rows that cannot be read are skipped). */
    private void ajouterFenetres(OffrePraticien offre, Disponibilite dispo, LocalDate debut, LocalDate fin) {
        if (dispo.getHeuredebut() == null || dispo.getHeurefin() == null
                || !dispo.getHeurefin().isAfter(dispo.getHeuredebut())) {
            return;
        }
        Coordonnees lieu = versCoordonnees(dispo.getCodelieu());
        if (dispo.getDated() != null) {
            if (!dispo.getDated().isBefore(debut) && dispo.getDated().isBefore(fin)) {
                offre.ajouterDisponible(creerFenetre(dispo.getDated(), dispo.getHeuredebut(), dispo.getHeurefin(), lieu));
            }
            return;
        }
        DayOfWeek jour = lireJour(dispo.getJoursemaine());
        if (jour == null) {
            return;
        }
        for (LocalDate date = debut; date.isBefore(fin); date = date.plusDays(1)) {
            if (date.getDayOfWeek() == jour) {
                offre.ajouterDisponible(creerFenetre(date, dispo.getHeuredebut(), dispo.getHeurefin(), lieu));
            }
        }
    }

    private Disponible creerFenetre(LocalDate date, LocalTime debut, LocalTime fin, Coordonnees lieu) {
        Intervalle<LocalDateTime> plage = new Intervalle<>(date.atTime(debut), date.atTime(fin));
        if (lieu == null) {
            return new Disponible(plage);
        }
        return new Disponible(plage, lieu);
    }

    /** French day name as written by the team forms ("Lundi"), compared without case. */
    private DayOfWeek lireJour(String texte) {
        if (texte == null) {
            return null;
        }
        for (DayOfWeek jour : DayOfWeek.values()) {
            if (jour.getDisplayName(TextStyle.FULL, Locale.FRENCH).equalsIgnoreCase(texte.trim())) {
                return jour;
            }
        }
        return null;
    }

    /** Position of a Lieu; null when latitude or longitude is missing or invalid. */
    private Coordonnees versCoordonnees(Lieu lieu) {
        if (lieu == null || lieu.getLatitude() == null || lieu.getLongitude() == null) {
            return null;
        }
        try {
            return new Coordonnees(Double.parseDouble(lieu.getLatitude().trim()),
                    Double.parseDouble(lieu.getLongitude().trim()));
        } catch (IllegalArgumentException e) {
            // NumberFormatException is an IllegalArgumentException: unknown location, nothing substituted
            return null;
        }
    }

    /** Interval of an appointment (duration in minutes); null if a field is missing or invalid. */
    private Intervalle<LocalDateTime> versOccupation(Rendezvous rdv) {
        if (rdv.getDater() == null || rdv.getHeured() == null
                || rdv.getDuree() == null || rdv.getDuree() <= 0) {
            return null;
        }
        LocalDateTime debut = rdv.getDater().atTime(rdv.getHeured());
        return new Intervalle<>(debut, debut.plusMinutes(rdv.getDuree()));
    }

    /**
     * Period of an unavailability. Without times, whole days are blocked. Without an
     * end date, only the start day is blocked. Returns null if the start date is missing.
     */
    private Intervalle<LocalDateTime> versPeriode(Indisponibilite indispo) {
        if (indispo.getDatedebut() == null) {
            return null;
        }
        LocalDate dateFin = indispo.getDatefin() != null ? indispo.getDatefin() : indispo.getDatedebut();
        LocalDateTime debut;
        LocalDateTime fin;
        if (indispo.getHeuredebut() == null || indispo.getHeurefin() == null) {
            debut = indispo.getDatedebut().atStartOfDay();
            fin = dateFin.plusDays(1).atStartOfDay();
        } else {
            debut = indispo.getDatedebut().atTime(indispo.getHeuredebut());
            fin = dateFin.atTime(indispo.getHeurefin());
        }
        if (!fin.isAfter(debut)) {
            return null;
        }
        return new Intervalle<>(debut, fin);
    }
}
