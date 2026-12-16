package doctopaslibre.modele;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;


/**
 * Classe Medecin (diagramme UML).
 * Un médecin est un utilisateur.
 * US : US.U.NI.2 (création), US.TECH.4 (accès limité aux patients suivis).
 * Les méthodes métier sont déclarées comme dans le UML et seront définies plus tard
 * par la personne responsable de chaque US.
 */
public class Medecin extends Utilisateur
{
	/**
	 * Propriétés.
	 */
	private String numeroRPPS;		// Numéro RPPS (11 chiffres).
	private String politique;		// Politique d'annulation (US.M.3), sous forme de texte : NON MODIFIÉ.
	// DÉCISION SANS ACCORD : CHAMP AJOUTÉ À CÔTÉ DU TEXTE. AVANT : IL N'Y AVAIT QUE LE TEXTE "politique".
	// ON GARDE LE TEXTE POUR NE RIEN CASSER CHEZ LES AUTRES (getPolitique() renvoie toujours un String).
	private PolitiqueAnnulation regleAnnulation;		// La règle précise : un blocage avec un délai en heures.

	/*----- Un compte médecin est toujours créé "en attente" -----*/
	private StatutVerification statutVerification = StatutVerification.EN_ATTENTE;
	private String motifRefus;


	/**
	 * Associations.
	 */
	private final List<Document> diplomes = new ArrayList<>();					// "diplôme" 0..*
	private final List<Pratique> pratiques = new ArrayList<>();					// "pratique" (classe d'association avec Specialite)
	private final List<Disponibilite> disponibilites = new ArrayList<>();		// "propose" 0..*
	private final List<Indisponibilite> indisponibilites = new ArrayList<>();	// "déclare" 0..*
	private final List<RendezVous> rendezVous = new ArrayList<>();				// "assure" 0..*
	private final List<Ordonancer> ordonnances = new ArrayList<>();				// "prescrit" 0..*
	private final List<Recomendation> recommandations = new ArrayList<>();		// "émise par" 0..*


	/**
	 * Constructeur.
	 */
	public Medecin (String code, String nom, String prenom, String adressemail, String mdp, String numeroRPPS)
		{
		super(code, nom, prenom, adressemail, mdp, Role.MEDECIN);

		this.numeroRPPS = numeroRPPS;
		}


	/**
	 * Méthodes.
	 */

	/*----- Setter / Getter -----*/
	public String getNumeroRpps () { return this.numeroRPPS; }
	public void setNumeroRpps (String numeroRPPS) { this.numeroRPPS = numeroRPPS; }

	public String getPolitique () { return this.politique; }

	public StatutVerification getStatutVerification () { return this.statutVerification; }
	public void setStatutVerification (StatutVerification statut) { this.statutVerification = statut; }

	public String getMotifRefus () { return this.motifRefus; }
	public void setMotifRefus (String motifRefus) { this.motifRefus = motifRefus; }

	public List<Document> getDiplomes () { return this.diplomes; }
	public List<Pratique> getPratiques () { return this.pratiques; }
	public List<Disponibilite> getDisponibilites () { return this.disponibilites; }
	public List<Indisponibilite> getIndisponibilites () { return this.indisponibilites; }
	public List<RendezVous> getRendezVous () { return this.rendezVous; }
	public List<Ordonancer> getOrdonnances () { return this.ordonnances; }
	public List<Recomendation> getRecommandations () { return this.recommandations; }


	/**
	 * Méthodes ajoutées pour US.U.NI.2 et US.TECH.4.
	 */

	/*----- Visible des patients seulement une fois validé par un modérateur (US.MOD.1) -----*/
	public boolean estValide () { return this.statutVerification == StatutVerification.VALIDE; }

	/*----- Le médecin suit-il ce patient ? (rendez-vous ou ordonnance en commun) -----*/
	public boolean suitPatient (Patient p)
		{
		for (RendezVous r : this.rendezVous)
			if (p.equals(r.getPatient()))
				return true;

		for (Ordonancer o : this.ordonnances)
			if (p.equals(o.getPatient()))
				return true;

		return false;
		}


	/**
	 * Méthodes du UML (à définir plus tard).
	 */

	/*----- US.M.1 -----*/
	public void activerSpecialite (Specialite spe)
		{
		// A définir plus tard (US.M.1, Assia).
		}

	/*----- US.M.1 -----*/
	public void desactiverSpecialite (Specialite spe)
		{
		// A définir plus tard (US.M.1, Assia).
		}

	/*----- US.M.2 -----*/
	public void definirHonoraires (Specialite spe, double honoraire)
		{
		// A définir plus tard (US.M.2, Sylvain).
		}

