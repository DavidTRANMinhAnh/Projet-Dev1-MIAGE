package com.doctopaslibre.mondocteur.entity;

import com.doctopaslibre.mondocteur.model.Role;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.Size;

/**
 * Classe Laboratoire, reprise du prototype (Prototypes/src/doctopaslibre/modele/Laboratoire.java).
 * nom et prenom sont ceux de la personne responsable du compte.
 */
@Entity
@DiscriminatorValue("LABORATOIRE")
public class Laboratoire extends Utilisateur {

    @Size(max = 50)
    @Column(name = "raison_sociale", length = 50)
    private String raisonSociale;

    public Laboratoire() {
        setRole(Role.LABORATOIRE.name());
    }

    @Override
    protected String prefixe() {
        return "LAB";
    }

    /** US.LAB.1 : dépôt des résultats d'analyse (diagramme UML). */
    public void deposerResultats(Document resultats, Patient patient, Medecin prescripteur) {
        // À définir plus tard (US.LAB.1, hors sprint).
    }

    public String getRaisonSociale() {
        return raisonSociale;
    }

    public void setRaisonSociale(String raisonSociale) {
        this.raisonSociale = raisonSociale;
    }
}
