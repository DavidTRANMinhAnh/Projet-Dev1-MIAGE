package com.doctopaslibre.mondocteur.entity;

import java.time.LocalDate;

import com.doctopaslibre.mondocteur.model.Abonnement;
import com.doctopaslibre.mondocteur.model.Role;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.Size;

/**
 * Classe Patient, reprise du prototype (Prototypes/src/doctopaslibre/modele/Patient.java).
 * Un patient est un utilisateur (role = PATIENT).
 * US : US.U.NI.1 (création), US.P.S.1 (santé+).
 */
@Entity
@DiscriminatorValue("PATIENT")
public class Patient extends Utilisateur {

    // Obligatoire à l'inscription (InscriptionService), affichée au format JJ/MM/AAAA
    @Column(name = "date_naissance")
    private LocalDate dateNaissance;

    // Acceptation des CGU à l'inscription ; null pour un compte créé avant cette colonne
    @Column(name = "cgu_acceptees")
    private Boolean cguAcceptees;

    // Texte = nom d'une constante de Abonnement ; un compte est créé en SANTE (gratuit), comme dans le prototype
    @Size(max = 50)
    @Column(name = "abonement", length = 50)
    private String abonement = Abonnement.SANTE.name();

    @Size(max = 50)
    @Column(name = "mutuelle", length = 50)
    private String mutuelle;

    public Patient() {
        setRole(Role.PATIENT.name());
    }

    @Override
    protected String prefixe() {
        return "PAT";
    }

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(LocalDate dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public boolean isCguAcceptees() {
        return Boolean.TRUE.equals(cguAcceptees);
    }

    public void setCguAcceptees(boolean cguAcceptees) {
        this.cguAcceptees = cguAcceptees;
    }

    public String getAbonement() {
        return abonement;
    }

    public void setAbonement(String abonement) {
        this.abonement = abonement;
    }

    public String getMutuelle() {
        return mutuelle;
    }

    public void setMutuelle(String mutuelle) {
        this.mutuelle = mutuelle;
    }
}
