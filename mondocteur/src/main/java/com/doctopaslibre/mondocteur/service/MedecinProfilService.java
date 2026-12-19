package com.doctopaslibre.mondocteur.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.doctopaslibre.mondocteur.entity.Medecin;
import com.doctopaslibre.mondocteur.model.TypeAnnulation;
import com.doctopaslibre.mondocteur.model.TypeChirurgie;
import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;

/**
 * Réglages du médecin connecté :
 *  - US.M.3 : politique d'annulation (règle BLOCAGE ou SEANCE_DUE et délai en heures) ;
 *  - US.SP.CHIR.1 : types de chirurgie (orthopédique, cardiaque, les deux ou aucun).
 * Les règles sont celles du prototype, dans l'entité Medecin.
 */
@Service
public class MedecinProfilService {

    private final UtilisateurRepository utilisateurRepository;

    public MedecinProfilService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    /** Le médecin connecté, retrouvé par son e-mail. */
    public Medecin medecin(String email) {
        return utilisateurRepository.findByAdressemailIgnoreCase(email)
                .filter(u -> u instanceof Medecin)
                .map(u -> (Medecin) u)
                .orElseThrow(() -> new IllegalArgumentException("Médecin introuvable."));
    }

    /**
     * US.M.3 : enregistre la règle d'annulation et son délai.
     *
     * @throws IllegalArgumentException si aucune règle n'est choisie ou si le délai est vide ou négatif
     *         (la règle précédente reste, comme dans le prototype)
     */
    public void definirPolitiqueAnnulation(TypeAnnulation type, Integer delaiHeures, String email) {
        if (type == null || type == TypeAnnulation.AUCUNE) {
            throw new IllegalArgumentException("Choisissez une règle : blocage ou séance due.");
        }
        if (delaiHeures == null || delaiHeures < 0) {
            throw new IllegalArgumentException("Le délai doit être un nombre d'heures positif ou nul.");
        }
        Medecin medecin = medecin(email);
        medecin.definirPolitiqueAnnulation(type, delaiHeures);
        utilisateurRepository.save(medecin);
    }

    /** US.SP.CHIR.1 : enregistre les types de chirurgie cochés (aucune case cochée : plus aucun type). */
    public void definirTypesChirurgie(List<TypeChirurgie> types, String email) {
        Medecin medecin = medecin(email);
        medecin.definirTypesChirurgie(types == null ? new TypeChirurgie[0] : types.toArray(new TypeChirurgie[0]));
        utilisateurRepository.save(medecin);
    }
}
