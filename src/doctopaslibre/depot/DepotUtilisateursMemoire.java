package doctopaslibre.depot;

import doctopaslibre.modele.Utilisateur;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * Stockage des utilisateurs en mémoire.
 * La clé de la HashMap est l'email (unique).
 */
public class DepotUtilisateursMemoire implements DepotUtilisateurs
{
	/**
	 * Propriétés.
	 */
	private final Map<String, Utilisateur> utilisateurs = new HashMap<>();


	/**
	 * Méthodes.
	 */

	@Override
	public boolean ajouter (Utilisateur u)
		{
		if (this.existeEmail(u.getAdressemail()))
			return false;

		this.utilisateurs.put(u.getAdressemail(), u);
		return true;
		}

	@Override
	public Utilisateur trouverParEmail (String email) { return this.utilisateurs.get(email); }

	@Override
	public boolean existeEmail (String email) { return this.utilisateurs.containsKey(email); }

	@Override
	public List<Utilisateur> lister () { return new ArrayList<>(this.utilisateurs.values()); }

	@Override
	public String toString () { return this.utilisateurs.values().toString(); }

} /*----- Fin de la classe DepotUtilisateursMemoire -----*/
