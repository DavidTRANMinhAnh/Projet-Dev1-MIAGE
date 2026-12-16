package com.doctopaslibre.mondocteur.repository;

import com.doctopaslibre.mondocteur.entity.Partager;
import com.doctopaslibre.mondocteur.entity.PartagerId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartagerRepository extends JpaRepository<Partager, PartagerId> {
}