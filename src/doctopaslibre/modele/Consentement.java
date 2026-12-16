package doctopaslibre.modele;

import java.util.Date;


/**
 * Classe Consentement (US.P.S.2 et US.P.S.3).
 * Recommandation juridique : un consentement par usage, jamais coché par défaut,
 * horodaté, et retirable aussi facilement qu'il a été donné.
 */
public class Consentement
{
	/**
	 * Constantes : les usages possibles.
	 */
	public static final String USAGE_DONNEES_SANTE	= "DONNEES_SANTE";
	public static final String USAGE_SECU_MUTUELLE	= "SECU_MUTUELLE";
	public static final String USAGE_LOCALISATION	= "LOCALISATION";


	/**
	 * Propriétés.
	 */
	private final String usage;
	private boolean accepte;
	private Date date;			// Date du dernier changement (acceptation ou retrait).


	/**
	 * Constructeur.
	 */
	public Consentement (String usage, boolean accepte)
		{
		this.usage = usage;
		this.accepte = accepte;
		this.date = new Date();
		}


	/**
	 * Méthodes.
	 */

	/*----- Getter -----*/
	public String getUsage () { return this.usage; }
	public boolean isAccepte () { return this.accepte; }
	public Date getDate () { return this.date; }

	/*----- Accepte ou retire le consentement, en mettant à jour la date -----*/
	public void changer (boolean accepte)
		{
		this.accepte = accepte;
		this.date = new Date();
		}

	@Override
	public String toString ()
		{
		return "Consentement{" + "usage=" + usage + ", accepte=" + accepte + ", date=" + date + '}';
		}

} /*----- Fin de la classe Consentement -----*/
