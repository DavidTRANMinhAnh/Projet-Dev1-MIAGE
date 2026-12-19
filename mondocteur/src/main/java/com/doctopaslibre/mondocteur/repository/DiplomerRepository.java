package com.doctopaslibre.mondocteur.repository;

import java.util.List;
import java.util.Optional;

import com.doctopaslibre.mondocteur.entity.Diplomer;
import com.doctopaslibre.mondocteur.entity.DiplomerId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiplomerRepository extends JpaRepository<Diplomer, DiplomerId> {

    // Diplômes d'un médecin (id.code = code du médecin)
    List<Diplomer> findByIdCode(Integer codeMedecin);

    // Le lien médecin-diplôme d'un document (pour savoir à qui il appartient)
    Optional<Diplomer> findByIdId(Integer idDocument);
}
