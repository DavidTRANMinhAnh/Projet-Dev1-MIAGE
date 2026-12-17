package com.doctopaslibre.mondocteur.service;

import java.util.List;
import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.doctopaslibre.mondocteur.entity.Utilisateur;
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
    // shortcut: synchronized protège "plus grand code + 1" sur un seul serveur, passer à une colonne identity si l'appli tourne sur plusieurs instances
    public synchronized Utilisateur creerAdministrateur(String email, String motDePasse) {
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

        Utilisateur admin = new Utilisateur();
        // "code" est un entier sans auto-incrément en base : plus grand code + 1
        admin.setId(codeSuivant());
        admin.setAdressemail(adresse);
        admin.setMdp(passwordEncoder.encode(motDePasse));
        admin.setRole(Role.ADMINISTRATEUR.name());
        return utilisateurRepository.save(admin);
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

    private Utilisateur trouver(Integer code) {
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
