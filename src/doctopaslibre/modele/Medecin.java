package doctopaslibre.modele;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;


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
	private String politique;		// Politique d'annulation (US.M.3), sous forme de texte : affichée aux patients avant la réservation.

	/*----- US.M.3 : la règle d'annulation (type et délai) -----*/
	// DÉCISION SANS ACCORD : TOUT EST AJOUTÉ DIRECTEMENT DANS Medecin (PAS DE NOUVEAU FICHIER NI DE NOUVELLE CLASSE). AVANT : IL N'Y AVAIT QUE LE TEXTE "politique".
	// ON GARDE LE TEXTE POUR NE RIEN CASSER CHEZ LES AUTRES (getPolitique() renvoie toujours un String).
	// DÉCISION SANS ACCORD : LE TYPE EST UN ENUM, COMME StatutVerification CHEZ HIBA. AVANT : RIEN (J'AVAIS D'ABORD UTILISÉ DES NUMÉROS 0, 1, 2).
	public enum TypeAnnulation
		{
		AUCUNE,			// Pas de règle choisie : rien ne se passe quand un patient annule.
		BLOCAGE,		// Le patient qui annule trop tard ne peut plus réserver en ligne avec ce médecin : il doit l'appeler.
		SEANCE_DUE		// Le patient qui annule trop tard reçoit une facture par e-mail (aucun paiement sur la plateforme).
		}

	private TypeAnnulation typeAnnulation = TypeAnnulation.AUCUNE;		// La règle choisie par le médecin (au départ : AUCUNE).
	private int delaiAnnulationHeures;			// Nombre d'heures avant le rendez-vous. Exemple : 24 = la règle s'applique si le patient annule à moins de 24 h.

	/*----- US.SP.CHIR.1 : le type de chirurgie -----*/
	// DÉCISION SANS ACCORD : ON SUIT LA MÉTHODE DE US.M.3 : UN ENUM ÉCRIT DANS Medecin, PAS DE NOUVELLE CLASSE. AVANT : RIEN.
	// DÉCISION SANS ACCORD : LES TYPES SONT UN CHOIX DANS Medecin ET NON DES CLASSES COMME ChirurgienCardiaque DE LA BRANCHE DE SYLVAIN. AVANT : RIEN DANS LE UML DE L'ÉQUIPE.
	public enum TypeChirurgie
		{
		ORTHOPEDIQUE,	// Le médecin est référencé en chirurgie orthopédique.
		CARDIAQUE		// Le médecin est référencé en chirurgie cardiaque.
		}

	// "ou les deux" : on garde un ensemble, donc 0, 1 ou 2 types. Vide = le médecin n'est pas référencé comme chirurgien.
	private final Set<TypeChirurgie> typesChirurgie = EnumSet.noneOf(TypeChirurgie.class);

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

	/*----- US.M.1 : activer / désactiver ses spécialités -----*/
	// DÉCISION SANS ACCORD : UNE SPÉCIALITÉ ACTIVÉE EST UNE Pratique AVEC actif = true. DÉSACTIVER MET actif = false ET GARDE LA Pratique. AVANT : MÉTHODES VIDES.
	// DÉCISION SANS ACCORD : SEULES LES SPÉCIALITÉS DE LA PHASE 1 SONT ACCEPTÉES (Specialite.phase1()). AVANT : RIEN.
	// DÉCISION SANS ACCORD : À L'ACTIVATION, L'HONORAIRE VAUT 0 TANT QUE LE MÉDECIN NE L'A PAS DÉFINI (US.M.2, SYLVAIN). AVANT : RIEN.
	public void activerSpecialite (Specialite spe)
		{
		if (!Specialite.estPhase1(spe))
			return;

		Pratique p = this.trouverPratique(spe);

		if (p == null)
			this.pratiques.add(new Pratique(this, spe, 0));
		else
			p.setActif(true);
		}

	/*----- US.M.1 : la spécialité n'apparaît plus dans les recherches (la pratique est gardée) -----*/
	public void desactiverSpecialite (Specialite spe)
		{
		Pratique p = this.trouverPratique(spe);

		if (p != null)
			p.setActif(false);
		}

	/*----- La spécialité est-elle activée ? -----*/
	public boolean estActive (Specialite spe)
		{
		Pratique p = this.trouverPratique(spe);

		return p != null && p.isActif();
		}

	/*----- Les spécialités activées (dans l'ordre où elles ont été activées) -----*/
	public List<Specialite> getSpecialitesActives ()
		{
		List<Specialite> liste = new ArrayList<>();

		for (Pratique p : this.pratiques)
			if (p.isActif())
				liste.add(p.getSpecialite());

		return liste;
		}

	/*----- Retourne la pratique de cette spécialité, null si le médecin ne l'a jamais activée -----*/
	private Pratique trouverPratique (Specialite spe)
		{
		if (spe == null)
			return null;

		for (Pratique p : this.pratiques)
			if (p.getSpecialite().equals(spe))
				return p;

		return null;
		}

	/*----- Filtre pour la recherche (US.P.S.7) : ne garde que les médecins qui ont cette spécialité ACTIVÉE. spe null : aucun résultat -----*/
	// DÉCISION SANS ACCORD : CE FILTRE NE REGARDE PAS SI LE MÉDECIN EST VALIDÉ PAR UN MODÉRATEUR (estValide()) : C'EST À LA RECHERCHE DE SYLVAIN DE COMBINER LES DEUX FILTRES. AVANT : RIEN.
	public static List<Medecin> filtrerParSpecialite (List<Medecin> medecins, Specialite spe)
		{
		List<Medecin> resultat = new ArrayList<>();

		if (medecins == null || spe == null)
			return resultat;

		for (Medecin m : medecins)
			if (m != null && m.estActive(spe))
				resultat.add(m);

		return resultat;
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

	/*----- US.M.3 : politique d'annulation -----*/
	// Version du UML de l'équipe : laissée telle quelle (vide). On utilise la version ci-dessous, avec un type et un délai.
	public void definirPolitiqueAnnulation (String politique)
		{
		// A définir plus tard (US.M.3, Assia).
		}

	// Le médecin choisit sa règle (TypeAnnulation.BLOCAGE ou TypeAnnulation.SEANCE_DUE) et son délai d'annulation.
	// DÉCISION SANS ACCORD : MÉTHODE AJOUTÉE (MÊME NOM, AUTRES PARAMÈTRES). AVANT : IL N'Y AVAIT QUE LA VERSION (String) CI-DESSOUS, VIDE.
	// DÉCISION SANS ACCORD : UN TYPE VIDE (null), AUCUNE OU UN DÉLAI NÉGATIF EST IGNORÉ EN SILENCE (LA RÈGLE PRÉCÉDENTE RESTE). AVANT : RIEN.
	// LE TEXTE À AFFICHER AUX PATIENTS EST MIS À JOUR EN MÊME TEMPS ("politique affichée avant réservation").
	public void definirPolitiqueAnnulation (TypeAnnulation type, int delaiHeures)
		{
		if (type == null || type == TypeAnnulation.AUCUNE || delaiHeures < 0)
			return;

		this.typeAnnulation = type;
		this.delaiAnnulationHeures = delaiHeures;

		if (type == TypeAnnulation.BLOCAGE)
			this.politique = "Blocage de la réservation en ligne si annulation moins de " + delaiHeures + " h avant le rendez-vous : il faudra appeler le médecin";
		else
			this.politique = "Séance due si annulation moins de " + delaiHeures + " h avant le rendez-vous : une facture sera envoyée par e-mail (aucun paiement sur la plateforme)";
		}

	public TypeAnnulation getTypeAnnulation () { return this.typeAnnulation; }
	public int getDelaiAnnulationHeures () { return this.delaiAnnulationHeures; }

	// La règle s'applique-t-elle à une annulation faite "heuresAvantRdv" heures avant le rendez-vous ?
	// DÉCISION SANS ACCORD : ELLE S'APPLIQUE SI L'ANNULATION EST STRICTEMENT PLUS TARDIVE QUE LE DÉLAI (<). AVANT : AUCUNE RÈGLE ÉCRITE.
	// EXEMPLE : DÉLAI 24 H, ANNULATION À 24 H PILE = NON APPLIQUÉE. SANS RÈGLE DÉFINIE : JAMAIS APPLIQUÉE.
	public boolean politiqueEstAppliquee (int heuresAvantRdv)
		{
		return this.typeAnnulation != TypeAnnulation.AUCUNE && heuresAvantRdv < this.delaiAnnulationHeures;
		}

	// Séance due : prépare le courrier (e-mail) qui déclenche l'envoi de la facture au patient.
	// DÉCISION SANS ACCORD : MÉTHODE AJOUTÉE. ELLE RENVOIE LE TEXTE DU COURRIER, ELLE N'ENVOIE RIEN ELLE-MÊME
	// (IL N'Y A PAS DE SERVICE D'E-MAIL DANS LE PROJET) : C'EST À LA TÂCHE QUI ANNULE (US.P.S.10) DE L'ENVOYER. AVANT : RIEN.
	// Renvoie null si la règle est un blocage, si elle ne s'applique pas ou s'il n'y a pas de patient.
	public String courrierFactureSeanceDue (Patient patient, int heuresAvantRdv)
		{
		if (patient == null || this.typeAnnulation != TypeAnnulation.SEANCE_DUE || !this.politiqueEstAppliquee(heuresAvantRdv))
			return null;

		return "À : " + patient.getAdressemail() + "\n"
			+ "Objet : Facture pour une séance annulée tardivement\n"
			+ "Bonjour " + patient.getPrenom() + " " + patient.getNom() + ",\n"
			+ "Vous avez annulé votre rendez-vous avec le Dr " + this.getNom() + " moins de " + this.delaiAnnulationHeures + " h avant l'heure prévue.\n"
			+ "Selon la politique d'annulation de ce médecin, la séance est due : une facture est jointe à ce courrier.\n"
			+ "Le paiement se fait en dehors de la plateforme.";
		}

	/*----- US.SP.CHIR.1 : type de chirurgie -----*/
	// DÉCISION SANS ACCORD : ON NE VÉRIFIE PAS QUE LA SPÉCIALITÉ "CHIRURGIEN" EST ACTIVÉE, CAR Specialite EST ENCORE VIDE (US.M.1 / US.M.2). AVANT : RIEN.

	/*----- Le médecin choisit son ou ses types (aucun, un ou les deux). Remplace le choix précédent. Les null sont ignorés. -----*/
	public void definirTypesChirurgie (TypeChirurgie... types)
		{
		this.typesChirurgie.clear();

		if (types == null)
			return;

		for (TypeChirurgie t : types)
			if (t != null)
				this.typesChirurgie.add(t);
		}

	/*----- Retourne les types choisis (copie en lecture seule) -----*/
	public Set<TypeChirurgie> getTypesChirurgie ()
		{
		Set<TypeChirurgie> copie = EnumSet.noneOf(TypeChirurgie.class);
		copie.addAll(this.typesChirurgie);

		return Collections.unmodifiableSet(copie);
		}

	/*----- Le médecin est-il référencé dans ce type de chirurgie ? -----*/
	public boolean estReferenceEn (TypeChirurgie type)
		{
		return type != null && this.typesChirurgie.contains(type);
		}

	/*----- Filtre pour la recherche (US.P.S.7) : ne garde que les médecins référencés dans ce type. type null : aucun résultat -----*/
	// DÉCISION SANS ACCORD : CE FILTRE EST UNE MÉTHODE static DE Medecin, QUE LA RECHERCHE DE SYLVAIN (rechercherPraticien) POURRA APPELER. AVANT : RIEN.
	public static List<Medecin> filtrerParTypeChirurgie (List<Medecin> medecins, TypeChirurgie type)
		{
		List<Medecin> resultat = new ArrayList<>();

		if (medecins == null || type == null)
			return resultat;

		for (Medecin m : medecins)
			if (m != null && m.estReferenceEn(type))
				resultat.add(m);

		return resultat;
		}

	/*----- US.M.4 : dépôt des diplômes -----*/
	// Le médecin dépose un diplôme (PDF ou image).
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
