package doctopaslibre.modele;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


/**
 * Classe Specialite (diagramme UML).
 * US.M.1 : on a besoin des spécialités de la phase 1 pour que le médecin les active ou les désactive.
 * DÉCISION SANS ACCORD : ON ÉCRIT SEULEMENT CE QUE US.M.1 UTILISE (code, nom, capaciteMax, constructeur, lectures, liste de la phase 1).
 * AVANT : CLASSE VIDE. peutPrescrire() ET autoriserMedicament() DU UML RESTENT À ÉCRIRE PAR SYLVAIN (US.TECH.1).
 */
public class Specialite
{
	/**
	 * Propriétés.
	 */
	private final String code;			// Identifiant.
	private final String nom;			// Nom affiché.
	private final int capaciteMax;		// Nombre de rendez-vous en même temps sur un créneau.


	/**
	 * Les spécialités de la phase 1 : les mêmes que Specialitename dans la branche de Sylvain.
	 * DÉCISION SANS ACCORD : capaciteMax VAUT 1 PARTOUT. SYLVAIN LE CHANGERA POUR LE KINÉSITHÉRAPEUTE (US.SP.KINE.1). AVANT : RIEN.
	 */
	public static final Specialite CARDIOLOGUE = new Specialite("CARDIOLOGUE", "Cardiologue", 1);
	public static final Specialite CHIRURGIEN_CARDIAQUE = new Specialite("CHIRURGIEN_CARDIAQUE", "Chirurgien cardiaque", 1);
	public static final Specialite CHIRURGIEN_ORTHOPEDIQUE = new Specialite("CHIRURGIEN_ORTHOPEDIQUE", "Chirurgien orthopédique", 1);
	public static final Specialite DERMATOLOGUE = new Specialite("DERMATOLOGUE", "Dermatologue", 1);
	public static final Specialite KINESITHERAPEUTE = new Specialite("KINESITHERAPEUTE", "Kinésithérapeute", 1);


	/**
	 * Constructeur.
	 */
	public Specialite (String code, String nom, int capaciteMax)
		{
		this.code = code;
		this.nom = nom;
		this.capaciteMax = capaciteMax;
		}


	/**
	 * Lectures.
	 */
	public String getCode () { return this.code; }
	public String getNom () { return this.nom; }
	public int getCapaciteMax () { return this.capaciteMax; }


	/*----- US.M.1 : la liste des spécialités de la phase 1 (le médecin choisit parmi elles) -----*/
	public static List<Specialite> phase1 ()
		{
		List<Specialite> liste = new ArrayList<>();
		liste.add(CARDIOLOGUE);
		liste.add(CHIRURGIEN_CARDIAQUE);
		liste.add(CHIRURGIEN_ORTHOPEDIQUE);
		liste.add(DERMATOLOGUE);
		liste.add(KINESITHERAPEUTE);

		return liste;
		}

	/*----- Cette spécialité fait-elle partie de la phase 1 ? (comparaison par le code) -----*/
	public static boolean estPhase1 (Specialite spe)
		{
		return spe != null && phase1().contains(spe);
		}

	@Override
	public String toString () { return this.nom; }

	@Override
	public boolean equals (Object obj)
		{
		return obj instanceof Specialite s
			   && Objects.equals(this.code, s.code);
		}

	@Override
	public int hashCode ()
		{
		return Objects.hashCode(this.code);
		}

} /*----- Fin de la classe Specialite -----*/
