package com.doctopaslibre.mondocteur.model;

/**
 * Règle d'annulation choisie par le médecin (US.M.3), reprise du prototype (Medecin.TypeAnnulation).
 * Stockée en texte dans la colonne utilisateur.type_annulation.
 */
public enum TypeAnnulation {
    AUCUNE,     // Pas de règle choisie : rien ne se passe quand un patient annule.
    BLOCAGE,    // Le patient qui annule trop tard ne peut plus réserver en ligne avec ce médecin : il doit l'appeler.
    SEANCE_DUE  // Le patient qui annule trop tard reçoit une facture par e-mail (aucun paiement sur la plateforme).
}
