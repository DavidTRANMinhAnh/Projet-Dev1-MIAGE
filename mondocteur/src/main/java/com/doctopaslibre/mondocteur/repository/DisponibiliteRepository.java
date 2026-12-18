package com.doctopaslibre.mondocteur.repository;

import com.doctopaslibre.mondocteur.entity.Disponibilite;
import com.doctopaslibre.mondocteur.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DisponibiliteRepository extends JpaRepository<Disponibilite, Integer> {

    // Plus grand code : sert à calculer le code suivant (pas d'auto-incrément en base)
    Optional<Disponibilite> findTopByOrderByIdDesc();

    // Créneaux d'un médecin (colonne code_1)
    List<Disponibilite> findByCode1(Utilisateur medecin);
}
