package com.doctopaslibre.mondocteur.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.doctopaslibre.mondocteur.dto.DisponibiliteDto;
import com.doctopaslibre.mondocteur.service.DisponibiliteService;

import jakarta.validation.Valid;

/**
 * Contrôleur de la page « Mes disponibilités » du patient Santé+ (US.P.S+.6, #28).
 *
 * Un contrôleur reçoit les requêtes HTTP du navigateur, appelle le service
 * pour faire le travail, puis choisit la page Thymeleaf à afficher.
 *
 * Toutes les URL de ce contrôleur commencent par /patient/disponibilites.
 */
@Controller
@RequestMapping("/patient/disponibilites")
public class DisponibiliteController {

    // Nom de la vue Thymeleaf : src/main/resources/templates/patient/disponibilites.html
    private static final String VUE = "patient/disponibilites";

    // Le service qui contient la logique métier (liste, ajout, suppression)
    private final DisponibiliteService disponibiliteService;

    /**
     * Injection par constructeur : Spring crée le service et nous le donne ici.
     * (Pas besoin de @Autowired quand il n'y a qu'un seul constructeur.)
     */
    public DisponibiliteController(DisponibiliteService disponibiliteService) {
        this.disponibiliteService = disponibiliteService;
    }

    /**
     * GET /patient/disponibilites
     * Affiche la page avec la liste des disponibilités et un formulaire vide.
     */
    @GetMapping
    public String afficher(Model model) {
        // La liste affichée dans le tableau
        model.addAttribute("disponibilites", disponibiliteService.lister());
        // Un objet vide que le formulaire va remplir (th:object="${disponibiliteDto}")
        model.addAttribute("disponibiliteDto", new DisponibiliteDto());
        return VUE;
    }

    /**
     * POST /patient/disponibilites
     * Reçoit le formulaire rempli et ajoute la disponibilité.
     *
     * @Valid déclenche les contrôles du DTO (@NotNull sur les heures).
     * BindingResult contient les erreurs éventuelles : il doit être placé
     * juste après le paramètre validé.
     */
    @PostMapping
    public String ajouter(@Valid @ModelAttribute("disponibiliteDto") DisponibiliteDto disponibiliteDto,
                          BindingResult resultat,
                          Model model) {

        // 1) Le formulaire est incomplet ou mal rempli : on réaffiche la page
        if (resultat.hasErrors()) {
            model.addAttribute("disponibilites", disponibiliteService.lister());
            model.addAttribute("erreur", "Le formulaire contient des erreurs : vérifiez les heures saisies.");
            // disponibiliteDto est déjà dans le modèle grâce à @ModelAttribute,
            // donc les champs saisis restent remplis.
            return VUE;
        }

        // 2) On demande au service d'ajouter la disponibilité
        try {
            disponibiliteService.ajouter(disponibiliteDto);
        } catch (IllegalArgumentException e) {
            // Le service refuse (ex. : heure de fin avant l'heure de début)
            model.addAttribute("disponibilites", disponibiliteService.lister());
            model.addAttribute("erreur", e.getMessage());
            return VUE;
        }

        // 3) Succès : on redirige vers la page (évite un double envoi si on actualise)
        return "redirect:/patient/disponibilites";
    }

    /**
     * POST /patient/disponibilites/supprimer/{index}
     * Supprime la disponibilité à la position "index" dans la liste.
     */
    @PostMapping("/supprimer/{index}")
    public String supprimer(@PathVariable("index") int index) {
        disponibiliteService.supprimer(index);
        return "redirect:/patient/disponibilites";
    }
}
