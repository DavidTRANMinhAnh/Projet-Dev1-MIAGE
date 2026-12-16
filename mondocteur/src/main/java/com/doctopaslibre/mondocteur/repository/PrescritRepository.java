package com.doctopaslibre.mondocteur.repository;

import com.doctopaslibre.mondocteur.entity.Prescrit;
import com.doctopaslibre.mondocteur.entity.PrescritId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrescritRepository extends JpaRepository<Prescrit, PrescritId> {
}