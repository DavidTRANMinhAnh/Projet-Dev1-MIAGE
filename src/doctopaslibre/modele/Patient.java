package doctopaslibre.modele;

import doctopaslibre.securite.ControleAcces;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


/**
 * Classe Patient (diagramme UML).
 * Un patient est un utilisateur.
 * US : US.U.NI.1 (création), US.P.S.1 (santé+), US.P.S.2 / US.P.S.3 (consentements).
 */
public class Patient extends Utilisateur
{
	/**
	 * Propriétés.
	 */
	private String dateNaissance;						// Format JJ/MM/AAAA.
	private final boolean cguAcceptees;					// Acceptation des CGU à l'inscription.
	private Abonnement abonement = Abonnement.SANTE;	// Un compte est créé en santé (gratuit).
	private String mutuelle;


	/**
	 * Associations.
	 */
	private final List<Consentement> consentements = new ArrayList<>();			// Un par usage.
	private final List<RendezVous> rendezVous = new ArrayList<>();					// "prend" 0..*
	private final List<Ordonancer> ordonnances = new ArrayList<>();					// "reçoit" 0..*
	private final List<DisponibilitePatient> disponibilites = new ArrayList<>();	// "indique" 0..*


	/**
	 * Constructeur.
	 */
	public Patient (String code, String nom, String prenom, String dateNaissance,
					String adressemail, String mdp, boolean cguAcceptees)
		{
		super(code, nom, prenom, adressemail, mdp, Role.PATIENT);

		this.dateNaissance = dateNaissance;
		this.cguAcceptees = cguAcceptees;
		}


	/**
	 * Méthodes.
	 */

	/*----- Setter / Getter -----*/
	public String getDateNaissance () { return this.dateNaissance; }
	public void setDateNaissance (String dateNaissance) { this.dateNaissance = dateNaissance; }

	public boolean isCguAcceptees () { return this.cguAcceptees; }
	public Abonnement getAbonement () { return this.abonement; }
	public String getMutuelle () { return this.mutuelle; }

	public List<Consentement> getConsentements () { return this.consentements; }
	public List<RendezVous> getRendezVous () { return this.rendezVous; }
	public List<Ordonancer> getOrdonnances () { return this.ordonnances; }
	public List<DisponibilitePatient> getDisponibilites () { return this.disponibilites; }

	/*----- Retourne le consentement pour un usage, null s'il n'a jamais été donné -----*/
	public Consentement getConsentement (String usage)
		{
		for (Consentement c : this.consentements)
			if (c.getUsage().equals(usage))
				return c;

		return null;
		}

	/*----- Le patient a-t-il accepté cet usage ? (false par défaut : jamais pré-coché) -----*/
	public boolean aConsenti (String usage)
		{
		Consentement c = this.getConsentement(usage);

		return c != null && c.isAccepte();
		}

	/*----- US.P.S.2 : donne son consentement pour un usage (horodaté) -----*/
	public void donnerConsentement (String usage)
		{
		Consentement c = this.getConsentement(usage);

		if (c == null)
			this.consentements.add(new Consentement(usage, true));
		else
			c.changer(true);
		}

	/*----- US.P.S.3 : retire son consentement pour un usage (horodaté) -----*/
	public void retirerConsentement (String usage)
		{
		Consentement c = this.getConsentement(usage);

		if (c != null)
			c.changer(false);
		}

	/*----- US.P.S.1 : passage en santé+ -----*/
	public void passerSantePlus ()
		{
		// A définir plus tard (US.P.S.1) : vérifier le paiement (US.TECH.3) avant de changer l'abonnement.
		}

	/*----- US.P.S+.1 : résiliation de santé+ -----*/
	public void resilierSantePlus ()
		{
		// A définir plus tard (US.P.S+.1, hors sprint).
		}

	/*----- US.P.S+.3 : mutuelle -----*/
	public void renseignerMutuelle (String mutuelle)
		{
		// A définir plus tard (US.P.S+.3, hors sprint) : nécessite aConsenti(USAGE_SECU_MUTUELLE).
		}

	/*----- US.P.S.4 : export des données -----*/
	public Document exporterDonnees ()
		{
		// A définir plus tard (US.P.S.4, hors sprint).
		return null;
		}

	/*----- US.P.S.5 : suppression des données de santé -----*/
	public void supprimerDonneesSante ()
		{
		// A définir plus tard (US.P.S.5, hors sprint).
		}

