package com.doctopaslibre.mondocteur.entity;

import com.doctopaslibre.mondocteur.model.Role;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Administrateur : gère les comptes depuis /admin.
 * Ce rôle n'existe pas dans le prototype ; la classe suit le même modèle que Moderateur.
 */
@Entity
@DiscriminatorValue("ADMINISTRATEUR")
public class Administrateur extends Utilisateur {

    public Administrateur() {
        setRole(Role.ADMINISTRATEUR.name());
    }

    @Override
    protected String prefixe() {
        return "ADM";
    }
}
