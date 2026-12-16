package doctopaslibre.modele;

import doctopaslibre.securite.OutilsMotDePasse;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


/**
 * Classe abstraite Utilisateur (diagramme UML).
 * US : US.TECH.4 (rôle), US.U.NI.1 / US.U.NI.2 (création de compte), US.U.NI.3 (connexion).
 */
public abstract class Utilisateur
{
	/**
	 * Propriétés (protected = # dans le UML).
	 */
	protected String code;					// {id}
	protected String nom;
	protected String prenom;
	protected String adressemail;

	/*----- Contient l'EMPREINTE SHA-256 du mot de passe, jamais le mot de passe en clair -----*/
	protected String mdp;

	protected Role role;

	/*
	 * Token (référence) fourni par le prestataire de paiement : le site ne stocke jamais
	 * les vraies coordonnées bancaires, qui restent chez le prestataire (recommandation juridique).
	 */
	protected String coordonnees_banque;

	/*----- Numéro de sécurité sociale : à chiffrer dans la base (US.TECH.6) -----*/
	protected String numerocq;


	/**
	 * Associations.
	 */

	/*----- Documents écrits par l'utilisateur (association "écrit" 0..*) -----*/
	protected final List<Document> documentsEcrits = new ArrayList<>();

	/*----- Documents partagés avec l'utilisateur (association "partage" 0..*) -----*/
	protected final List<Document> documentsPartages = new ArrayList<>();


	/**
	 * Constructeur.
	 * mdp = empreinte du mot de passe (calculée avec OutilsMotDePasse.hacher).
	 */
	public Utilisateur (String code, String nom, String prenom, String adressemail, String mdp, Role role)
		{
		this.code = code;
		this.nom = nom;
		this.prenom = prenom;
		this.adressemail = adressemail;
		this.mdp = mdp;
		this.role = role;
		}


	/**
	 * Méthodes.
	 */

	/*----- Setter / Getter -----*/
	public String getCode () { return this.code; }

	public String getNom () { return this.nom; }
	public void setNom (String nom) { this.nom = nom; }

	public String getPrenom () { return this.prenom; }
	public void setPrenom (String prenom) { this.prenom = prenom; }

	public String getAdressemail () { return this.adressemail; }
	public String getMdp () { return this.mdp; }
	public Role getRole () { return this.role; }

	public String getCoordonnees_banque () { return this.coordonnees_banque; }
	public String getNumerocq () { return this.numerocq; }
	public void setNumerocq (String numerocq) { this.numerocq = numerocq; }

	/*----- US.U.NI.3 : vérifie l'email et le mot de passe saisis -----*/
	public boolean seConnecter (String adressemail, String mdp)
		{
		return adressemail != null
			   && this.adressemail.equals(adressemail.trim().toLowerCase())
			   && OutilsMotDePasse.verifier(mdp, this.mdp);
		}

	/*----- US.U.I.1 : déconnexion -----*/
	public void seDeconnecter ()
		{
		// A définir plus tard (US.U.I.1) : la session est gérée avec l'interface (David).
		}

	/*----- US.U.NI.4 : mot de passe oublié -----*/
	public void reinitialiserMotDePasse ()
		{
		// A définir plus tard (US.U.NI.4, hors sprint).
		}

	/*----- US.U.I.2 : modification du compte -----*/
	public void modifierCompte (String adressemail, String mdp)
		{
		// A définir plus tard (US.U.I.2) : vérifier que le nouvel email est libre (dépôt)
		// et que le mot de passe respecte OutilsMotDePasse.estRobuste avant de hacher.
		}

	/*----- US.U.I.3 : double authentification -----*/
	public void activerDoubleAuthentification ()
		{
		// A définir plus tard (US.U.I.3, hors sprint).
		}

	/*----- US.P.S+.2 / US.M.5 : coordonnées bancaires -----*/
	public void renseignerCoordonneesBancaires (String coordonnees)
		{
		// A définir plus tard (US.TECH.3) : le prestataire de paiement reçoit les coordonnées
		// et renvoie un token ; seul ce token est enregistré dans coordonnees_banque.
		}

	/*----- Ajoute un document écrit par l'utilisateur -----*/
	public void ecrireDocument (Document doc)
		{
		if (doc != null && !this.documentsEcrits.contains(doc))
			this.documentsEcrits.add(doc);
		}

	/*----- Partage un document avec un autre utilisateur -----*/
	public void partagerDocument (Document doc, Utilisateur destinataire)
		{
		// Le contrôle des droits (ControleAcces) se fait dans le service, avant l'appel.
		if (doc != null && destinataire != null && !destinataire.documentsPartages.contains(doc))
			destinataire.documentsPartages.add(doc);
		}

	/*----- Retourne les documents écrits et partagés -----*/
	public List<Document> consulterDocuments ()
		{
		List<Document> docs = new ArrayList<>(this.documentsEcrits);
		for (Document d : this.documentsPartages)
			if (!docs.contains(d))
				docs.add(d);

		return docs;
		}


	/**
	 * Méthodes redéfinies.
	 */

	/*----- Le mot de passe n'apparaît jamais dans toString -----*/
	@Override
	public String toString ()
		{
		return this.role + "{" + "code=" + code + ", nom=" + nom + ", prenom=" + prenom + ", adressemail=" + adressemail + '}';
		}

	@Override
	public boolean equals (Object obj)
		{
		return obj instanceof Utilisateur u
			   && Objects.equals(this.code, u.code);
		}

	@Override
	public int hashCode ()
		{
		int hash = 7;
		hash = 97 * hash + Objects.hashCode(this.code);
		return hash;
		}

} /*----- Fin de la classe Utilisateur -----*/
