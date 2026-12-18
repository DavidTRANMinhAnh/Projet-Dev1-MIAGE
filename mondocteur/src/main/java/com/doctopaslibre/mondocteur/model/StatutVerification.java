package com.doctopaslibre.mondocteur.model;

/**
 * État du compte médecin (US.U.NI.2, US.MOD.1), repris du prototype.
 * Stocké en texte dans la colonne utilisateur.statut_verification.
 */
public enum StatutVerification {
    EN_ATTENTE, // Compte créé, pas encore vérifié : invisible des patients.
    VALIDE,     // Diplômes et RPPS vérifiés par un modérateur.
    REFUSE      // Refusé par un modérateur.
}
