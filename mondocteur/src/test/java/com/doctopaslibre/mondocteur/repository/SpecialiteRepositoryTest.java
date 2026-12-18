package com.doctopaslibre.mondocteur.repository;

import com.doctopaslibre.mondocteur.entity.Specialite;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
@Transactional
class SpecialiteRepositoryTest {

    @Autowired
    private SpecialiteRepository specialiteRepository;

    @Test
    void devraitEnregistrerEtRelireUneSpecialite() {
        // 1. Préparation (adapte les setters selon les champs exacts de ton entité Specialite)
        Specialite specialite = new Specialite();
        specialite.setId(1);
        specialite.setNom("Cardiologie");

        // 2. Action
        Specialite sauvegardee = specialiteRepository.save(specialite);
        Optional<Specialite> retrouvee = specialiteRepository.findById(1);

        // 3. Vérification
        assertNotNull(sauvegardee);
        assertTrue(retrouvee.isPresent());
        assertEquals("Cardiologie", retrouvee.get().getNom());
    }

}