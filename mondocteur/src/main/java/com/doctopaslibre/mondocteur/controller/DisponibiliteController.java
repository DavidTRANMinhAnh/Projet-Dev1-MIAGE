package com.doctopaslibre.mondocteur.controller;

import java.security.Principal;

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
     * Ajouté au modèle de chaque page de ce contrôleur : vrai si le patient est Santé+.
     * Sinon la page affiche un message à la place du formulaire.
     */
    @ModelAttribute("santePlus")
    public boolean santePlus(Principal principal) {
        return principal != null && disponibiliteService.estSantePlus(principal.getName());
    }

    /**
     * GET /patient/disponibilites
     * Affiche la page avec la liste des disponibilités et un formulaire vide.
     */
    @GetMapping
    public String afficher(Model model, Principal principal) {
        // La liste affichée dans le tableau
        model.addAttribute("disponibilites", disponibiliteService.lister(principal.getName()));
        // Un objet vide que le formulaire va remplir (th:object="${disponibiliteDto}")
        model.addAttribute("disponibiliteDto", new DisponibiliteDto());
        return VUE;
    }

    /**
     * GET /patient/disponibilites/modifier/{code}
     * Affiche la même page, avec le formulaire prérempli par la disponibilité à modifier.
     */
    @GetMapping("/modifier/{code}")
    public String modifier(@PathVariable("code") Integer code, Model model, Principal principal) {
        model.addAttribute("disponibilites", disponibiliteService.lister(principal.getName()));
        try {
            model.addAttribute("disponibiliteDto", disponibiliteService.trouver(code, principal.getName()));
        } catch (IllegalArgumentException e) {
            // Code inconnu (ex. disponibilité supprimée entre-temps) : formulaire vide + message
            model.addAttribute("disponibiliteDto", new DisponibiliteDto());
            model.addAttribute("erreur", e.getMessage());
        }
        return VUE;
    }

    /**
     * POST /patient/disponibilites
     * Reçoit le formulaire rempli : ajoute la disponibilité si elle n'a pas de code,
     * sinon met à jour celle qui a ce code.
     *
     * @Valid déclenche les contrôles du DTO (@NotNull sur les heures).
     * BindingResult contient les erreurs éventuelles : il doit être placé
     * juste après le paramètre validé.
     */
    @PostMapping
    public String ajouter(@Valid @ModelAttribute("disponibiliteDto") DisponibiliteDto disponibiliteDto,
                          BindingResult resultat,
                          Model model,
                          Principal principal) {
        String email = principal.getName();

        // 1) Le formulaire est incomplet ou mal rempli : on réaffiche la page
        if (resultat.hasErrors()) {
            model.addAttribute("disponibilites", disponibiliteService.lister(email));
            model.addAttribute("erreur", "Le formulaire contient des erreurs : vérifiez les heures saisies.");
            // disponibiliteDto est déjà dans le modèle grâce à @ModelAttribute,
            // donc les champs saisis restent remplis.
            return VUE;
        }

        // 2) Pas de code : nouvelle disponibilité. Un code : modification de l'existante.
        try {
            Integer code = disponibiliteDto.getCode();
            if (code == null) {
                disponibiliteService.definirDisponibilites(disponibiliteDto, email);
            } else {
                disponibiliteService.modifier(disponibiliteDto, email);
            }
        } catch (IllegalArgumentException e) {
            // Le service refuse (ex. : heure de fin avant l'heure de début)
            model.addAttribute("disponibilites", disponibiliteService.lister(email));
            model.addAttribute("erreur", e.getMessage());
            return VUE;
        }

        // 3) Succès : on redirige vers la page (évite un double envoi si on actualise)
        return "redirect:/patient/disponibilites";
    }

    /**
     * POST /patient/disponibilites/supprimer/{code}
     * Supprime la disponibilité qui a ce code, si elle appartient au patient connecté.
     */
    @PostMapping("/supprimer/{code}")
    public String supprimer(@PathVariable("code") Integer code, Principal principal) {
        disponibiliteService.supprimer(code, principal.getName());
        return "redirect:/patient/disponibilites";
    }
}
