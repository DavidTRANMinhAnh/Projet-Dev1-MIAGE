package com.doctopaslibre.mondocteur.repository;

import static org.junit.jupiter.api.Assertions.*;
import com.doctopaslibre.mondocteur.entity.Patient;
import com.doctopaslibre.mondocteur.entity.Specialite;
import com.doctopaslibre.mondocteur.entity.Utilisateur;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@SpringBootTest
@Transactional
class UtilisateurRepositoryTest     {

    @Autowired
    private UtilisateurRepository UtilisateurRepository;

    @Test
    void devraitEnregistrerEtRelireUnUtilisateur() {
        // 1. Préparation (adapte les setters selon les champs exacts de ton entité Utilisateur)
        Utilisateur utilisateur = new Patient();
        utilisateur.setId(1);
        utilisateur.setCoordonneesBanque("Cardiologie");

        // 2. Action
        Utilisateur sauvegardee = UtilisateurRepository.save(utilisateur);
        Optional<Utilisateur> retrouvee = UtilisateurRepository.findById(1);

        // 3. Vérification
        assertNotNull(sauvegardee);
        assertTrue(retrouvee.isPresent());
        assertEquals("Cardiologie", retrouvee.get().getCoordonneesBanque());
    }
}

