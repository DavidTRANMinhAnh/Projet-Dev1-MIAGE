package doctopaslibre.depot;

import doctopaslibre.modele.Utilisateur;
import java.util.List;


/**
 * Interface pour stocker les utilisateurs.
 * Pour l'instant : DepotUtilisateursMemoire (HashMap).
 * Plus tard : une implémentation PostgreSQL (US.TECH.2) sans modifier les services.
 */
public interface DepotUtilisateurs
{
	/*----- Ajoute un utilisateur, retourne false si l'email existe déjà -----*/
	public boolean ajouter (Utilisateur u);

	/*----- Retourne l'utilisateur correspondant à l'email, null sinon -----*/
	public Utilisateur trouverParEmail (String email);

	/*----- L'email est-il déjà utilisé ? -----*/
	public boolean existeEmail (String email);

	/*----- Retourne tous les utilisateurs -----*/
	public List<Utilisateur> lister ();

} /*----- Fin de l'interface DepotUtilisateurs -----*/