	/*----- US.P.S.7 : recherche de praticiens -----*/
	public List<Medecin> rechercherPraticien (Specialite spe, Lieu lieu, double rayonKm)
		{
		// A définir plus tard (US.P.S.7, Sylvain).
		return new ArrayList<>();
		}

	/*----- US.P.S.8 : prise de rendez-vous -----*/
	public RendezVous prendreRdv (Medecin medecin, Specialite spe, Calendrier creneau, String motif)
		{
		// A définir plus tard (US.P.S.8, Yanhua).
		return null;
		}

	/*----- US.P.S.10 : annulation -----*/
	public void annulerRdv (RendezVous rdv)
		{
		// A définir plus tard (US.P.S.10, Yanhua).
		}

	/*----- US.P.S.9 : historique -----*/
	// DÉCISION SANS ACCORD : LA LISTE EST TRIÉE DU PLUS RÉCENT AU PLUS ANCIEN (LES À VENIR EN PREMIER). LES RENDEZ-VOUS SANS DATE SONT À LA FIN. AVANT : LISTE VIDE.
	// DÉCISION SANS ACCORD : ON RETOURNE UNE COPIE : MODIFIER LA LISTE REÇUE NE CHANGE PAS L'HISTORIQUE. AVANT : RIEN.
	// Chaque rendez-vous donne date, praticien, motif et statut avec resume().
	public List<RendezVous> consulterHistoriqueRdv ()
		{
		List<RendezVous> historique = new ArrayList<>();

		for (RendezVous r : this.rendezVous)
			if (r != null)
				historique.add(r);

		historique.sort((a, b) -> comparerRecentDabord(a, b));

		return historique;
		}

	/*----- Compare deux rendez-vous : le plus récent d'abord, sans date à la fin -----*/
	private static int comparerRecentDabord (RendezVous a, RendezVous b)
		{
		Date da = (a.getCreneau() == null) ? null : a.getCreneau().getDateR();
		Date db = (b.getCreneau() == null) ? null : b.getCreneau().getDateR();

		if (da == null && db == null)
			return 0;
		if (da == null)
			return 1;
		if (db == null)
			return -1;

		int ordre = db.compareTo(da);

		if (ordre == 0 && a.getCreneau().getHeureD() != null && b.getCreneau().getHeureD() != null)
			ordre = b.getCreneau().getHeureD().compareTo(a.getCreneau().getHeureD());

		return ordre;
		}

	/*----- US.P.S.11 : espace documents -----*/
	// DÉCISION SANS ACCORD : ON RÉUTILISE consulterDocuments() DE HIBA (DOCUMENTS ÉCRITS PAR LE PATIENT + DOCUMENTS PARTAGÉS AVEC LUI). AVANT : RIEN POUR L'ESPACE DOCUMENTS.
	// DÉCISION SANS ACCORD : L'ACCÈS SUIT ControleAcces.peutConsulterDossier : LE PATIENT LUI-MÊME OU UN MÉDECIN VALIDÉ QUI LE SUIT. AVANT : RIEN.
	// DÉCISION SANS ACCORD : AUCUNE VÉRIFICATION DE L'ABONNEMENT : L'ESPACE EST OUVERT À TOUS LES PATIENTS, Y COMPRIS EN COMPTE GRATUIT (SANTE). AVANT : RIEN.
	public List<Document> consulterEspaceDocuments (Utilisateur demandeur)
		{
		if (!ControleAcces.peutConsulterDossier(demandeur, this))
			return new ArrayList<>();

		return this.consulterDocuments();
		}

	/*----- US.P.S.11 : ouvrir ou télécharger un document de l'espace : retourne son lien, ou null si l'accès est refusé ou si le document n'est pas dans l'espace -----*/
	// DÉCISION SANS ACCORD : OUVRIR ET TÉLÉCHARGER UTILISENT LE MÊME LIEN (Document.getLien()) ; C'EST L'INTERFACE QUI CHOISIT D'AFFICHER OU DE TÉLÉCHARGER. AVANT : RIEN.
	public String ouvrirDocument (Utilisateur demandeur, Document doc)
		{
		if (doc == null || !this.consulterEspaceDocuments(demandeur).contains(doc))
			return null;

		return doc.getLien();
		}

	/*----- US.P.S.12 : noter un praticien -----*/
	public void noterPraticien (Medecin medecin, int note)
		{
		// A définir plus tard (US.P.S.12, hors sprint).
		}

	/*----- US.P.S+.6 : disponibilités du patient -----*/
	public void definirDisponibilites (DisponibilitePatient dispo)
		{
		// A définir plus tard (US.P.S+.6, David).
		}

} /*----- Fin de la classe Patient -----*/
