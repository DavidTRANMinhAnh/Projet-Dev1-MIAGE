package com.doctopaslibre.mondocteur.model;

/**
 * Type de chirurgie dans lequel un médecin est référencé (US.SP.CHIR.1), repris du prototype (Medecin.TypeChirurgie).
 * Un médecin peut en avoir 0, 1 ou 2 (colonne utilisateur.types_chirurgie, ex. "ORTHOPEDIQUE,CARDIAQUE").
 */
public enum TypeChirurgie {
    ORTHOPEDIQUE, // Le médecin est référencé en chirurgie orthopédique.
    CARDIAQUE     // Le médecin est référencé en chirurgie cardiaque.
}
