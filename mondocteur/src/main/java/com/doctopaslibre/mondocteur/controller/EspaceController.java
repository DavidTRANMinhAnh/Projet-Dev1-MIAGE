package com.doctopaslibre.mondocteur.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Page d'accueil de l'espace de chaque type d'utilisateur.
 * L'accès à chaque URL est réservé au rôle correspondant (SecurityConfig).
 * L'espace administrateur est /admin (AdministrateurController).
 */
@Controller
public class EspaceController {

    @GetMapping("/patient")
    public String patient() {
        return "patient/espace";
    }

    @GetMapping("/medecin")
    public String medecin() {
        return "medecin/espace";
    }

    @GetMapping("/moderateur")
    public String moderateur() {
        return "moderateur/espace";
    }

    @GetMapping("/laboratoire")
    public String laboratoire() {
        return "laboratoire/espace";
    }
}
