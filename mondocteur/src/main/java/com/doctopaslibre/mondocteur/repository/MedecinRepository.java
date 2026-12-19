package com.doctopaslibre.mondocteur.repository;

import java.util.List;

import com.doctopaslibre.mondocteur.entity.Medecin;
import com.doctopaslibre.mondocteur.model.StatutVerification;
import org.springframework.data.jpa.repository.JpaRepository;

/** Médecins seulement (lignes de la table utilisateur avec role = MEDECIN). */
public interface MedecinRepository extends JpaRepository<Medecin, Integer> {

    // US.MOD.1 : médecins "en attente" de vérification
    List<Medecin> findByStatutVerification(StatutVerification statut);
}
