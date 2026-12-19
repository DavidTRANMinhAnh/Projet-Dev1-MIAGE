package com.doctopaslibre.mondocteur.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.doctopaslibre.mondocteur.entity.Document;
import com.doctopaslibre.mondocteur.entity.Medecin;
import com.doctopaslibre.mondocteur.entity.Moderateur;
import com.doctopaslibre.mondocteur.model.StatutVerification;
import com.doctopaslibre.mondocteur.repository.DocumentRepository;
import com.doctopaslibre.mondocteur.repository.MedecinRepository;
import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;

/**
 * US.MOD.1 : le modérateur vérifie les médecins.
 *  - demandes en attente : médecins EN_ATTENTE qui ont déposé au moins un diplôme ;
 *  - il vérifie chaque diplôme, puis valide le médecin (RPPS 11 chiffres + tous les diplômes vérifiés) ;
 *  - ou il le refuse, avec un motif obligatoire.
 * Le modérateur ne reçoit que des informations de médecins, jamais de données de santé.
 */
@Service
public class VerificationMedecinService {

    private final MedecinRepository medecinRepository;
    private final DocumentRepository documentRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final DiplomeService diplomeService;

    public VerificationMedecinService(MedecinRepository medecinRepository,
                                      DocumentRepository documentRepository,
                                      UtilisateurRepository utilisateurRepository,
                                      DiplomeService diplomeService) {
        this.medecinRepository = medecinRepository;
        this.documentRepository = documentRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.diplomeService = diplomeService;
    }

    /** Médecins en attente qui ont déposé au moins un diplôme, avec leurs diplômes. */
    public Map<Medecin, List<Document>> demandesEnAttente() {
        Map<Medecin, List<Document>> demandes = new LinkedHashMap<>();
        for (Medecin m : medecinRepository.findByStatutVerification(StatutVerification.EN_ATTENTE)) {
            List<Document> diplomes = diplomeService.diplomes(m.getId());
            if (!diplomes.isEmpty()) {
                demandes.put(m, diplomes);
            }
        }
        return demandes;
    }

    /** Le modérateur marque un diplôme comme vérifié. */
    public void verifierDocument(Integer idDocument, String emailModerateur) {
        Document diplome = diplomeService.diplome(idDocument);
        moderateur(emailModerateur).verifierDocument(diplome);
        documentRepository.save(diplome);
    }

    /**
     * Valide le médecin si son RPPS est valide et si tous ses diplômes sont vérifiés.
     * RPPS invalide : le médecin est refusé ("Numéro RPPS invalide").
     *
     * @return true seulement si le médecin vient d'être validé
     */
    public boolean validerMedecin(Integer codeMedecin, String emailModerateur) {
        Medecin medecin = medecin(codeMedecin);
        boolean valide = moderateur(emailModerateur).verifierMedecin(medecin, diplomeService.diplomes(codeMedecin));
        // Enregistré aussi quand le médecin vient d'être refusé pour son RPPS
        medecinRepository.save(medecin);
        return valide;
    }

    /**
     * Refuse le médecin avec un motif.
     *
     * @throws IllegalArgumentException si le motif est vide (le médecin ne change pas)
     */
    public void refuserMedecin(Integer codeMedecin, String motif, String emailModerateur) {
        if (motif == null || motif.isBlank()) {
            throw new IllegalArgumentException("Le motif du refus est obligatoire.");
        }
        Medecin medecin = medecin(codeMedecin);
        moderateur(emailModerateur).refuserMedecin(medecin, motif.trim());
        medecinRepository.save(medecin);
    }

    /** Un médecin par son code. */
    public Medecin medecin(Integer codeMedecin) {
        return medecinRepository.findById(codeMedecin)
                .orElseThrow(() -> new IllegalArgumentException("Médecin introuvable."));
    }

    // Le modérateur connecté, retrouvé par son e-mail
    private Moderateur moderateur(String email) {
        return utilisateurRepository.findByAdressemailIgnoreCase(email)
                .filter(u -> u instanceof Moderateur)
                .map(u -> (Moderateur) u)
                .orElseThrow(() -> new IllegalArgumentException("Modérateur introuvable."));
    }
}
