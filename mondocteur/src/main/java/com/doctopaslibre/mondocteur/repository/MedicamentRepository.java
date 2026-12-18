package com.doctopaslibre.mondocteur.repository;

import com.doctopaslibre.mondocteur.entity.Medicament;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicamentRepository extends JpaRepository<Medicament, Integer> {
}