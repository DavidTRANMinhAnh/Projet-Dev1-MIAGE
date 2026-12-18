package doctopaslibre.service;

import doctopaslibre.depot.DepotUtilisateurs;
import doctopaslibre.modele.Medecin;
import doctopaslibre.modele.Patient;
import doctopaslibre.securite.OutilsMotDePasse;


/**
 * Service d'inscription (US.U.NI.1 et US.U.NI.2).
 * L'interface graphique (David) appelle d'abord les méthodes de vérification
 * pour afficher les messages d'erreur, puis inscrirePatient / inscrireMedecin.
 */
public class ServiceInscription
{
	/**
	 * Constante.
	 */
	public static final int LONGUEUR_RPPS = 11;


	/**
	 * Propriétés.
	 */
	private final DepotUtilisateurs depot;

	/*----- Compteur pour générer les codes (PAT-1, MED-1...) -----*/
	private int compteur = 0;


	/**
	 * Constructeur.
	 */
	public ServiceInscription (DepotUtilisateurs depot) { this.depot = depot; }


	/**
	 * Méthodes de vérification.
	 */

	/*----- Met l'email en forme : sans espaces et en minuscules -----*/
	public static String normaliserEmail (String email)
		{
		return email == null ? null : email.trim().toLowerCase();
		}

	/*----- Vérification simple du format de l'email -----*/
	public static boolean emailValide (String email)
		{
		if (email == null) return false;

		int arobase = email.indexOf('@');
		return arobase > 0 && email.lastIndexOf('.') > arobase + 1 && !email.endsWith(".");
		}

	/*----- L'email est-il libre ? -----*/
	public boolean emailDisponible (String email)
		{
		return !this.depot.existeEmail(ServiceInscription.normaliserEmail(email));
		}

	/*----- Le numéro RPPS a-t-il le bon format (11 chiffres) ? -----*/
	public static boolean rppsValide (String rpps)
		{
		if (rpps == null || rpps.length() != ServiceInscription.LONGUEUR_RPPS)
			return false;

		for (int i = 0; i < rpps.length(); i++)
			if (!Character.isDigit(rpps.charAt(i)))
				return false;

		return true;
		}

	/*----- Vérifications communes à toutes les inscriptions -----*/
	private boolean inscriptionPossible (String email, String mdp, boolean cguAcceptees)
		{
		return cguAcceptees										// CGU obligatoires (case non pré-cochée côté interface).
			   && ServiceInscription.emailValide(email)
			   && this.emailDisponible(email)
			   && OutilsMotDePasse.estRobuste(mdp);
		}


	/**
	 * Méthodes d'inscription.
	 */

	/*----- Champ texte obligatoire rempli ? -----*/
	private static boolean estRempli (String ch) { return ch != null && !ch.trim().isEmpty(); }

	/*----- US.U.NI.1 : création d'un compte patient. Retourne le patient créé, null si refusé -----*/
	public Patient inscrirePatient (String nom, String prenom, String dateNaissance,
									String adressemail, String mdp, boolean cguAcceptees)
		{
		adressemail = ServiceInscription.normaliserEmail(adressemail);

		if (!this.inscriptionPossible(adressemail, mdp, cguAcceptees)
			|| !estRempli(nom) || !estRempli(prenom) || !estRempli(dateNaissance))
			return null;

		this.compteur++;
		Patient p = new Patient("PAT-" + this.compteur, nom.trim(), prenom.trim(), dateNaissance.trim(),
								adressemail, OutilsMotDePasse.hacher(mdp), cguAcceptees);

		return this.depot.ajouter(p) ? p : null;
		}

	/*----- US.U.NI.2 : création d'un compte médecin, statut EN_ATTENTE. Retourne le médecin créé, null si refusé -----*/
	public Medecin inscrireMedecin (String nom, String prenom, String adressemail, String mdp,
									String numeropps, boolean cguAcceptees)
		{
		adressemail = ServiceInscription.normaliserEmail(adressemail);

		if (!this.inscriptionPossible(adressemail, mdp, cguAcceptees)
			|| !estRempli(nom) || !estRempli(prenom)
			|| !ServiceInscription.rppsValide(numeropps))
			return null;

		this.compteur++;
		Medecin m = new Medecin("MED-" + this.compteur, nom.trim(), prenom.trim(), adressemail,
								OutilsMotDePasse.hacher(mdp), numeropps);

		/*
		 * Le statut est EN_ATTENTE par défaut : le médecin n'est pas visible des patients
		 * tant qu'un modérateur n'a pas vérifié ses diplômes et son RPPS (US.MOD.1).
		 */
		return this.depot.ajouter(m) ? m : null;
		}

} /*----- Fin de la classe ServiceInscription -----*/
