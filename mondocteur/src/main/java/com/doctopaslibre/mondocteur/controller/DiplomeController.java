package com.doctopaslibre.mondocteur.controller;

import java.security.Principal;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.doctopaslibre.mondocteur.entity.Medecin;
import com.doctopaslibre.mondocteur.service.DiplomeService;

/**
 * Page "Mes diplômes" du médecin (US.M.4) : dépôt et statut de vérification.
 * /medecin/** est réservé au rôle MEDECIN (SecurityConfig).
 */
@Controller
@RequestMapping("/medecin/diplomes")
public class DiplomeController {

    private static final String REDIRECTION = "redirect:/medecin/diplomes";

    private final DiplomeService diplomeService;

    public DiplomeController(DiplomeService diplomeService) {
        this.diplomeService = diplomeService;
    }

    /** GET /medecin/diplomes : statut du compte, diplômes déposés et formulaire de dépôt. */
    @GetMapping
    public String afficher(Model model, Principal principal) {
        Medecin medecin = diplomeService.medecin(principal.getName());
        model.addAttribute("medecin", medecin);
        model.addAttribute("diplomes", diplomeService.diplomes(medecin.getId()));
        return "medecin/diplomes";
    }

    /** POST /medecin/diplomes : dépose un diplôme (PDF ou image, 5 Mo max). */
    @PostMapping
    public String deposer(@RequestParam(required = false) MultipartFile fichier,
                          @RequestParam(defaultValue = "false") boolean depuisEspace,
                          Principal principal, RedirectAttributes redirection) {
        try {
            diplomeService.deposer(fichier, principal.getName());
            redirection.addFlashAttribute("succes", "Diplôme déposé : il sera vérifié par un modérateur.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        // Envoyé depuis la fenêtre de l'espace médecin : on y revient
        return depuisEspace ? "redirect:/medecin" : REDIRECTION;
    }

    /** GET /medecin/diplomes/{id}/fichier : affiche un de SES diplômes. */
    @GetMapping("/{id}/fichier")
    public ResponseEntity<Resource> fichier(@PathVariable Integer id, Principal principal) {
        try {
            return FichierDiplome.reponse(diplomeService, diplomeService.diplomeDuMedecin(id, principal.getName()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
