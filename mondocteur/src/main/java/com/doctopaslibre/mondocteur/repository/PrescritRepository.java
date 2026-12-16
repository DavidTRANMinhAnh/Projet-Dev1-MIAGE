package com.doctopaslibre.mondocteur.repository;

import com.doctopaslibre.mondocteur.entity.Medicament;
import com.doctopaslibre.mondocteur.entity.Prescrit;
import com.doctopaslibre.mondocteur.entity.PrescritId;
import com.doctopaslibre.mondocteur.entity.Specialite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PrescritRepository extends JpaRepository<Prescrit, PrescritId> {
    // 1. Récupérer toutes les lignes Prescrit pour une entité Specialite
    List<Prescrit> findByCodespe(Specialite specialite);

    // 2. Ou filtrer directement par le code de la spécialité (ex: "CARDIO")
    @Query("SELECT p FROM Prescrit p WHERE p.codespe.codeSpe = :codeSpe")
    List<Prescrit> findByCodeSpecialite(@Param("codeSpe") String codeSpe);

    // 3. Ou récupérer directement la liste des Medicament pour une spécialité donnée
    @Query("SELECT p.codemedica FROM Prescrit p WHERE p.codespe.codeSpe = :codeSpe")
    List<Medicament> findMedicamentsByCodeSpecialite(@Param("codeSpe") String codeSpe);
}