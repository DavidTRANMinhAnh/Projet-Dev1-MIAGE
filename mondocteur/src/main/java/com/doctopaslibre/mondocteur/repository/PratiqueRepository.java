package com.doctopaslibre.mondocteur.repository;

import com.doctopaslibre.mondocteur.entity.Pratique;
import com.doctopaslibre.mondocteur.entity.PratiqueId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PratiqueRepository extends JpaRepository<Pratique, PratiqueId> {
}