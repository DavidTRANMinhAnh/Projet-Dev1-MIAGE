package doctopaslibre.modele;

import java.util.Date;
import java.util.Objects;


/**
 * Classe Document (diagramme UML).
 * utilisée pour les diplômes et l'espace documents
 */
public class Document
{
	/**
	 * Propriétés.
	 */
	private final String id;			
	private String nom;
	private String lien;
	private boolean verifier = false;	// Vérifié par un modérateur (pour un diplome).
	private final Date dateCreation;


	/**
	 * Constructeur.
	 */
	public Document (String id, String nom, String lien)
		{
		this.id = id;
		this.nom = nom;
		this.lien = lien;
		this.dateCreation = new Date();
		}


	/**
	 * Méthodes.
	 */

	/*----- Setter / Getter -----*/
	public String getId () { return this.id; }
	public String getNom () { return this.nom; }
	public void setNom (String nom) { this.nom = nom; }
	public String getLien () { return this.lien; }
	public void setLien (String lien) { this.lien = lien; }
	public Date getDateCreation () { return this.dateCreation; }

	/*----- Le document est validé (par un modérateur pour un diplôme) -----*/
	public void valider () { this.verifier = true; }

	/*----- Le document a-t-il été vérifié ? -----*/
	public boolean estVerifie () { return this.verifier; }

	@Override
	public String toString () { return "Document{" + "id=" + id + ", nom=" + nom + '}'; }

	@Override
	public boolean equals (Object obj)
		{
		return obj instanceof Document d
			   && Objects.equals(this.id, d.id);
		}

	@Override
	public int hashCode ()
		{
		int hash = 7;
		hash = 97 * hash + Objects.hashCode(this.id);
		return hash;
		}

} /*----- Fin de la classe Document -----*/
