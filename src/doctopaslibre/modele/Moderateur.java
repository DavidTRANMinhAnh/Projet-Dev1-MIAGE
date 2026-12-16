package doctopaslibre.modele;


/**
 * Classe Moderateur (diagramme UML).
 * Employé de DoctoPasLibre : vérifie les médecins et traite les signalements.
 * Il n'a jamais accès aux données de santé (US.TECH.4).
 */
public class Moderateur extends Utilisateur
{
	/**
	 * Constructeur.
	 */
	public Moderateur (String code, String nom, String prenom, String adressemail, String mdp)
		{
		super(code, nom, prenom, adressemail, mdp, Role.MODERATEUR);
		}


	/**
	 * Méthodes du UML (à définir plus tard).
	 */

	/*----- US.MOD.1 -----*/
	public boolean verifierMedecin (Medecin medecin)
		{
		// A définir plus tard (US.MOD.1, Assia) : diplômes + inscription au RPPS,
		// puis medecin.setStatutVerification(VALIDE ou REFUSE + motif).
		return false;
		}

	/*----- US.MOD.1 -----*/
	public void verifierDocument (Document doc)
		{
		// A définir plus tard (US.MOD.1, Assia).
		}

	/*----- US.MOD.2 -----*/
	public void traiterSignalement (String contenu)
		{
		// A définir plus tard (US.MOD.2, hors sprint).
		}

	/*----- US.MOD.3 -----*/
	public void traiterContestation (Medecin medecin, String motif)
		{
		// A définir plus tard (US.MOD.3, hors sprint).
		}

} /*----- Fin de la classe Moderateur -----*/
