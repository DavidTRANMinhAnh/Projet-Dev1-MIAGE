package doctopaslibre.modele;


/**
 * Classe Laboratoire.
 * Laboratoire d'analyses qui dépose les résultats (hors sprint).
 * nom et prenom sont ceux de la personne responsable du compte.
 */
public class Laboratoire extends Utilisateur
{
	/**
	 * Propriétés.
	 */
	private String raisonSociale;


	/**
	 * Constructeur.
	 */
	public Laboratoire (String code, String raisonSociale, String nom, String prenom, String adressemail, String mdp)
		{
		super(code, nom, prenom, adressemail, mdp, Role.LABORATOIRE);

		this.raisonSociale = raisonSociale;
		}


	/**
	 * Méthodes.
	 */

	/*----- Setter / Getter -----*/
	public String getRaisonSociale () { return this.raisonSociale; }
	public void setRaisonSociale (String raisonSociale) { this.raisonSociale = raisonSociale; }

	/*----- US.LAB.1 -----*/
	public void deposerResultats (Document resultats, Patient patient, Medecin prescripteur)
		{
		// A définir plus tard (US.LAB.1, hors sprint).
		}

} /*----- Fin de la classe Laboratoire -----*/
