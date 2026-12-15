package com.doctopaslibre.mondocteur.repository;

import com.doctopaslibre.mondocteur.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, String> {
}