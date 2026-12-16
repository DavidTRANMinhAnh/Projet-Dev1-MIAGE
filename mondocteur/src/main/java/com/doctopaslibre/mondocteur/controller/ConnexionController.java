package com.doctopaslibre.mondocteur.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Affiche la page de connexion.
 * Le POST /connexion (vérification e-mail + mot de passe) est traité par Spring Security (SecurityConfig).
 */
@Controller
public class ConnexionController {

    @GetMapping("/connexion")
    public String connexion(Authentication authentification) {
        // Déjà connecté : pas besoin de se reconnecter, on renvoie vers son espace
        if (UtilisateurConnecteAdvice.estAdmin(authentification)) {
            return "redirect:/admin/utilisateurs";
        }
        if (UtilisateurConnecteAdvice.estConnecte(authentification)) {
            return "redirect:/";
        }
        return "connexion";
    }
}
