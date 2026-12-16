package com.doctopaslibre.mondocteur.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.doctopaslibre.mondocteur.dto.DisponibiliteDto;

/**
 * Service qui gère les disponibilités d'un patient Santé+ (US.P.S+.6, #28).
 *
 * Pour l'instant, les disponibilités sont gardées en mémoire dans une simple liste :
 * elles sont perdues quand l'application redémarre.
 * Quand l'entité Disponibilitepatient (table Supabase "disponibilitepatient") et son repository
 * seront prêts, il suffira de remplacer la liste par des appels au repository.
 */
@Service
public class DisponibiliteService {

    // Liste qui joue le rôle de "base de données" temporaire
    private final List<DisponibiliteDto> disponibilites = new ArrayList<>();

    /**
     * Retourne toutes les disponibilités enregistrées.
     * On renvoie une copie pour que le contrôleur ne puisse pas modifier la liste interne.
     */
    public List<DisponibiliteDto> lister() {
        return new ArrayList<>(disponibilites);
    }

    /**
     * Ajoute une disponibilité après avoir vérifié qu'elle est cohérente.
     *
     * @param dto la disponibilité saisie dans le formulaire
     * @throws IllegalArgumentException si les heures sont absentes
     *         ou si l'heure de fin n'est pas après l'heure de début
     */
    public void ajouter(DisponibiliteDto dto) {
        // Les deux heures sont obligatoires
        if (dto.getHeuredebut() == null || dto.getHeurefin() == null) {
            throw new IllegalArgumentException("L'heure de début et l'heure de fin sont obligatoires.");
        }
        // L'heure de fin doit être strictement après l'heure de début
        // (isAfter renvoie false si les deux heures sont égales)
        if (!dto.getHeurefin().isAfter(dto.getHeuredebut())) {
            throw new IllegalArgumentException("L'heure de fin doit être après l'heure de début.");
        }
        disponibilites.add(dto);
    }

    /**
     * Supprime la disponibilité qui se trouve à la position donnée dans la liste.
     * Si la position n'existe pas, on ne fait rien.
     *
     * @param index position de la disponibilité (0 pour la première)
     */
    public void supprimer(int index) {
        if (index >= 0 && index < disponibilites.size()) {
            disponibilites.remove(index);
        }
    }
}
