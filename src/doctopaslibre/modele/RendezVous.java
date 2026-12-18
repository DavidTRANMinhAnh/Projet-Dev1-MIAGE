package doctopaslibre.modele;


/**
 * CLASSE PROVISOIRE : seulement le patient et le médecin, pour le contrôle d'accès (US.TECH.4).
 * A remplacer par la version complète du diagramme UML, écrite par Yanhua (US.P.S.8).
 */
public class RendezVous
{
	private final Patient patient;
	private final Medecin medecin;

	public RendezVous (Patient patient, Medecin medecin)
		{
		this.patient = patient;
		this.medecin = medecin;
		}

	public Patient getPatient () { return this.patient; }
	public Medecin getMedecin () { return this.medecin; }

} /*----- Fin de la classe RendezVous -----*/
