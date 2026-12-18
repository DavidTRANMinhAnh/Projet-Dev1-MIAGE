package doctopaslibre.securite;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;


/**
 * Outils pour les mots de passe.
 * Recommandation juridique : mots de passe robustes et jamais stockés en clair.
 *  1. estRobuste : vérifie le mot de passe avec une expression régulière.
 *  2. hacher     : transforme le mot de passe en empreinte SHA-256 (seule l'empreinte est stockée).
 */
public class OutilsMotDePasse
{
	/**
	 * Constantes.
	 */
	public static final int LONGUEUR_MIN = 12;

	/*
	 * Expression régulière : chaque (?=.*...) vérifie qu'un type de caractère est présent.
	 *   (?=.*[a-z])          au moins une minuscule
	 *   (?=.*[A-Z])          au moins une majuscule
	 *   (?=.*[0-9])          au moins un chiffre
	 *   (?=.*[^a-zA-Z0-9])   au moins un caractère spécial (tout ce qui n'est ni lettre ni chiffre)
	 *   .{12,}               au moins 12 caractères au total
	 */
	private static final String REGEX_MOT_DE_PASSE = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^a-zA-Z0-9]).{12,}$";

	public static final String MESSAGE_MOT_DE_PASSE =
		"Le mot de passe doit contenir au moins 12 caractères, dont une majuscule, une minuscule, un chiffre et un caractère spécial.";


	/**
	 * Méthodes.
	 */

	/*----- Vérifie la robustesse du mot de passe -----*/
	public static boolean estRobuste (String mdp)
		{
		return mdp != null && mdp.matches(OutilsMotDePasse.REGEX_MOT_DE_PASSE);
		}

	/*----- Calcule l'empreinte SHA-256 du mot de passe (chaîne hexadécimale de 64 caractères) -----*/
	public static String hacher (String mdp)
		{
		try
			{
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] empreinte = md.digest(mdp.getBytes(StandardCharsets.UTF_8));

			String hexa = "";
			for (int i = 0; i < empreinte.length; i++)
				hexa += String.format("%02x", empreinte[i]);

			return hexa;
			}
		catch (NoSuchAlgorithmException e) { return null; }	// SHA-256 est toujours disponible en Java.
		}

	/*----- Vérifie un mot de passe saisi : on hache la saisie et on compare avec l'empreinte stockée -----*/
	public static boolean verifier (String mdpSaisi, String empreinteStockee)
		{
		return mdpSaisi != null && OutilsMotDePasse.hacher(mdpSaisi).equals(empreinteStockee);
		}

} /*----- Fin de la classe OutilsMotDePasse -----*/
