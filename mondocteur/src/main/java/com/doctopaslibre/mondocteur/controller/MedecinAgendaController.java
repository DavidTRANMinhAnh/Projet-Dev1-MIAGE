package com.doctopaslibre.mondocteur.controller;

import java.security.Principal;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.doctopaslibre.mondocteur.dto.DisponibiliteDto;
import com.doctopaslibre.mondocteur.service.MedecinAgendaService;

/**
 * Page "Mon agenda" du médecin : créneaux de consultation et vacances.
 * /medecin/** est réservé au rôle MEDECIN (SecurityConfig).
 */
@Controller
@RequestMapping("/medecin/agenda")
public class MedecinAgendaController {

    private static final String REDIRECTION = "redirect:/medecin/agenda";

    private final MedecinAgendaService agendaService;

    public MedecinAgendaController(MedecinAgendaService agendaService) {
        this.agendaService = agendaService;
    }

    /** GET /medecin/agenda : créneaux, vacances et les deux formulaires d'ajout. */
    @GetMapping
    public String afficher(Model model, Principal principal) {
        model.addAttribute("creneaux", agendaService.creneaux(principal.getName()));
        model.addAttribute("vacances", agendaService.vacances(principal.getName()));
        model.addAttribute("lieux", agendaService.lieux());
        model.addAttribute("specialites", agendaService.specialites());
        return "medecin/agenda";
    }

    /** POST /medecin/agenda/creneaux : ajoute un créneau. */
    @PostMapping("/creneaux")
    public String ajouterCreneau(@ModelAttribute DisponibiliteDto creneau,
                                 @RequestParam(required = false) Integer codeLieu,
                                 @RequestParam(required = false) Integer codeSpecialite,
                                 Principal principal, RedirectAttributes redirection) {
        try {
            agendaService.ajouterCreneau(creneau, codeLieu, codeSpecialite, principal.getName());
            redirection.addFlashAttribute("succes", "Créneau ajouté.");
        } catch (IllegalArgumentException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return REDIRECTION;
    }

    /** POST /medecin/agenda/creneaux/{code}/supprimer */
    @PostMapping("/creneaux/{code}/supprimer")
    public String supprimerCreneau(@PathVariable Integer code, Principal principal) {
        agendaService.supprimerCreneau(code, principal.getName());
        return REDIRECTION;
    }

    /** POST /medecin/agenda/vacances : ajoute une période de vacances. */
    @PostMapping("/vacances")
    public String ajouterVacances(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
                                  @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
                                  @RequestParam(required = false) Integer codeSpecialite,
                                  Principal principal, RedirectAttributes redirection) {
        try {
            agendaService.ajouterVacances(debut, fin, codeSpecialite, principal.getName());
            redirection.addFlashAttribute("succes", "Vacances enregistrées.");
        } catch (IllegalArgumentException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return REDIRECTION;
    }

    /** POST /medecin/agenda/vacances/{code}/supprimer */
    @PostMapping("/vacances/{code}/supprimer")
    public String supprimerVacances(@PathVariable Integer code, Principal principal) {
        agendaService.supprimerVacances(code, principal.getName());
        return REDIRECTION;
    }
}
