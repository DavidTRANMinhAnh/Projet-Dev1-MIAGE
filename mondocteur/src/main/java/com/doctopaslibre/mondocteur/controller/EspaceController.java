package com.doctopaslibre.mondocteur.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.doctopaslibre.mondocteur.service.DisponibiliteService;

/**
 * Page d'accueil de l'espace de chaque type d'utilisateur.
 * L'accès à chaque URL est réservé au rôle correspondant (SecurityConfig).
 * L'espace administrateur est /admin (AdministrateurController).
 */
@Controller
public class EspaceController {

    private final DisponibiliteService disponibiliteService;

    public EspaceController(DisponibiliteService disponibiliteService) {
        this.disponibiliteService = disponibiliteService;
    }

    /** L'espace patient indique si "Mes disponibilités" est réservé aux abonnés Santé+. */
    @GetMapping("/patient")
    public String patient(Model model, Principal principal) {
        model.addAttribute("santePlus", disponibiliteService.estSantePlus(principal.getName()));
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
