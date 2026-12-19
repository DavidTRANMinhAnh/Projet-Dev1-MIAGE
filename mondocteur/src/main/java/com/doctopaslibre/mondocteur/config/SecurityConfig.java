package com.doctopaslibre.mondocteur.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;

import com.doctopaslibre.mondocteur.controller.UtilisateurConnecteAdvice;
import com.doctopaslibre.mondocteur.model.Role;
import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;


/**
 * Sécurité de l'application.
 *
 *  - /admin/** : réservé aux comptes dont le rôle est ADMINISTRATEUR.
 *  - /patient/**, /medecin/**, /moderateur/**, /laboratoire/** : chaque espace est réservé à son rôle.
 *  - Tout le reste reste ouvert pour l'instant (les autres pages n'ont pas encore de contrôle d'accès).
 *  - CSRF actif : Thymeleaf ajoute le jeton caché dans chaque formulaire th:action.
 *  - Connexion par e-mail + mot de passe sur /connexion, déconnexion sur /deconnexion.
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                    .requestMatchers("/admin/**").hasRole(Role.ADMINISTRATEUR.name())
                    .requestMatchers("/patient/**").hasRole(Role.PATIENT.name())
                    .requestMatchers("/medecin/**").hasRole(Role.MEDECIN.name())
                    .requestMatchers("/moderateur/**").hasRole(Role.MODERATEUR.name())
                    .requestMatchers("/laboratoire/**").hasRole(Role.LABORATOIRE.name())
                    .anyRequest().permitAll())
            .formLogin(form -> form
                    .loginPage("/connexion")            // notre page (ConnexionController)
                    .loginProcessingUrl("/connexion")   // Spring Security traite le POST du formulaire
                    .usernameParameter("email")
                    .passwordParameter("motDePasse")
                    .successHandler(apresConnexion())   // admin : /admin, sinon page demandée ou accueil
                    .failureUrl("/connexion?erreur")
                    .permitAll())
            .logout(logout -> logout
                    .logoutUrl("/deconnexion")
                    .logoutSuccessUrl("/?deconnecte"));
        return http.build();
    }

    /**
     * Redirection après une connexion réussie :
     *  - un administrateur arrive toujours sur /admin/utilisateurs ;
     *  - un médecin revient sur la page qu'il voulait ouvrir, sinon sur son espace /medecin
     *    (où une fenêtre lui demande ses diplômes s'il n'en a déposé aucun) ;
     *  - les autres reviennent sur la page qu'ils voulaient ouvrir, sinon sur l'accueil.
     */
    private AuthenticationSuccessHandler apresConnexion() {
        SavedRequestAwareAuthenticationSuccessHandler parDefaut = new SavedRequestAwareAuthenticationSuccessHandler();
        parDefaut.setDefaultTargetUrl("/");
        SavedRequestAwareAuthenticationSuccessHandler medecin = new SavedRequestAwareAuthenticationSuccessHandler();
        medecin.setDefaultTargetUrl("/medecin");

        return (requete, reponse, authentification) -> {
            if (UtilisateurConnecteAdvice.estAdmin(authentification)) {
                reponse.sendRedirect(requete.getContextPath() + "/admin/utilisateurs");
            } else if (authentification.getAuthorities().stream()
                    .anyMatch(a -> ("ROLE_" + Role.MEDECIN.name()).equals(a.getAuthority()))) {
                medecin.onAuthenticationSuccess(requete, reponse, authentification);
            } else {
                parDefaut.onAuthenticationSuccess(requete, reponse, authentification);
            }
        };
    }

    /**
     * BCrypt : empreinte salée de 60 caractères, la taille de la colonne utilisateur.mdp.
     */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Charge un compte depuis la table utilisateur à partir de son e-mail.
     * Le rôle stocké (ex. "ADMINISTRATEUR") devient l'autorité "ROLE_ADMINISTRATEUR".
     */
    @Bean
    UserDetailsService userDetailsService(UtilisateurRepository utilisateurRepository) {
        return email -> utilisateurRepository.findByAdressemailIgnoreCase(email == null ? "" : email.trim())
                .filter(u -> u.getMdp() != null)
                .map(u -> User.withUsername(u.getAdressemail())
                        .password(u.getMdp())
                        .authorities(u.getRole() == null ? new String[0] : new String[] {"ROLE_" + u.getRole()})
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Identifiants incorrects."));
    }
}
