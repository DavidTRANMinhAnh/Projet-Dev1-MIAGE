package com.doctopaslibre.mondocteur.service;

import java.time.LocalDate;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.doctopaslibre.mondocteur.entity.Laboratoire;
import com.doctopaslibre.mondocteur.entity.Medecin;
import com.doctopaslibre.mondocteur.entity.Patient;
import com.doctopaslibre.mondocteur.entity.Utilisateur;
import com.doctopaslibre.mondocteur.model.Role;

/**
 * Inscription publique :
 *  - portail patient (/inscription) : rôle PATIENT ;
 *  - portail professionnel (/inscription/professionnel) : MEDECIN (n° RPPS obligatoire) ou LABORATOIRE.
 * Les rôles MODERATEUR et ADMINISTRATEUR ne s'obtiennent jamais par ce chemin.
 */
@Service
public class InscriptionService {

    /** Rôles qu'un visiteur peut choisir lui-même. */
    public static final Set<Role> ROLES_OUVERTS = Set.of(Role.PATIENT, Role.MEDECIN, Role.LABORATOIRE);

    private final AdministrateurService administrateurService;

    public InscriptionService(AdministrateurService administrateurService) {
        this.administrateurService = administrateurService;
    }

    /**
     * Crée le compte après les contrôles propres à l'inscription ; e-mail et mot de passe
     * sont vérifiés par AdministrateurService.creerCompte (mêmes règles pour tous).
     *
     * @param dateNaissance obligatoire pour un patient, ignorée pour les autres rôles
     * @param numeroRpps    obligatoire pour un médecin, ignoré pour les autres rôles
     * @param raisonSociale obligatoire pour un laboratoire, ignorée pour les autres rôles
     * @throws IllegalArgumentException si les CGU ne sont pas acceptées, un champ manque,
     *         le rôle n'est pas ouvert, les mots de passe diffèrent, la date de naissance
     *         manque ou est dans le futur, le n° RPPS est invalide ou la raison sociale manque
     */
    public Utilisateur inscrire(Role role, String prenom, String nom, LocalDate dateNaissance, String email,
                                String motDePasse, String confirmation, String numeroRpps,
                                String raisonSociale, boolean cguAcceptees) {
        if (!cguAcceptees) {
            throw new IllegalArgumentException("Vous devez accepter les conditions générales d'utilisation.");
        }
        if (role == null || !ROLES_OUVERTS.contains(role)) {
            throw new IllegalArgumentException("Type de compte invalide.");
        }
        if (vide(prenom) || vide(nom)) {
            throw new IllegalArgumentException("Le prénom et le nom sont obligatoires.");
        }
        if (motDePasse == null || !motDePasse.equals(confirmation)) {
            throw new IllegalArgumentException("Les deux mots de passe ne correspondent pas.");
        }
        if (role == Role.PATIENT && (dateNaissance == null || dateNaissance.isAfter(LocalDate.now()))) {
            throw new IllegalArgumentException("Veuillez indiquer une date de naissance valide.");
        }
        String rpps = null;
        if (role == Role.MEDECIN) {
            // Le numéro RPPS compte 11 chiffres
            rpps = numeroRpps == null ? "" : numeroRpps.replace(" ", "");
            if (!rpps.matches("\\d{11}")) {
                throw new IllegalArgumentException("Le numéro RPPS doit contenir 11 chiffres.");
            }
        }
        if (role == Role.LABORATOIRE && (vide(raisonSociale) || raisonSociale.trim().length() > 50)) {
            throw new IllegalArgumentException("La raison sociale est obligatoire (50 caractères maximum).");
        }

        // Sous-classe du prototype : chaque champ propre va dans sa classe
        Utilisateur compte = Utilisateur.nouveau(role);
        if (compte instanceof Patient patient) {
            patient.setDateNaissance(dateNaissance);
            patient.setCguAcceptees(true);
        } else if (compte instanceof Medecin medecin) {
            medecin.setNumeroRpps(rpps); // statut EN_ATTENTE par défaut
        } else if (compte instanceof Laboratoire laboratoire) {
            laboratoire.setRaisonSociale(raisonSociale.trim());
        }
        return administrateurService.creerCompte(compte, email, motDePasse, prenom, nom);
    }

    private static boolean vide(String texte) {
        return texte == null || texte.isBlank();
    }
}
