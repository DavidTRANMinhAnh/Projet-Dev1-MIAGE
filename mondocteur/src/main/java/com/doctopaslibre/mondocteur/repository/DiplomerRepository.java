package com.doctopaslibre.mondocteur.repository;

import com.doctopaslibre.mondocteur.entity.Diplomer;
import com.doctopaslibre.mondocteur.entity.DiplomerId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiplomerRepository extends JpaRepository<Diplomer, DiplomerId> {
}