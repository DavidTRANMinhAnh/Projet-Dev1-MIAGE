package com.doctopaslibre.mondocteur.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Affiche la page de connexion.
 * Le POST /connexion (vérification e-mail + mot de passe) est traité par Spring Security (SecurityConfig).
 */
@Controller
public class ConnexionController {

    @GetMapping("/connexion")
    public String connexion() {
        return "connexion";
    }
}
