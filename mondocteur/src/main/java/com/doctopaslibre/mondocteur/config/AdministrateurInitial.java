package com.doctopaslibre.mondocteur.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;
import com.doctopaslibre.mondocteur.service.AdministrateurService;

/**
 * Crée le premier administrateur au démarrage de l'application.
 *
 * L'e-mail et le mot de passe viennent des variables d'environnement
 * ADMIN_EMAIL et ADMIN_PASSWORD (jamais écrits dans le code ni dans git).
 * Si elles sont absentes, ou si le compte existe déjà, il ne se passe rien.
 */
@Component
public class AdministrateurInitial implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(AdministrateurInitial.class);

    private final AdministrateurService administrateurService;
    private final UtilisateurRepository utilisateurRepository;
    private final String email;
    private final String motDePasse;

    public AdministrateurInitial(AdministrateurService administrateurService,
                                 UtilisateurRepository utilisateurRepository,
                                 @Value("${app.admin.email:}") String email,
                                 @Value("${app.admin.mot-de-passe:}") String motDePasse) {
        this.administrateurService = administrateurService;
        this.utilisateurRepository = utilisateurRepository;
        this.email = email;
        this.motDePasse = motDePasse;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() || motDePasse.isBlank()) {
            return; // pas de configuration : rien à créer
        }
        if (utilisateurRepository.existsByAdressemailIgnoreCase(email.trim())) {
            return; // déjà créé lors d'un démarrage précédent
        }
        try {
            administrateurService.creerAdministrateur(email, motDePasse);
            LOG.info("Administrateur initial créé : {}", email.trim());
        } catch (RuntimeException e) {
            // Mot de passe trop faible, e-mail invalide ou refus de la base :
            // on n'empêche pas l'application de démarrer
            LOG.warn("Administrateur initial non créé : {}", e.getMessage());
        }
    }
}
