package com.doctopaslibre.mondocteur.repository;

import com.doctopaslibre.mondocteur.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<Document, Integer> {
}