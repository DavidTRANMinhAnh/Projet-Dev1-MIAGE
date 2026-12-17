package com.doctopaslibre.mondocteur.repository;

import com.doctopaslibre.mondocteur.entity.Indisponibilite;
import com.doctopaslibre.mondocteur.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IndisponibiliteRepository extends JpaRepository<Indisponibilite, Integer> {

    // Plus grand code : sert à calculer le code suivant (pas d'auto-incrément en base)
    Optional<Indisponibilite> findTopByOrderByIdDesc();

    // Périodes d'absence (vacances) d'un médecin (colonne code_1)
    List<Indisponibilite> findByCode1(Utilisateur medecin);
}
