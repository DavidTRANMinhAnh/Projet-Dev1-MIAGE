package com.doctopaslibre.mondocteur.service;

import java.util.Set;

import org.springframework.stereotype.Service;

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
     * @throws IllegalArgumentException si les CGU ne sont pas acceptées, un champ manque,
     *         le rôle n'est pas ouvert, les mots de passe diffèrent ou le n° RPPS est invalide
     */
    public Utilisateur inscrire(Role role, String prenom, String nom, String email,
                                String motDePasse, String confirmation, String numeroRpps,
                                boolean cguAcceptees) {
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
        String rpps = null;
        if (role == Role.MEDECIN) {
            // Le numéro RPPS compte 11 chiffres
            rpps = numeroRpps == null ? "" : numeroRpps.replace(" ", "");
            if (!rpps.matches("\\d{11}")) {
                throw new IllegalArgumentException("Le numéro RPPS doit contenir 11 chiffres.");
            }
        }
        return administrateurService.creerCompte(email, motDePasse, role, prenom, nom, rpps);
    }

    private static boolean vide(String texte) {
        return texte == null || texte.isBlank();
    }
}
