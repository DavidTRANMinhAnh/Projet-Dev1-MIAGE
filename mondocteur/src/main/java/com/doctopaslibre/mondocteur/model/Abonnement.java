package com.doctopaslibre.mondocteur.model;

/**
 * Abonnements possibles d'un patient.
 *
 * Dans la base, la colonne utilisateur.abonement est un texte :
 * elle doit contenir exactement le nom de la constante (ex. "SANTE_PLUS").
 * À compléter avec l'équipe si d'autres abonnements existent.
 */
public enum Abonnement {
    SANTE,      // Gratuit : abonnement d'un patient à sa création (prototype)
    SANTE_PLUS;

    /**
     * Vrai si le texte stocké en base correspond à cet abonnement.
     */
    public boolean correspond(String valeurEnBase) {
        return name().equals(valeurEnBase);
    }
}
