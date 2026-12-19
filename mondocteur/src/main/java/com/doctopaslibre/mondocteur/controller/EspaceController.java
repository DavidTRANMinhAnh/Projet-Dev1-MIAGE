package com.doctopaslibre.mondocteur.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.doctopaslibre.mondocteur.entity.Medecin;
import com.doctopaslibre.mondocteur.model.StatutVerification;
import com.doctopaslibre.mondocteur.service.DiplomeService;
import com.doctopaslibre.mondocteur.service.DisponibiliteService;

/**
 * Page d'accueil de l'espace de chaque type d'utilisateur.
 * L'accès à chaque URL est réservé au rôle correspondant (SecurityConfig).
 * L'espace administrateur est /admin (AdministrateurController).
 */
@Controller
public class EspaceController {

    private final DisponibiliteService disponibiliteService;
    private final DiplomeService diplomeService;

    public EspaceController(DisponibiliteService disponibiliteService, DiplomeService diplomeService) {
        this.disponibiliteService = disponibiliteService;
        this.diplomeService = diplomeService;
    }

    /** L'espace patient indique si "Mes disponibilités" est réservé aux abonnés Santé+. */
    @GetMapping("/patient")
    public String patient(Model model, Principal principal) {
        model.addAttribute("santePlus", disponibiliteService.estSantePlus(principal.getName()));
        return "patient/espace";
    }

    /** Espace médecin : une fenêtre demande les diplômes tant qu'aucun n'est déposé (compte pas encore validé). */
    @GetMapping("/medecin")
    public String medecin(Model model, Principal principal) {
        boolean manquants;
        try {
            Medecin medecin = diplomeService.medecin(principal.getName());
            manquants = medecin.getStatutVerification() != StatutVerification.VALIDE
                    && diplomeService.diplomes(medecin.getId()).isEmpty();
        } catch (IllegalArgumentException e) {
            manquants = false; // compte introuvable : pas de fenêtre
        }
        model.addAttribute("diplomesManquants", manquants);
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
