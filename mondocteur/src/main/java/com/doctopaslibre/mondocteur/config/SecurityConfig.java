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

import com.doctopaslibre.mondocteur.model.Role;
import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;


/**
 * Sécurité de l'application.
 *
 *  - /admin/** : réservé aux comptes dont le rôle est ADMINISTRATEUR.
 *  - Tout le reste reste ouvert pour l'instant (les autres pages n'ont pas encore de contrôle d'accès).
 *  - Connexion par e-mail + mot de passe sur /connexion, déconnexion sur /deconnexion.
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                    .requestMatchers("/admin/**").hasRole(Role.ADMINISTRATEUR.name())
                    .anyRequest().permitAll())
            .formLogin(form -> form
                    .loginPage("/connexion")            // notre page (ConnexionController)
                    .loginProcessingUrl("/connexion")   // Spring Security traite le POST du formulaire
                    .usernameParameter("email")
                    .passwordParameter("motDePasse")
                    .defaultSuccessUrl("/", false)      // retour à la page demandée, sinon à l'accueil
                    .failureUrl("/connexion?erreur")
                    .permitAll())
            .logout(logout -> logout
                    .logoutUrl("/deconnexion")
                    .logoutSuccessUrl("/?deconnecte"))
            .csrf(csrf -> csrf.disable());
        return http.build();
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
