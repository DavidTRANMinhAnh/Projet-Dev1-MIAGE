package com.doctopaslibre.mondocteur.repository;

import com.doctopaslibre.mondocteur.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, String> {

    // Recherche par e-mail (identifiant de connexion), sans tenir compte des majuscules
    Optional<Utilisateur> findByAdressemailIgnoreCase(String adressemail);

    boolean existsByAdressemailIgnoreCase(String adressemail);
}
