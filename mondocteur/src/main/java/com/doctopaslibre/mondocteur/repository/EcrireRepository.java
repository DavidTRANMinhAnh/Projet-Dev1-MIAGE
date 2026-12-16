package com.doctopaslibre.mondocteur.repository;

import com.doctopaslibre.mondocteur.entity.Ecrire;
import com.doctopaslibre.mondocteur.entity.EcrireId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EcrireRepository extends JpaRepository<Ecrire, EcrireId> {
}