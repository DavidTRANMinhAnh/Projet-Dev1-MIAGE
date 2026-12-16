package com.doctopaslibre.mondocteur.repository;

import com.doctopaslibre.mondocteur.entity.Recomendation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecomendationRepository extends JpaRepository<Recomendation, Integer> {
}