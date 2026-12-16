package doctopaslibre.modele;


/**
 * Classe PolitiqueAnnulation (US.M.3).
 * Ce que le médecin impose au patient qui annule un rendez-vous trop tard : un blocage de la réservation en ligne.
 *
 * DÉCISION SANS ACCORD : CETTE CLASSE EST NOUVELLE.
 * AVANT : LA POLITIQUE ÉTAIT UN SIMPLE TEXTE (String) DANS Medecin.
 * LE TEXTE EXISTE TOUJOURS DANS Medecin (IL N'EST PAS SUPPRIMÉ) : CETTE CLASSE S'AJOUTE À CÔTÉ, RIEN NE CASSE.
 * POURQUOI : LA CARTE DEMANDE UN CHOIX (SÉANCE DUE OU BLOCAGE) ET UN DÉLAI PRÉCIS.
 * UN TEXTE NE PERMET PAS DE CALCULER SI L'ANNULATION EST TROP TARDIVE.
 */
public class PolitiqueAnnulation
{
	// DÉCISION D'ÉQUIPE (ASSIA) : BLOCAGE SEUL, PAS DE « SÉANCE DUE ». AVANT : LES CARTES M.3 ET P.S.10 PRÉVOYAIENT LES DEUX CHOIX.
	// POURQUOI : ÉVITER DE FAIRE PAYER UNE SÉANCE NON FAITE (RISQUE JURIDIQUE). LE PATIENT BLOQUÉ DOIT APPELER LE MÉDECIN.
	// SI LE CLIENT REVIENT SUR CE CHOIX, IL SUFFIRA D'AJOUTER UNE CONSTANTE (EX. SEANCE_DUE = 2) ET UN TEXTE DANS toString().
	public static final int BLOCAGE = 1;		// Le patient ne peut plus prendre rendez-vous en ligne avec ce médecin : il doit l'appeler.


	private int type;			// BLOCAGE (seul type pour l'instant).
	private int delaiHeures;	// Délai d'annulation, en heures avant le rendez-vous.


	public PolitiqueAnnulation (int type, int delaiHeures)
		{
		this.type = type;
		this.delaiHeures = delaiHeures;
		}


	/*----- Setter / Getter -----*/
	public int getType () { return this.type; }
	public void setType (int type) { this.type = type; }
	public int getDelaiHeures () { return this.delaiHeures; }
	public void setDelaiHeures (int delaiHeures) { this.delaiHeures = delaiHeures; }

	/*----- La politique s'applique-t-elle ? -----*/
	// DÉCISION SANS ACCORD : ELLE S'APPLIQUE SI L'ANNULATION EST STRICTEMENT PLUS TARDIVE QUE LE DÉLAI (<).
	// AVANT : AUCUNE RÈGLE ÉCRITE. EXEMPLE : DÉLAI 24 H, ANNULATION À 24 H PILE = NON APPLIQUÉE.
	public boolean estAppliquee (int heuresAvantRdv) { return heuresAvantRdv < this.delaiHeures; }

	/*----- Texte affiché au patient avant de réserver (critère de la carte M.3) -----*/
	@Override
	public String toString ()
		{
		return "Blocage de la réservation en ligne si annulation moins de " + this.delaiHeures + " h avant le rendez-vous : il faudra appeler le médecin";
		}

} /*----- Fin de la classe PolitiqueAnnulation -----*/
