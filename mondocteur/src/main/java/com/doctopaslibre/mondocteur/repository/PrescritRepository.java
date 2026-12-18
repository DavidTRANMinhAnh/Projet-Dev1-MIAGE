package com.doctopaslibre.mondocteur.repository;

import com.doctopaslibre.mondocteur.entity.Medicament;
import com.doctopaslibre.mondocteur.entity.Prescrit;
import com.doctopaslibre.mondocteur.entity.PrescritId;
import com.doctopaslibre.mondocteur.entity.Specialite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PrescritRepository extends JpaRepository<Prescrit, PrescritId> {
}