package com.doctopaslibre.mondocteur.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.doctopaslibre.mondocteur.model.TypeAnnulation;
import com.doctopaslibre.mondocteur.model.TypeChirurgie;
import com.doctopaslibre.mondocteur.service.MedecinProfilService;

/**
 * Réglages du médecin : politique d'annulation (US.M.3) et types de chirurgie (US.SP.CHIR.1).
 * /medecin/** est réservé au rôle MEDECIN (SecurityConfig).
 */
@Controller
@RequestMapping("/medecin")
public class MedecinProfilController {

    private final MedecinProfilService profilService;

    public MedecinProfilController(MedecinProfilService profilService) {
        this.profilService = profilService;
    }

    /** GET /medecin/politique : règle actuelle et formulaire. */
    @GetMapping("/politique")
    public String politique(Model model, Principal principal) {
        model.addAttribute("medecin", profilService.medecin(principal.getName()));
        return "medecin/politique";
    }

    /** POST /medecin/politique : enregistre la règle (BLOCAGE ou SEANCE_DUE) et le délai. */
    @PostMapping("/politique")
    public String definirPolitique(@RequestParam(required = false) TypeAnnulation type,
                                   @RequestParam(required = false) Integer delai,
                                   Principal principal, RedirectAttributes redirection) {
        try {
            profilService.definirPolitiqueAnnulation(type, delai, principal.getName());
            redirection.addFlashAttribute("succes", "Politique d'annulation enregistrée.");
        } catch (IllegalArgumentException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/medecin/politique";
    }

    /** GET /medecin/chirurgie : types de chirurgie cochés. */
    @GetMapping("/chirurgie")
    public String chirurgie(Model model, Principal principal) {
        model.addAttribute("medecin", profilService.medecin(principal.getName()));
        model.addAttribute("types", TypeChirurgie.values());
        return "medecin/chirurgie";
    }

    /** POST /medecin/chirurgie : enregistre les types cochés (aucun, un ou les deux). */
    @PostMapping("/chirurgie")
    public String definirChirurgie(@RequestParam(required = false) List<TypeChirurgie> types,
                                   Principal principal, RedirectAttributes redirection) {
        profilService.definirTypesChirurgie(types, principal.getName());
        redirection.addFlashAttribute("succes", "Types de chirurgie enregistrés.");
        return "redirect:/medecin/chirurgie";
    }
}
