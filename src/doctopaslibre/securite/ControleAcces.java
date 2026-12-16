package doctopaslibre.securite;

import doctopaslibre.modele.Medecin;
import doctopaslibre.modele.Moderateur;
import doctopaslibre.modele.Patient;
import doctopaslibre.modele.Utilisateur;


/**
 * Contrôle des droits d'accès selon le rôle (US.TECH.4).
 * Chaque service appelle ces méthodes AVANT de renvoyer une donnée.
 * Recommandation juridique : un médecin ne voit que les patients qu'il suit,
 * le modérateur ne voit que les diplômes.
 */
public class ControleAcces
{
	/**
	 * Constante.
	 */
	public static final String MESSAGE_ACCES_REFUSE = "Accès refusé : vous n'avez pas les droits pour consulter cette information.";


	/**
	 * Méthodes.
	 */

	/*----- Peut-on consulter le dossier (RDV, ordonnances, documents) de ce patient ? -----*/
	public static boolean peutConsulterDossier (Utilisateur u, Patient patient)
		{
		if (u == null || patient == null)
			return false;

		return switch (u.getRole())
				{
				case PATIENT	-> u.equals(patient);										// Son propre dossier.
				case MEDECIN	-> ((Medecin) u).estValide() && ((Medecin) u).suitPatient(patient);	// Ses patients.
				case MODERATEUR	-> false;													// Jamais les données de santé.
				case LABORATOIRE -> false;													// Les analyses (US.LAB.1), pas le dossier.
				};
		}

	/*----- Peut-on voir les diplômes de ce médecin ? -----*/
	public static boolean peutVoirDiplomes (Utilisateur u, Medecin medecin)
		{
		if (u == null || medecin == null)
			return false;

		return switch (u.getRole())
				{
				case MODERATEUR	-> true;					// Le modérateur vérifie les diplômes.
				case MEDECIN	-> u.equals(medecin);		// Le médecin voit ses propres diplômes.
				case PATIENT, LABORATOIRE -> false;
				};
		}

	/*----- Peut-on valider ou refuser un compte médecin ? -----*/
	public static boolean peutVerifierMedecin (Utilisateur u)
		{
		return u instanceof Moderateur;
		}

} /*----- Fin de la classe ControleAcces -----*/
