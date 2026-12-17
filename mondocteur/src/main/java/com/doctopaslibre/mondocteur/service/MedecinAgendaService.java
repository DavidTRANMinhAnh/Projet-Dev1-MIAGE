package com.doctopaslibre.mondocteur.service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.doctopaslibre.mondocteur.dto.DisponibiliteDto;
import com.doctopaslibre.mondocteur.entity.Disponibilite;
import com.doctopaslibre.mondocteur.entity.Indisponibilite;
import com.doctopaslibre.mondocteur.entity.Lieu;
import com.doctopaslibre.mondocteur.entity.Specialite;
import com.doctopaslibre.mondocteur.entity.Utilisateur;
import com.doctopaslibre.mondocteur.repository.DisponibiliteRepository;
import com.doctopaslibre.mondocteur.repository.IndisponibiliteRepository;
import com.doctopaslibre.mondocteur.repository.LieuRepository;
import com.doctopaslibre.mondocteur.repository.SpecialiteRepository;
import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;

/**
 * Agenda du médecin connecté :
 *  - ses créneaux de consultation (table "disponibilite"), à une date précise ou chaque semaine ;
 *  - ses vacances (table "indisponibilite", journées entières du début à la fin incluses).
 *
 * Pendant des vacances, un créneau daté est refusé et enVacances() renvoie vrai :
 * la future prise de rendez-vous doit l'appeler pour écarter aussi les créneaux hebdomadaires.
 */
@Service
public class MedecinAgendaService {

    private final DisponibiliteRepository disponibiliteRepository;
    private final IndisponibiliteRepository indisponibiliteRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final LieuRepository lieuRepository;
    private final SpecialiteRepository specialiteRepository;

    public MedecinAgendaService(DisponibiliteRepository disponibiliteRepository,
                                IndisponibiliteRepository indisponibiliteRepository,
                                UtilisateurRepository utilisateurRepository,
                                LieuRepository lieuRepository,
                                SpecialiteRepository specialiteRepository) {
        this.disponibiliteRepository = disponibiliteRepository;
        this.indisponibiliteRepository = indisponibiliteRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.lieuRepository = lieuRepository;
        this.specialiteRepository = specialiteRepository;
    }

    // ===================== Créneaux =====================

