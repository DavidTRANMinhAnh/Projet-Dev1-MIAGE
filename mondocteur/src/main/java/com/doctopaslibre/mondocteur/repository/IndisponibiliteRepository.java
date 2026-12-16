package com.doctopaslibre.mondocteur.repository;

import com.doctopaslibre.mondocteur.entity.Indisponibilite;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IndisponibiliteRepository extends JpaRepository<Indisponibilite, Integer> {
}