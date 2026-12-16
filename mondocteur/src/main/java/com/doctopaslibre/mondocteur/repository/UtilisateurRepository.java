package com.doctopaslibre.mondocteur.repository;

import com.doctopaslibre.mondocteur.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Integer> {

    // Recherche par e-mail (identifiant de connexion), sans tenir compte des majuscules
    Optional<Utilisateur> findByAdressemailIgnoreCase(String adressemail);

    boolean existsByAdressemailIgnoreCase(String adressemail);

    // Compte qui a le plus grand code : sert à calculer le code suivant
    // (la colonne utilisateur.code n'est pas auto-incrémentée en base)
    Optional<Utilisateur> findTopByOrderByIdDesc();
}
