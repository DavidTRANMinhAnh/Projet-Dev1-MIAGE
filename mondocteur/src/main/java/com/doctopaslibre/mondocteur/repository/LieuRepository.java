package com.doctopaslibre.mondocteur.repository;

import com.doctopaslibre.mondocteur.entity.Lieu;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LieuRepository extends JpaRepository<Lieu, Integer> {
}