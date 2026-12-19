package com.doctopaslibre.mondocteur.repository;

import java.util.List;

import com.doctopaslibre.mondocteur.entity.Rendezvous;
import com.doctopaslibre.mondocteur.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RendezvousRepository extends JpaRepository<Rendezvous, Integer> {

    // Rendez-vous d'un patient (US.P.S.9)
    List<Rendezvous> findByCodePatien(Utilisateur patient);
}
