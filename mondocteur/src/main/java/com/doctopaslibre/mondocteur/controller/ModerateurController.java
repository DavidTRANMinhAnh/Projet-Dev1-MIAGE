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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.doctopaslibre.mondocteur.entity.Medecin;
import com.doctopaslibre.mondocteur.model.StatutVerification;
import com.doctopaslibre.mondocteur.service.DiplomeService;
import com.doctopaslibre.mondocteur.service.VerificationMedecinService;

/**
 * Vérification des médecins par le modérateur (US.MOD.1).
 * /moderateur/** est réservé au rôle MODERATEUR (SecurityConfig).
 */
@Controller
@RequestMapping("/moderateur/demandes")
public class ModerateurController {

    private static final String REDIRECTION = "redirect:/moderateur/demandes";

    private final VerificationMedecinService verificationService;
    private final DiplomeService diplomeService;

    public ModerateurController(VerificationMedecinService verificationService, DiplomeService diplomeService) {
        this.verificationService = verificationService;
        this.diplomeService = diplomeService;
    }

    /** GET /moderateur/demandes : médecins en attente avec leurs diplômes. */
    @GetMapping
    public String afficher(Model model) {
        model.addAttribute("demandes", verificationService.demandesEnAttente());
        return "moderateur/demandes";
    }

    /** GET /moderateur/demandes/diplomes/{id}/fichier : affiche un diplôme à vérifier. */
    @GetMapping("/diplomes/{id}/fichier")
    public ResponseEntity<Resource> fichier(@PathVariable Integer id) {
        try {
            return FichierDiplome.reponse(diplomeService, diplomeService.diplome(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /** POST /moderateur/demandes/diplomes/{id}/verifier : marque un diplôme comme vérifié. */
    @PostMapping("/diplomes/{id}/verifier")
    public String verifierDiplome(@PathVariable Integer id, Principal principal, RedirectAttributes redirection) {
        try {
            verificationService.verifierDocument(id, principal.getName());
            redirection.addFlashAttribute("succes", "Diplôme vérifié.");
        } catch (IllegalArgumentException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return REDIRECTION;
    }

    /** POST /moderateur/demandes/medecins/{code}/valider : valide le médecin si tout est vérifié. */
    @PostMapping("/medecins/{code}/valider")
    public String valider(@PathVariable Integer code, Principal principal, RedirectAttributes redirection) {
        try {
            if (verificationService.validerMedecin(code, principal.getName())) {
                redirection.addFlashAttribute("succes", "Médecin validé : il est maintenant visible des patients.");
            } else {
                Medecin medecin = verificationService.medecin(code);
                redirection.addFlashAttribute("erreur", medecin.getStatutVerification() == StatutVerification.REFUSE
                        ? "Médecin refusé : " + medecin.getMotifRefus() + "."
                        : "Le médecin ne peut pas encore être validé : tous ses diplômes doivent être vérifiés.");
            }
        } catch (IllegalArgumentException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return REDIRECTION;
    }

    /** POST /moderateur/demandes/medecins/{code}/refuser : refuse le médecin (motif obligatoire). */
    @PostMapping("/medecins/{code}/refuser")
    public String refuser(@PathVariable Integer code, @RequestParam(required = false) String motif,
                          Principal principal, RedirectAttributes redirection) {
        try {
            verificationService.refuserMedecin(code, motif, principal.getName());
            redirection.addFlashAttribute("succes", "Médecin refusé.");
        } catch (IllegalArgumentException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return REDIRECTION;
    }
}
