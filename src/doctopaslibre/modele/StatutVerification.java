package doctopaslibre.modele;


/**
 * Enumération StatutVerification : état du compte médecin (US.U.NI.2, US.MOD.1).
 */
public enum StatutVerification
{
	EN_ATTENTE,		// Compte créé, pas encore vérifié : invisible des patients.
	VALIDE,			// Diplômes et RPPS vérifiés par un modérateur.
	REFUSE			// Refusé par un modérateur, avec un motif.

} /*----- Fin de l'énumération StatutVerification -----*/
