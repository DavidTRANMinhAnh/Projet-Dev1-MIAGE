package com.doctopaslibre.mondocteur.service;

import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.doctopaslibre.mondocteur.dto.DisponibiliteDto;
import com.doctopaslibre.mondocteur.entity.Disponibilitepatient;
import com.doctopaslibre.mondocteur.entity.Utilisateur;
import com.doctopaslibre.mondocteur.model.Abonnement;
import com.doctopaslibre.mondocteur.model.Calendrier;
import com.doctopaslibre.mondocteur.repository.DisponibilitepatientRepository;
import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;

/**
 * Service qui gère les disponibilités d'un patient Santé+ (US.P.S+.6, #28).
 *
 * Les disponibilités sont enregistrées dans la table "disponibilitepatient"
 * grâce au DisponibilitepatientRepository.
 */
@Service
public class DisponibiliteService {

    private final DisponibilitepatientRepository disponibiliteRepository;
    private final UtilisateurRepository utilisateurRepository;

    /**
     * Injection par constructeur : Spring fournit les deux repositories.
     */
    public DisponibiliteService(DisponibilitepatientRepository disponibiliteRepository,
                                UtilisateurRepository utilisateurRepository) {
        this.disponibiliteRepository = disponibiliteRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    /**
     * Retourne toutes les disponibilités enregistrées, sous forme de DTO.
     */
    public List<DisponibiliteDto> lister() {
        return disponibiliteRepository.findAll().stream()
                .map(this::versDto)
                .toList();
    }

    /**
     * Enregistre une disponibilité après avoir vérifié qu'elle est cohérente
     * et que le patient a l'abonnement Santé+ (#28 est réservée à Santé+).
     *
     * @param dto la disponibilité saisie dans le formulaire
     * @throws IllegalArgumentException si les heures sont absentes ou incohérentes,
     *         si le patient n'existe pas ou s'il n'est pas Santé+
     */
    public void definirDisponibilites(DisponibiliteDto dto) {
        // Les deux heures sont obligatoires
        if (dto.getHeureDebut() == null || dto.getHeureFin() == null) {
            throw new IllegalArgumentException("L'heure de début et l'heure de fin sont obligatoires.");
        }
        // L'heure de fin doit être strictement après l'heure de début
        // (isAfter renvoie false si les deux heures sont égales)
        if (!dto.getHeureFin().isAfter(dto.getHeureDebut())) {
            throw new IllegalArgumentException("L'heure de fin doit être après l'heure de début.");
        }

        // Le patient doit exister et être abonné Santé+
        Utilisateur patient = utilisateurRepository.findById(dto.getCodePatient())
                .orElseThrow(() -> new IllegalArgumentException("Patient introuvable."));
        if (!Abonnement.SANTE_PLUS.correspond(patient.getAbonement())) {
            throw new IllegalArgumentException("Cette fonctionnalité est réservée aux patients Santé+.");
        }

        Disponibilitepatient dispo = new Disponibilitepatient();
        // "code" est un texte sans auto-incrément : on génère un identifiant unique
        dispo.setCode(UUID.randomUUID().toString());
        dispo.setDated(dto.getDateD());
        dispo.setJoursemaine(dto.getJourSemaine());
        dispo.setHeuredebut(dto.getHeureDebut());
        dispo.setHeurefin(dto.getHeureFin());
        dispo.setCode1(patient);
        disponibiliteRepository.save(dispo);
    }

    /**
     * Supprime la disponibilité qui a ce code. Si elle n'existe pas, on ne fait rien.
     *
     * @param code identifiant de la disponibilité
     */
    public void supprimer(String code) {
        disponibiliteRepository.deleteById(code);
    }

    /**
     * Indique si un créneau tient entièrement dans une disponibilité du patient.
     *
     * Le jour doit correspondre : soit la date précise (dated), soit le jour de la
     * semaine (joursemaine) si aucune date n'est donnée. Ensuite le créneau doit
     * commencer après le début de la disponibilité et finir avant sa fin.
     *
     * @param dispo   la disponibilité du patient
     * @param creneau le créneau proposé (ex. un rendez-vous)
     * @return true si le créneau est contenu dans la disponibilité
     */
    public boolean contient(Disponibilitepatient dispo, Calendrier creneau) {
        if (!memeJour(dispo, creneau)) {
            return false;
        }
        // heureDebut <= creneau.heureD  et  creneau.heureFin <= heureFin
        return !creneau.getHeureD().isBefore(dispo.getHeuredebut())
                && !creneau.getHeureFin().isAfter(dispo.getHeurefin());
    }

    // Vrai si la date du créneau correspond à la date ou au jour de la semaine de la disponibilité
    private boolean memeJour(Disponibilitepatient dispo, Calendrier creneau) {
        if (dispo.getDated() != null) {
            return dispo.getDated().equals(creneau.getDateR());
        }
        if (dispo.getJoursemaine() != null) {
            // DayOfWeek en français : "lundi", "mardi"... comparé sans tenir compte des majuscules
            String jour = creneau.getDateR().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.FRENCH);
            return jour.equalsIgnoreCase(dispo.getJoursemaine());
        }
        return false;
    }

    // Convertit l'entité en DTO pour l'affichage
    private DisponibiliteDto versDto(Disponibilitepatient dispo) {
        DisponibiliteDto dto = new DisponibiliteDto();
        dto.setCode(dispo.getCode());
        dto.setDateD(dispo.getDated());
        dto.setJourSemaine(dispo.getJoursemaine());
        dto.setHeureDebut(dispo.getHeuredebut());
        dto.setHeureFin(dispo.getHeurefin());
        if (dispo.getCode1() != null) {
            dto.setCodePatient(dispo.getCode1().getCode());
        }
        return dto;
    }
}
