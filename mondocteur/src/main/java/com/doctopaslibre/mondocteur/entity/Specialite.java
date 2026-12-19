package com.doctopaslibre.mondocteur.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "specialite")
public class Specialite {
    @Id
    @Column(name = "codespe", nullable = false)
    private Integer id;

    @Size(max = 50)
    @Column(name = "nom", length = 50)
    private String nom;

    @Column(name = "capacitemax")
    private Integer capacitemax;

    // ----- Méthodes du diagramme UML -----

    /** US.M.9 : ce médicament est-il dans le champ de la spécialité ? */
    public boolean peutPrescrire(Medicament m) {
        // À définir plus tard : la règle existe dans PrescriptionService.peutPrescrire (lecture en base).
        return false;
    }

    /** US.M.9 */
    public void autoriserMedicament(Medicament m) {
        // À définir plus tard : ligne Prescrit (PrescritRepository) dans un service.
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Integer getCapacitemax() {
        return capacitemax;
    }

    public void setCapacitemax(Integer capacitemax) {
        this.capacitemax = capacitemax;
    }

}