package doctopaslibre.modele;

import java.util.ArrayList;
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
	public List<RendezVous> consulterHistoriqueRdv ()
		{
		// A définir plus tard (US.P.S.9, Assia).
		return new ArrayList<>();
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
