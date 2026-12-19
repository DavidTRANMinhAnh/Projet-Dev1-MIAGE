package doctopaslibre.modele;


/**
 * Classe Pratique (diagramme UML) : le lien entre un médecin et une spécialité qu'il pratique.
 * US.M.1 : on a besoin de savoir si la spécialité est activée ou désactivée.
 * DÉCISION SANS ACCORD : ON AJOUTE UNE PROPRIÉTÉ "actif" (AU DÉPART : true). AVANT : RIEN DANS LE UML.
 * POURQUOI : DÉSACTIVER NE SUPPRIME PAS LA PRATIQUE, DONC L'HONORAIRE ET LES HORAIRES (US.M.2) NE SONT PAS PERDUS.
 * DÉCISION SANS ACCORD : ON ÉCRIT SEULEMENT medecin, specialite, honoraire, actif. AVANT : CLASSE VIDE.
 * premium, referancer ET LES MÉTHODES DU UML RESTENT À ÉCRIRE PAR SYLVAIN (US.M.2, US.M.7).
 */
public class Pratique
{
	/**
	 * Propriétés.
	 */
	private final Medecin medecin;
	private final Specialite specialite;
	private double honoraire;				// Prix de la consultation (défini par US.M.2).
	private boolean actif = true;			// true : la spécialité apparaît dans les recherches. false : elle n'apparaît plus.


	/**
	 * Constructeur.
	 */
	public Pratique (Medecin medecin, Specialite specialite, double honoraire)
		{
		this.medecin = medecin;
		this.specialite = specialite;
		this.honoraire = honoraire;
		}


	/**
	 * Lectures et changements.
	 */
	public Medecin getMedecin () { return this.medecin; }
	public Specialite getSpecialite () { return this.specialite; }
	public double getHonoraire () { return this.honoraire; }
	public void setHonoraire (double honoraire) { this.honoraire = honoraire; }
	public boolean isActif () { return this.actif; }
	public void setActif (boolean actif) { this.actif = actif; }

} /*----- Fin de la classe Pratique -----*/
