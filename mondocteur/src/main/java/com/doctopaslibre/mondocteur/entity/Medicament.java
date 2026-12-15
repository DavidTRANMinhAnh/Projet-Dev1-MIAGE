package com.doctopaslibre.mondocteur.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "medicament")
public class Medicament {
    @Id
    @Size(max = 50)
    @Column(name = "codemedica", nullable = false, length = 50)
    private String codemedica;

    @Size(max = 50)
    @Column(name = "nom", length = 50)
    private String nom;

    public String getCodemedica() {
        return codemedica;
    }

    public void setCodemedica(String codemedica) {
        this.codemedica = codemedica;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

}