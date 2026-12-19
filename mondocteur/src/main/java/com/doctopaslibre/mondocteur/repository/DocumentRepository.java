package com.doctopaslibre.mondocteur.repository;

import java.util.Optional;

import com.doctopaslibre.mondocteur.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<Document, Integer> {

    // Document qui a le plus grand id : sert à calculer l'id suivant (colonne non auto-incrémentée)
    Optional<Document> findTopByOrderByIdDesc();
}
