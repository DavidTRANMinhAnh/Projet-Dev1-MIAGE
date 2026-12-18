package com.doctopaslibre.mondocteur.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.doctopaslibre.mondocteur.dto.CompteDto;
import com.doctopaslibre.mondocteur.entity.Utilisateur;
import com.doctopaslibre.mondocteur.model.Abonnement;
import com.doctopaslibre.mondocteur.model.Role;
import com.doctopaslibre.mondocteur.service.AdministrateurService;

/**
 * Interface d'administration des comptes.
 * Toutes les URL /admin/** sont réservées au rôle ADMINISTRATEUR (SecurityConfig).
 *
 * Principal = l'utilisateur connecté ; principal.getName() renvoie son e-mail.
 */
@Controller
@RequestMapping("/admin")
public class AdministrateurController {

    private static final String REDIRECTION = "redirect:/admin/utilisateurs";

    private final AdministrateurService administrateurService;

    public AdministrateurController(AdministrateurService administrateurService) {
        this.administrateurService = administrateurService;
    }

    /** GET /admin/utilisateurs : liste des comptes. */
    @GetMapping({"", "/utilisateurs"})
    public String utilisateurs(Model model, Principal principal) {
        model.addAttribute("utilisateurs", administrateurService.lister());
        model.addAttribute("roles", Role.values());
        model.addAttribute("emailConnecte", principal.getName());
        return "admin/utilisateurs";
    }

    /** POST /admin/utilisateurs/{code}/role : change le rôle d'un compte. */
    @PostMapping("/utilisateurs/{code}/role")
    public String changerRole(@PathVariable Integer code, @RequestParam String role,
                              Principal principal, RedirectAttributes redirection) {
        try {
            administrateurService.changerRole(code, role, principal.getName());
            redirection.addFlashAttribute("succes", "Rôle mis à jour.");
        } catch (IllegalArgumentException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return REDIRECTION;
    }

    /** GET /admin/utilisateurs/{code}/modifier : formulaire des informations d'un compte. */
    @GetMapping("/utilisateurs/{code}/modifier")
    public String formulaireModification(@PathVariable Integer code, Model model, RedirectAttributes redirection) {
        try {
            model.addAttribute("compte", CompteDto.depuis(administrateurService.trouver(code)));
        } catch (IllegalArgumentException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
            return REDIRECTION;
        }
        model.addAttribute("abonnements", Abonnement.values());
        return "admin/utilisateur";
    }

    /** POST /admin/utilisateurs/{code}/modifier : enregistre les informations (pas le rôle ni le mot de passe). */
    @PostMapping("/utilisateurs/{code}/modifier")
    public String modifier(@PathVariable Integer code, @ModelAttribute("compte") CompteDto saisie,
                           Model model, Principal principal, RedirectAttributes redirection) {
        try {
            administrateurService.modifierInformations(code, saisie, principal.getName());
        } catch (IllegalArgumentException e) {
            // On réaffiche le formulaire avec ce qui a été saisi ; id, rôle et date viennent de la base, pas du formulaire
            CompteDto enBase;
            try {
                enBase = CompteDto.depuis(administrateurService.trouver(code));
            } catch (IllegalArgumentException introuvable) {
                redirection.addFlashAttribute("erreur", introuvable.getMessage());
                return REDIRECTION;
            }
            saisie.setId(code);
            saisie.setRole(enBase.getRole());
            saisie.setDateNaissance(enBase.getDateNaissance());
            model.addAttribute("abonnements", Abonnement.values());
            model.addAttribute("erreur", e.getMessage());
            return "admin/utilisateur";
        }
        redirection.addFlashAttribute("succes", "Informations du compte mises à jour.");
        return REDIRECTION;
    }

    /** POST /admin/utilisateurs/{code}/supprimer : supprime un compte. */
    @PostMapping("/utilisateurs/{code}/supprimer")
    public String supprimer(@PathVariable Integer code, Principal principal, RedirectAttributes redirection) {
        try {
            administrateurService.supprimer(code, principal.getName());
            redirection.addFlashAttribute("succes", "Compte supprimé.");
        } catch (IllegalArgumentException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return REDIRECTION;
    }

    /** POST /admin/administrateurs : crée un autre administrateur. */
    @PostMapping("/administrateurs")
    public String creerAdministrateur(@RequestParam String email, @RequestParam String motDePasse,
                                      RedirectAttributes redirection) {
        try {
            administrateurService.creerAdministrateur(email, motDePasse);
            redirection.addFlashAttribute("succes", "Administrateur créé.");
        } catch (IllegalArgumentException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
            redirection.addFlashAttribute("emailSaisi", email);
        }
        return REDIRECTION;
    }
}
