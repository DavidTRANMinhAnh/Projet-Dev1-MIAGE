package com.doctopaslibre.mondocteur.service;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.doctopaslibre.mondocteur.dto.CompteDto;
import com.doctopaslibre.mondocteur.entity.Administrateur;
import com.doctopaslibre.mondocteur.entity.Laboratoire;
import com.doctopaslibre.mondocteur.entity.Medecin;
import com.doctopaslibre.mondocteur.entity.Patient;
import com.doctopaslibre.mondocteur.entity.Utilisateur;
import com.doctopaslibre.mondocteur.model.Abonnement;
import com.doctopaslibre.mondocteur.model.Role;
import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;

/**
 * Gestion des comptes par un administrateur : liste, changement de rôle,
 * suppression et création d'un autre administrateur.
 *
 * Les règles d'e-mail et de mot de passe reprennent celles de Hiba
 * (ServiceInscription et OutilsMotDePasse).
 */
@Service
public class AdministrateurService {

    // Même règle que OutilsMotDePasse (Hiba) : 12 caractères, majuscule, minuscule, chiffre, caractère spécial
    private static final String REGEX_MOT_DE_PASSE = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^a-zA-Z0-9]).{12,}$";
    public static final String MESSAGE_MOT_DE_PASSE =
            "Le mot de passe doit contenir au moins 12 caractères, dont une majuscule, une minuscule, un chiffre et un caractère spécial.";

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public AdministrateurService(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Tous les comptes, triés par rôle puis par e-mail. */
    public List<Utilisateur> lister() {
        return utilisateurRepository.findAll(Sort.by("role", "adressemail"));
    }

    /**
     * Crée un compte administrateur. Le mot de passe est haché avec BCrypt
     * (60 caractères, la taille de la colonne mdp) : il n'est jamais stocké en clair.
     *
     * @return le compte créé
     * @throws IllegalArgumentException si l'e-mail est invalide ou déjà pris, ou si le mot de passe est trop faible
     */
    public Utilisateur creerAdministrateur(String email, String motDePasse) {
        return creerCompte(new Administrateur(), email, motDePasse, null, null);
    }

    /**
     * Enregistre un nouveau compte (administration ou inscription publique, voir InscriptionService).
     * Le compte arrive déjà de la bonne sous-classe (Patient, Medecin...) avec ses champs propres
     * (date de naissance, n° RPPS...) ; ici on fait les contrôles communs à tous les comptes.
     */
    // shortcut: synchronized protège "plus grand code + 1" sur un seul serveur, passer à une colonne identity si l'appli tourne sur plusieurs instances
    public synchronized Utilisateur creerCompte(Utilisateur compte, String email, String motDePasse,
                                                String prenom, String nom) {
        String adresse = normaliserEmail(email);
        if (!emailValide(adresse)) {
            throw new IllegalArgumentException("Adresse e-mail invalide.");
        }
        if (utilisateurRepository.existsByAdressemailIgnoreCase(adresse)) {
            throw new IllegalArgumentException("Un compte existe déjà avec cette adresse e-mail.");
        }
        if (motDePasse == null || !motDePasse.matches(REGEX_MOT_DE_PASSE)) {
            throw new IllegalArgumentException(MESSAGE_MOT_DE_PASSE);
        }

        // "code" est un entier sans auto-incrément en base : plus grand code + 1
        compte.setId(codeSuivant());
        compte.setAdressemail(adresse);
        compte.setMdp(passwordEncoder.encode(motDePasse));
        compte.setPrenom(texte(prenom));
        compte.setNom(texte(nom));
        return utilisateurRepository.save(compte);
    }

    /**
     * Change le rôle d'un compte.
     *
     * @param emailAdmin e-mail de l'administrateur connecté : il ne peut pas changer son propre rôle
     *                   (sinon il pourrait perdre l'accès à l'administration)
     */
    public void changerRole(Integer code, String nouveauRole, String emailAdmin) {
        Role role;
        try {
            role = Role.valueOf(nouveauRole);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Rôle inconnu.");
        }
        Utilisateur utilisateur = trouver(code);
        if (estLeMeme(utilisateur, emailAdmin)) {
            throw new IllegalArgumentException("Vous ne pouvez pas changer votre propre rôle.");
        }
        utilisateur.setRole(role.name());
        utilisateurRepository.save(utilisateur);
        if (role == Role.MEDECIN) {
            utilisateurRepository.mettreEnAttenteSiSansStatut(code);
        }
    }

    /**
     * Supprime un compte.
     *
     * @param emailAdmin e-mail de l'administrateur connecté : il ne peut pas se supprimer lui-même
     * @throws IllegalArgumentException si le compte est encore lié à des données (rendez-vous, disponibilités...)
     */
    public void supprimer(Integer code, String emailAdmin) {
        Utilisateur utilisateur = trouver(code);
        if (estLeMeme(utilisateur, emailAdmin)) {
            throw new IllegalArgumentException("Vous ne pouvez pas supprimer votre propre compte.");
        }
        try {
            utilisateurRepository.delete(utilisateur);
            utilisateurRepository.flush(); // force la requête DELETE pour attraper l'erreur ici
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException(
                    "Impossible de supprimer ce compte : il est encore lié à des données (rendez-vous, disponibilités...).");
        }
    }

    /**
     * Modifie les informations d'un compte (pas le rôle ni le mot de passe).
     * Seuls les champs ci-dessous sont recopiés depuis "saisie" : un champ role ou mdp
     * glissé dans le formulaire est ignoré. Les champs propres à une sous-classe ne sont
     * recopiés que pour elle (abonnement et mutuelle : patient, n° RPPS : médecin,
     * raison sociale : laboratoire).
     *
     * @throws IllegalArgumentException si l'e-mail est invalide ou pris par un autre compte,
     *                                  si un champ dépasse 50 caractères ou si l'abonnement est inconnu
     */
    public void modifierInformations(Integer code, CompteDto saisie, String emailAdmin) {
        Utilisateur utilisateur = trouver(code);
        String adresse = normaliserEmail(saisie.getAdressemail());
        if (!emailValide(adresse)) {
            throw new IllegalArgumentException("Adresse e-mail invalide.");
        }
        // La session reste liée à l'ancien e-mail : l'admin connecté ne change pas le sien ici
        if (estLeMeme(utilisateur, emailAdmin) && !adresse.equalsIgnoreCase(emailAdmin)) {
            throw new IllegalArgumentException("Vous ne pouvez pas changer votre propre adresse e-mail.");
        }
        utilisateurRepository.findByAdressemailIgnoreCase(adresse)
                .filter(autre -> !autre.getId().equals(utilisateur.getId()))
                .ifPresent(autre -> {
                    throw new IllegalArgumentException("Un autre compte utilise déjà cette adresse e-mail.");
                });
        String abonnement = texte(saisie.getAbonement());
        if (utilisateur instanceof Patient && abonnement != null
                && Arrays.stream(Abonnement.values()).noneMatch(a -> a.correspond(abonnement))) {
            throw new IllegalArgumentException("Abonnement inconnu.");
        }

        // Tout est vérifié avant de toucher au compte
        String nom = texte(saisie.getNom());
        String prenom = texte(saisie.getPrenom());
        String numerocq = texte(saisie.getNumerocq());
        String mutuelle = texte(saisie.getMutuelle());
        String numeroRpps = texte(saisie.getNumeroRpps());
        String raisonSociale = texte(saisie.getRaisonSociale());

        utilisateur.setAdressemail(adresse);
        utilisateur.setNom(nom);
        utilisateur.setPrenom(prenom);
        utilisateur.setNumerocq(numerocq);
        if (utilisateur instanceof Patient patient) {
            patient.setAbonement(abonnement);
            patient.setMutuelle(mutuelle);
        } else if (utilisateur instanceof Medecin medecin) {
            medecin.setNumeroRpps(numeroRpps);
        } else if (utilisateur instanceof Laboratoire laboratoire) {
            laboratoire.setRaisonSociale(raisonSociale);
        }
        utilisateurRepository.save(utilisateur);
    }

    /** Compte à afficher dans le formulaire de modification. */
    public Utilisateur trouver(Integer code) {
        return utilisateurRepository.findById(code)
                .orElseThrow(() -> new IllegalArgumentException("Compte introuvable."));
    }

    // Code du prochain compte : plus grand code existant + 1 (1 si la table est vide).
    // À remplacer par une colonne auto-incrémentée (identity) si l'équipe en ajoute une en base.
    private Integer codeSuivant() {
        return utilisateurRepository.findTopByOrderByIdDesc()
                .map(u -> u.getId() + 1)
                .orElse(1);
    }

    // Texte saisi sans espaces autour, null si vide ; refusé au-delà de 50 (taille des colonnes)
    private static String texte(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        String propre = valeur.trim();
        if (propre.length() > 50) {
            throw new IllegalArgumentException("Chaque champ est limité à 50 caractères.");
        }
        return propre;
    }

    private boolean estLeMeme(Utilisateur utilisateur, String email) {
        return email != null && email.equalsIgnoreCase(utilisateur.getAdressemail());
    }

    // Même mise en forme que ServiceInscription.normaliserEmail (Hiba)
    static String normaliserEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    // Même vérification que ServiceInscription.emailValide (Hiba)
    static boolean emailValide(String email) {
        // 50 = taille de la colonne utilisateur.adressemail
        if (email == null || email.length() > 50) {
            return false;
        }
        int arobase = email.indexOf('@');
        return arobase > 0 && email.lastIndexOf('.') > arobase + 1 && !email.endsWith(".");
    }
}
