package com.doctopaslibre.mondocteur.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.doctopaslibre.mondocteur.service.HistoriqueRdvService;

/**
 * Historique des rendez-vous du patient (US.P.S.9).
 * /patient/** est réservé au rôle PATIENT (SecurityConfig) ; le patient vient de sa connexion.
 */
@Controller
public class HistoriqueRdvController {

    private final HistoriqueRdvService historiqueService;

    public HistoriqueRdvController(HistoriqueRdvService historiqueService) {
        this.historiqueService = historiqueService;
    }

    /** GET /patient/historique : ses rendez-vous, le plus récent d'abord. */
    @GetMapping("/patient/historique")
    public String historique(Model model, Principal principal) {
        model.addAttribute("rendezvous", historiqueService.historique(principal.getName()));
        return "patient/historique";
    }
}