	/*----- US.M.7 -----*/
	public void souscrirePremium (Specialite spe)
		{
		// A définir plus tard (US.M.7, hors sprint) : abonnement à prix fixe + mention "sponsorisé".
		}

	/*----- US.M.2 -----*/
	public void definirDisponibilites (Specialite spe, Disponibilite dispo)
		{
		// A définir plus tard (US.M.2, Sylvain).
		}

	/*----- US.M.2 -----*/
	public void declarerIndisponibilite (Indisponibilite indispo)
		{
		// A définir plus tard (US.M.2, Sylvain).
		}

	/*----- US.M.3 -----*/
	// US.M.3 : le médecin choisit sa règle (un blocage de la réservation en ligne) et son délai.
	// DÉCISION SANS ACCORD : MÉTHODE AJOUTÉE (MÊME NOM, AUTRE PARAMÈTRE). AVANT : IL N'Y AVAIT QUE LA VERSION (String) CI-DESSOUS, VIDE.
	// LA RÈGLE EST RANGÉE, ET LE TEXTE À AFFICHER AUX PATIENTS EST MIS À JOUR EN MÊME TEMPS ("politique affichée avant réservation").
	public void definirPolitiqueAnnulation (PolitiqueAnnulation regle)
		{
		this.regleAnnulation = regle;
		this.politique = (regle == null) ? null : regle.toString();
		}

	public PolitiqueAnnulation getRegleAnnulation () { return this.regleAnnulation; }


	public void definirPolitiqueAnnulation (String politique)
		{
		// A définir plus tard (US.M.3, Assia).
		}

	/*----- US.M.4 -----*/
	// US.M.4 : le médecin dépose un diplôme (PDF ou image).
	// DÉCISION SANS ACCORD : AVANT : CORPS VIDE ("A définir plus tard"). LA SIGNATURE NE CHANGE PAS.
	// DÉCISION SANS ACCORD : UN FICHIER AU MAUVAIS FORMAT, OU DÉJÀ DÉPOSÉ, EST IGNORÉ EN SILENCE (AUCUN MESSAGE).
	// DÉCISION SANS ACCORD : SI LE MÉDECIN ÉTAIT REFUSÉ, UN NOUVEAU DÉPÔT LE REMET « EN ATTENTE »
	// (SANS ÇA, UN MÉDECIN REFUSÉ NE POURRAIT JAMAIS ÊTRE REVÉRIFIÉ). AVANT : RIEN N'ÉTAIT PRÉVU.
	public void deposerDiplome (Document diplome)
		{
		if (diplome == null || this.diplomes.contains(diplome))
			return;

		if (!Medecin.formatDiplomeAccepte(diplome.getLien()))
			return;

		this.diplomes.add(diplome);

		if (this.statutVerification == StatutVerification.REFUSE)
			{
			this.statutVerification = StatutVerification.EN_ATTENTE;
			this.motifRefus = null;
			}
		}

	// Le fichier est-il un PDF ou une image ? (critère de la carte M.4)
	// static : s'appelle sans créer de médecin. toLowerCase : ".PDF" et ".pdf" sont acceptés pareil.
	// DÉCISION SANS ACCORD : MÉTHODE AJOUTÉE DANS Medecin POUR NE PAS CRÉER DE NOUVELLE CLASSE. AVANT : ELLE N'EXISTAIT PAS.
	private static boolean formatDiplomeAccepte (String lien)
		{
		if (lien == null)
			return false;

		String n = lien.toLowerCase();
		return n.endsWith(".pdf") || n.endsWith(".png") || n.endsWith(".jpg") || n.endsWith(".jpeg");
		}

	/*----- US.M.9 -----*/
	public boolean verifierChampCompetence (Medicament m)
		{
		// A définir plus tard (US.M.9, David) : simple alerte, le médecin garde la décision.
		return true;
		}

	/*----- US.M.8 -----*/
	public Ordonancer prescrire (Patient patient, Medicament m, String posologie)
		{
		// A définir plus tard (US.M.8, Yanhua).
		return null;
		}

	/*----- US.INF.1 / orientation vers un spécialiste -----*/
	public Recomendation emettreRecommandation (RendezVous rdv, Specialite spe, String description)
		{
		// A définir plus tard.
		return null;
		}

	/*----- US.M.10 -----*/
	public List<RendezVous> consulterRdv ()
		{
		// A définir plus tard (US.M.10, Sylvain).
		return new ArrayList<>();
		}

	/*----- US.M.10 -----*/
	public List<Patient> consulterPatients ()
		{
		// A définir plus tard (US.M.10, Sylvain).
		return new ArrayList<>();
		}

	/*----- US.M.11 -----*/
	public double calculerRevenus (Date debut, Date fin)
		{
		// A définir plus tard (US.M.11, hors sprint).
		return 0;
		}

} /*----- Fin de la classe Medecin -----*/
