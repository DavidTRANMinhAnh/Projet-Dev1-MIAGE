package com.doctopaslibre.mondocteur.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Contrôleur de la page d'accueil de l'application.
 *
 * Il répond à l'URL racine (http://localhost:8080/) et affiche une page
 * avec des liens vers les différentes pages de l'application.
 */
@Controller
public class HomeController {

    // Nom de la vue Thymeleaf : src/main/resources/templates/index.html
    private static final String VUE = "index";

    /**
     * GET /
     * Affiche la page d'accueil.
     */
    @GetMapping("/")
    public String accueil() {
        return VUE;
    }
}
