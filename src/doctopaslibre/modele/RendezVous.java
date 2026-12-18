package doctopaslibre.modele;

import java.text.SimpleDateFormat;


/**
 * CLASSE PROVISOIRE : le patient et le médecin pour le contrôle d'accès (US.TECH.4),
 * plus ce qu'il faut pour l'historique des rendez-vous (US.P.S.9).
 * A remplacer par la version complète du diagramme UML, écrite par Yanhua (US.P.S.8).
 */
public class RendezVous
{
	/*----- US.P.S.9 : le statut d'un rendez-vous -----*/
	// DÉCISION SANS ACCORD : LE STATUT EST UN ENUM ÉCRIT DANS RendezVous (PAS DE NOUVELLE CLASSE). AVANT : RIEN.
	// DÉCISION SANS ACCORD : CES 5 VALEURS SONT À CONFIRMER AVEC YANHUA (US.P.S.10, ANNULATION). AVANT : RIEN.
	public enum StatutRdv
		{
		A_VENIR,			// Le rendez-vous n'a pas encore eu lieu (valeur de départ).
		TERMINE,			// Le rendez-vous a eu lieu.
		ANNULE_PAR_PATIENT,	// Le patient a annulé.
		ANNULE_PAR_MEDECIN,	// Le médecin a annulé.
		MANQUE				// Le patient ne s'est pas présenté.
		}

	private final Patient patient;
	private final Medecin medecin;

	// DÉCISION SANS ACCORD : ON AJOUTE creneau, motif ET statut. AVANT : SEULEMENT patient ET medecin.
	private Calendrier creneau;							// Date et heure (vide pour un rendez-vous créé avec l'ancien constructeur).
	private String motif;								// Motif de la consultation.
	private StatutRdv statut = StatutRdv.A_VENIR;		// Au départ : à venir.

	public RendezVous (Patient patient, Medecin medecin)
		{
		this.patient = patient;
		this.medecin = medecin;
		}

	/*----- US.P.S.9 : constructeur avec date et motif (l'ancien constructeur reste, pour ne rien casser) -----*/
	public RendezVous (Patient patient, Medecin medecin, Calendrier creneau, String motif)
		{
		this(patient, medecin);
		this.creneau = creneau;
		this.motif = motif;
		}

	public Patient getPatient () { return this.patient; }
	public Medecin getMedecin () { return this.medecin; }
	public Calendrier getCreneau () { return this.creneau; }
	public String getMotif () { return this.motif; }
	public StatutRdv getStatut () { return this.statut; }

	/*----- Change le statut (null ignoré). Appelé plus tard par l'annulation (US.P.S.10) -----*/
	public void setStatut (StatutRdv statut)
		{
		if (statut != null)
			this.statut = statut;
		}


	/*----- US.P.S.9 : une ligne de l'historique : date, praticien, motif et statut -----*/
	public String resume ()
		{
		String date = "date inconnue";

		if (this.creneau != null && this.creneau.getDateR() != null)
			{
			date = new SimpleDateFormat("dd/MM/yyyy").format(this.creneau.getDateR());

			if (this.creneau.getHeureD() != null)
				date += " " + this.creneau.getHeureD();
			}

		String praticien = (this.medecin == null) ? "praticien inconnu" : "Dr " + this.medecin.getPrenom() + " " + this.medecin.getNom();
		String motifTexte = (this.motif == null || this.motif.isBlank()) ? "motif non précisé" : this.motif;

		return date + " | " + praticien + " | " + motifTexte + " | " + this.libelleStatut();
		}

	/*----- Le statut en français, pour l'affichage -----*/
	public String libelleStatut ()
		{
		switch (this.statut)
			{
			case TERMINE:				return "terminé";
			case ANNULE_PAR_PATIENT:	return "annulé par le patient";
			case ANNULE_PAR_MEDECIN:	return "annulé par le médecin";
			case MANQUE:				return "manqué";
			default:					return "à venir";
			}
		}

} /*----- Fin de la classe RendezVous -----*/
