package com.doctopaslibre.mondocteur.model;

/**
 * Rôles de l'application, stockés en texte dans la colonne utilisateur.role.
 *
 * Reprend les 4 rôles du modèle de Hiba (src/doctopaslibre/modele/Role.java, US.TECH.4)
 * et ajoute ADMINISTRATEUR, qui gère les comptes depuis l'interface /admin.
 */
public enum Role {
    PATIENT,
    MEDECIN,
    MODERATEUR,
    LABORATOIRE,
    ADMINISTRATEUR
}
