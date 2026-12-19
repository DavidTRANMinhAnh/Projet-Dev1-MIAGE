package com.doctopaslibre.mondocteur.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Entity
@Table(name = "document")
public class Document {
    @Id
    @Column(name = "id", nullable = false)
    private Integer id;

    @Size(max = 50)
    @Column(name = "nom", length = 50)
    private String nom;

    // Nom du fichier enregistré sur le serveur (diplômes : voir DiplomeService)
    @Size(max = 255)
    @Column(name = "lien", length = 255)
    private String lien;

    @Column(name = "verifier")
    private Boolean verifier;

    @Column(name = "datecreation")
    private LocalDate datecreation;

    /** Le document est validé (par un modérateur pour un diplôme). */
    public void valider() {
        this.verifier = true;
    }

    /** Le document a-t-il été vérifié ? (null = jamais vérifié) */
    public boolean estVerifie() {
        return Boolean.TRUE.equals(verifier);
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

    public String getLien() {
        return lien;
    }

    public void setLien(String lien) {
        this.lien = lien;
    }

    public Boolean getVerifier() {
        return verifier;
    }

    public void setVerifier(Boolean verifier) {
        this.verifier = verifier;
    }

    public LocalDate getDatecreation() {
        return datecreation;
    }

    public void setDatecreation(LocalDate datecreation) {
        this.datecreation = datecreation;
    }

}