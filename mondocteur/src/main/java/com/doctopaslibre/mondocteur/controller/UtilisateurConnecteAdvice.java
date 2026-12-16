package com.doctopaslibre.mondocteur.controller;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.doctopaslibre.mondocteur.model.Role;

/**
 * Ajoute à toutes les pages des informations sur l'utilisateur connecté :
 *  - emailConnecte : son e-mail, ou null si personne n'est connecté ;
 *  - estAdmin      : vrai si son rôle est ADMINISTRATEUR.
 * Les pages Thymeleaf s'en servent pour afficher "Se connecter" ou "Se déconnecter".
 */
@ControllerAdvice
public class UtilisateurConnecteAdvice {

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

    @ModelAttribute("estAdmin")
    public boolean estAdminConnecte(Authentication authentification) {
        return estAdmin(authentification);
    }
}
