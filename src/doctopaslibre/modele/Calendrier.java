package doctopaslibre.modele;

import java.time.LocalTime;
import java.util.Date;


/**
 * Classe Calendrier (diagramme UML) : le créneau d'un rendez-vous.
 * US.P.S.9 : on a besoin de la date et de l'heure pour l'historique des rendez-vous.
 * DÉCISION SANS ACCORD : ON ÉCRIT SEULEMENT LES 3 PROPRIÉTÉS DU UML (dateR, heureD, duree), SON CONSTRUCTEUR ET LEURS LECTURES.
 * AVANT : CLASSE VIDE. LES MÉTHODES getHeureFin() ET chevauche() RESTENT À ÉCRIRE PAR YANHUA (US.P.S.8).
 * DÉCISION SANS ACCORD : "Time" DU UML DEVIENT LocalTime EN JAVA. AVANT : RIEN.
 */
public class Calendrier
{
	/**
	 * Propriétés.
	 */
	private final Date dateR;			// Jour du rendez-vous.
	private final LocalTime heureD;		// Heure de début.
	private final int duree;			// Durée en minutes.


	/**
	 * Constructeur.
	 */
	public Calendrier (Date dateR, LocalTime heureD, int duree)
		{
		this.dateR = dateR;
		this.heureD = heureD;
		this.duree = duree;
		}


	/**
	 * Lectures.
	 */
	public Date getDateR () { return this.dateR; }
	public LocalTime getHeureD () { return this.heureD; }
	public int getDuree () { return this.duree; }

} /*----- Fin de la classe Calendrier -----*/
