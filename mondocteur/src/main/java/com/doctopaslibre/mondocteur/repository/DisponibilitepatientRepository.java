package com.doctopaslibre.mondocteur.repository;

import com.doctopaslibre.mondocteur.entity.Disponibilitepatient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DisponibilitepatientRepository extends JpaRepository<Disponibilitepatient, Integer> {

    // Disponibilité qui a le plus grand code : sert à calculer le code suivant
    // (la colonne disponibilitepatient.code n'est pas auto-incrémentée en base)
    Optional<Disponibilitepatient> findTopByOrderByIdDesc();
}
