package com.doctopaslibre.mondocteur.repository;

import com.doctopaslibre.mondocteur.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Integer> {

    // Recherche par e-mail (identifiant de connexion), sans tenir compte des majuscules
    Optional<Utilisateur> findByAdressemailIgnoreCase(String adressemail);

    boolean existsByAdressemailIgnoreCase(String adressemail);

    // Compte qui a le plus grand code : sert à calculer le code suivant
    // (la colonne utilisateur.code n'est pas auto-incrémentée en base)
    Optional<Utilisateur> findTopByOrderByIdDesc();

    // Un compte qui devient médecin part "en attente" (prototype). Requête SQL directe :
    // l'objet chargé est encore de l'ancienne sous-classe et n'a pas ce champ.
    @Transactional
    @Modifying
    @Query(value = "update utilisateur set statut_verification = 'EN_ATTENTE' where code = :code and statut_verification is null",
           nativeQuery = true)
    void mettreEnAttenteSiSansStatut(@Param("code") Integer code);
}
