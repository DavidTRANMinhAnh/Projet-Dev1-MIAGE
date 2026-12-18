package com.doctopaslibre.mondocteur.entity;

import com.doctopaslibre.mondocteur.model.Role;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Classe Moderateur, reprise du prototype (Prototypes/src/doctopaslibre/modele/Moderateur.java).
 * Employé de DoctoPasLibre : vérifie les médecins (US.MOD.1). Jamais d'accès aux données de santé.
 */
@Entity
@DiscriminatorValue("MODERATEUR")
public class Moderateur extends Utilisateur {

    public Moderateur() {
        setRole(Role.MODERATEUR.name());
    }

    @Override
    protected String prefixe() {
        return "MOD";
    }
}
