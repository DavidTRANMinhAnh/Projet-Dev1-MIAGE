package com.doctopaslibre.mondocteur.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.doctopaslibre.mondocteur.model.Role;
import com.doctopaslibre.mondocteur.service.InscriptionService;

/**
 * Inscription publique (pages ouvertes à tous, voir SecurityConfig) :
 *  - /inscription               : compte patient ;
 *  - /inscription/professionnel : compte médecin ou laboratoire.
 * Les deux portails utilisent la même vue "inscription" (attribut "professionnel").
 * /cgu affiche les conditions générales à accepter.
 */
@Controller
public class InscriptionController {

    private static final String VUE = "inscription";

    private final InscriptionService inscriptionService;

    public InscriptionController(InscriptionService inscriptionService) {
        this.inscriptionService = inscriptionService;
    }

    @GetMapping("/inscription")
    public String patient(Authentication authentification, Model model) {
        return afficher(authentification, model, false);
    }

    @GetMapping("/inscription/professionnel")
    public String professionnel(Authentication authentification, Model model) {
        return afficher(authentification, model, true);
    }

    @PostMapping("/inscription")
    public String inscrirePatient(@RequestParam String prenom, @RequestParam String nom,
                                  @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateNaissance,
                                  @RequestParam String email, @RequestParam String motDePasse,
                                  @RequestParam String confirmation,
                                  @RequestParam(defaultValue = "false") boolean cgu, Model model) {
        return inscrire(Role.PATIENT, prenom, nom, dateNaissance, email, motDePasse, confirmation, null, null, cgu, model, false);
    }

    @PostMapping("/inscription/professionnel")
    public String inscrireProfessionnel(@RequestParam(required = false) Role role,
                                        @RequestParam String prenom, @RequestParam String nom,
                                        @RequestParam String email, @RequestParam String motDePasse,
                                        @RequestParam String confirmation,
                                        @RequestParam(required = false) String numeroRpps,
                                        @RequestParam(required = false) String raisonSociale,
                                        @RequestParam(defaultValue = "false") boolean cgu, Model model) {
        // Le portail pro ne crée jamais de compte patient
        Role choisi = role == Role.PATIENT ? null : role;
        return inscrire(choisi, prenom, nom, null, email, motDePasse, confirmation, numeroRpps, raisonSociale, cgu, model, true);
    }

    @GetMapping("/cgu")
    public String cgu() {
        return "cgu";
    }

    private String afficher(Authentication authentification, Model model, boolean professionnel) {
        // Déjà connecté : pas de nouveau compte
        if (UtilisateurConnecteAdvice.estConnecte(authentification)) {
            return "redirect:/";
        }
        model.addAttribute("professionnel", professionnel);
        return VUE;
    }

    private String inscrire(Role role, String prenom, String nom, LocalDate dateNaissance, String email, String motDePasse,
                            String confirmation, String numeroRpps, String raisonSociale, boolean cgu,
                            Model model, boolean professionnel) {
        try {
            inscriptionService.inscrire(role, prenom, nom, dateNaissance, email, motDePasse, confirmation,
                    numeroRpps, raisonSociale, cgu);
        } catch (IllegalArgumentException e) {
            // On réaffiche le formulaire avec ce qui a été saisi (jamais le mot de passe)
            model.addAttribute("professionnel", professionnel);
            model.addAttribute("erreur", e.getMessage());
            model.addAttribute("role", role);
            model.addAttribute("prenom", prenom);
            model.addAttribute("nom", nom);
            model.addAttribute("dateNaissance", dateNaissance);
            model.addAttribute("email", email);
            model.addAttribute("numeroRpps", numeroRpps);
            model.addAttribute("raisonSociale", raisonSociale);
            return VUE;
        }
        // Médecin : la page de connexion lui rappelle de déposer ses diplômes
        return role == Role.MEDECIN ? "redirect:/connexion?inscrit&medecin" : "redirect:/connexion?inscrit";
    }
}
