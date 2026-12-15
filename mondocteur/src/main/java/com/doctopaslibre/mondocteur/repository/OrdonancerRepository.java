package com.doctopaslibre.mondocteur.repository;

import com.doctopaslibre.mondocteur.entity.Ordonancer;
import com.doctopaslibre.mondocteur.entity.OrdonancerId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrdonancerRepository extends JpaRepository<Ordonancer, OrdonancerId> {
}