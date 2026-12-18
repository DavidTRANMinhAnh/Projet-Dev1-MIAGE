package com.doctopaslibre.mondocteur.controller;

import java.util.Arrays;
import java.util.Locale;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.doctopaslibre.mondocteur.model.Role;
import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;

/**
 * Ajoute à toutes les pages des informations sur l'utilisateur connecté :
 *  - emailConnecte : son e-mail, ou null si personne n'est connecté ;
 *  - nomConnecte   : "Prénom Nom" (e-mail si non renseignés), affiché dans l'en-tête ;
 *  - estAdmin      : vrai si son rôle est ADMINISTRATEUR ;
 *  - espaceConnecte : adresse de son espace (/patient, /medecin, /moderateur, /laboratoire, /admin).
 * Les pages Thymeleaf s'en servent pour afficher "Se connecter" ou "Se déconnecter".
 */
@ControllerAdvice
public class UtilisateurConnecteAdvice {

    private final UtilisateurRepository utilisateurRepository;

    public UtilisateurConnecteAdvice(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    /** Vrai si quelqu'un est réellement connecté (pas un visiteur anonyme). */
    public static boolean estConnecte(Authentication authentification) {
        return authentification != null
                && authentification.isAuthenticated()
                && !(authentification instanceof AnonymousAuthenticationToken);
    }

    /** Vrai si l'utilisateur connecté a le rôle ADMINISTRATEUR. */
    public static boolean estAdmin(Authentication authentification) {
        return estConnecte(authentification) && authentification.getAuthorities().stream()
                .anyMatch(a -> ("ROLE_" + Role.ADMINISTRATEUR.name()).equals(a.getAuthority()));
    }

    @ModelAttribute("emailConnecte")
    public String emailConnecte(Authentication authentification) {
        return estConnecte(authentification) ? authentification.getName() : null;
    }

    /** "Prénom Nom" de l'utilisateur connecté, ou son e-mail si les deux sont vides. */
    @ModelAttribute("nomConnecte")
    public String nomConnecte(Authentication authentification) {
        if (!estConnecte(authentification)) {
            return null;
        }
        String email = authentification.getName();
        return utilisateurRepository.findByAdressemailIgnoreCase(email)
                .map(u -> ((u.getPrenom() == null ? "" : u.getPrenom()) + " "
                        + (u.getNom() == null ? "" : u.getNom())).trim())
                .filter(nom -> !nom.isEmpty())
                .orElse(email);
    }

    @ModelAttribute("estAdmin")
    public boolean estAdminConnecte(Authentication authentification) {
        return estAdmin(authentification);
    }

    /**
     * Adresse de l'espace de l'utilisateur connecté selon son rôle
     * (ex. PATIENT : /patient, ADMINISTRATEUR : /admin), ou null s'il n'en a pas.
     */
    @ModelAttribute("espaceConnecte")
    public String espaceConnecte(Authentication authentification) {
        if (!estConnecte(authentification)) {
            return null;
        }
        return Arrays.stream(Role.values())
                .filter(r -> authentification.getAuthorities().stream()
                        .anyMatch(a -> ("ROLE_" + r.name()).equals(a.getAuthority())))
                .map(r -> r == Role.ADMINISTRATEUR ? "/admin" : "/" + r.name().toLowerCase(Locale.ROOT))
                .findFirst()
                .orElse(null);
    }
}