    /** Créneaux du médecin, les datés d'abord (par date), puis les hebdomadaires. */
    public List<Disponibilite> creneaux(String email) {
        return disponibiliteRepository.findByCode1(medecin(email)).stream()
                .sorted(Comparator.comparing(Disponibilite::getDated, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Disponibilite::getHeuredebut, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    /**
     * Ajoute un créneau de consultation.
     *
     * @throws IllegalArgumentException si ni date ni jour, heures absentes ou dans le mauvais ordre,
     *         date passée, date pendant des vacances, lieu ou spécialité inconnus
     */
    // shortcut: synchronized protège "plus grand code + 1" sur un seul serveur, passer à une colonne identity si l'appli tourne sur plusieurs instances
    public synchronized void ajouterCreneau(DisponibiliteDto dto, Integer codeLieu, Integer codeSpecialite, String email) {
        Utilisateur medecin = medecin(email);
        boolean sansJour = dto.getJourSemaine() == null || dto.getJourSemaine().isBlank();
        if (dto.getDateD() == null && sansJour) {
            throw new IllegalArgumentException("Indiquez une date ou un jour de la semaine.");
        }
        if (dto.getHeureDebut() == null || dto.getHeureFin() == null) {
            throw new IllegalArgumentException("L'heure de début et l'heure de fin sont obligatoires.");
        }
        if (!dto.getHeureFin().isAfter(dto.getHeureDebut())) {
            throw new IllegalArgumentException("L'heure de fin doit être après l'heure de début.");
        }
        if (dto.getDateD() != null && dto.getDateD().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La date du créneau est déjà passée.");
        }
        if (dto.getDateD() != null && enVacances(medecin, dto.getDateD())) {
            throw new IllegalArgumentException("Cette date tombe pendant vos vacances.");
        }

        Disponibilite creneau = new Disponibilite();
        creneau.setId(disponibiliteRepository.findTopByOrderByIdDesc().map(d -> d.getId() + 1).orElse(1));
        creneau.setDated(dto.getDateD());
        creneau.setJoursemaine(sansJour ? null : dto.getJourSemaine());
        creneau.setHeuredebut(dto.getHeureDebut());
        creneau.setHeurefin(dto.getHeureFin());
        creneau.setCodelieu(lieu(codeLieu));
        creneau.setCodespe(specialite(codeSpecialite));
        creneau.setCode1(medecin);
        disponibiliteRepository.save(creneau);
    }

    /** Supprime un créneau du médecin connecté ; ne fait rien s'il appartient à un autre. */
    public void supprimerCreneau(Integer code, String email) {
        Utilisateur medecin = medecin(email);
        disponibiliteRepository.findById(code)
                .filter(d -> appartient(d.getCode1(), medecin))
                .ifPresent(disponibiliteRepository::delete);
    }

    // ===================== Vacances =====================

    /** Vacances du médecin, de la plus proche à la plus lointaine. */
    public List<Indisponibilite> vacances(String email) {
        return indisponibiliteRepository.findByCode1(medecin(email)).stream()
                .sorted(Comparator.comparing(Indisponibilite::getDatedebut, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    /**
     * Ajoute une période de vacances (journées entières, début et fin inclus).
     *
     * @throws IllegalArgumentException si une date manque, si la fin est avant le début,
     *         si la période est passée, chevauche d'autres vacances, ou si la spécialité est inconnue
     */
    // shortcut: synchronized protège "plus grand code + 1" sur un seul serveur, passer à une colonne identity si l'appli tourne sur plusieurs instances
    public synchronized void ajouterVacances(LocalDate debut, LocalDate fin, Integer codeSpecialite, String email) {
        Utilisateur medecin = medecin(email);
        if (debut == null || fin == null) {
            throw new IllegalArgumentException("Indiquez la date de début et la date de fin.");
        }
        if (fin.isBefore(debut)) {
            throw new IllegalArgumentException("La date de fin doit être le même jour ou après la date de début.");
        }
        if (fin.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Cette période est déjà passée.");
        }
        boolean chevauche = indisponibiliteRepository.findByCode1(medecin).stream()
                .anyMatch(v -> v.getDatedebut() != null && v.getDatefin() != null
                        && !debut.isAfter(v.getDatefin()) && !fin.isBefore(v.getDatedebut()));
        if (chevauche) {
            throw new IllegalArgumentException("Ces dates chevauchent des vacances déjà enregistrées.");
        }

        Indisponibilite periode = new Indisponibilite();
        periode.setId(indisponibiliteRepository.findTopByOrderByIdDesc().map(v -> v.getId() + 1).orElse(1));
        periode.setDatedebut(debut);
        periode.setDatefin(fin);
        periode.setCodespe(specialite(codeSpecialite));
        periode.setCode1(medecin);
        indisponibiliteRepository.save(periode);
    }

    /** Supprime des vacances du médecin connecté ; ne fait rien si elles appartiennent à un autre. */
    public void supprimerVacances(Integer code, String email) {
        Utilisateur medecin = medecin(email);
        indisponibiliteRepository.findById(code)
                .filter(v -> appartient(v.getCode1(), medecin))
                .ifPresent(indisponibiliteRepository::delete);
    }

    /** Vrai si cette date tombe dans une des périodes de vacances du médecin (bornes incluses). */
    public boolean enVacances(Utilisateur medecin, LocalDate date) {
        return indisponibiliteRepository.findByCode1(medecin).stream()
                .anyMatch(v -> v.getDatedebut() != null && v.getDatefin() != null
                        && !date.isBefore(v.getDatedebut()) && !date.isAfter(v.getDatefin()));
    }

    // ===================== Listes des formulaires =====================

    public List<Lieu> lieux() {
        return lieuRepository.findAll();
    }

    public List<Specialite> specialites() {
        return specialiteRepository.findAll();
    }

    // ===================== Outils =====================

    private Utilisateur medecin(String email) {
        return utilisateurRepository.findByAdressemailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("Médecin introuvable."));
    }

    private Lieu lieu(Integer code) {
        return Optional.ofNullable(code).flatMap(lieuRepository::findById)
                .orElseThrow(() -> new IllegalArgumentException("Choisissez un lieu de consultation."));
    }

    private Specialite specialite(Integer code) {
        return Optional.ofNullable(code).flatMap(specialiteRepository::findById)
                .orElseThrow(() -> new IllegalArgumentException("Choisissez une spécialité."));
    }

    // Comparaison des codes, sans charger le médecin lié
    private boolean appartient(Utilisateur proprietaire, Utilisateur medecin) {
        return proprietaire != null && medecin.getId().equals(proprietaire.getId());
    }
}
