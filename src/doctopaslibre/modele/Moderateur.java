package doctopaslibre.modele;

import doctopaslibre.service.ServiceInscription;
import java.util.ArrayList;
import java.util.List;


/**
 * Classe Moderateur (diagramme UML).
 * Employé de DoctoPasLibre : vérifie les médecins et traite les signalements.
 * Il n'a jamais accès aux données de santé (US.TECH.4).
 */
public class Moderateur extends Utilisateur
{
	/**
	 * Constructeur.
	 */
	public Moderateur (String code, String nom, String prenom, String adressemail, String mdp)
		{
		super(code, nom, prenom, adressemail, mdp, Role.MODERATEUR);
		}


	/**
	 * Méthodes du UML. US.MOD.1 est faite ici ; US.MOD.2 et US.MOD.3 restent à définir plus tard.
	 */

	/*----- US.MOD.1 : valider un médecin -----*/
	// DÉCISION SANS ACCORD : TOUTE LA MÉTHODE. AVANT : CORPS VIDE, RENVOYAIT TOUJOURS false.
	// RÈGLES QUE J'AI CHOISIES (LES CARTES NE LES DISENT PAS) :
	//  1. LE MÉDECIN EST VALIDÉ SEULEMENT SI TOUS SES DIPLÔMES SONT VÉRIFIÉS (ON NE PEUT PAS REFUSER UN DIPLÔME SEUL).
	//  2. LE RPPS EST CONTRÔLÉ SEULEMENT SUR SON FORMAT (11 CHIFFRES), PAS DANS UN VRAI ANNUAIRE.
	//  3. ON RÉUTILISE LE STATUT ET LE MOTIF QUI EXISTAIENT DÉJÀ DANS Medecin (PAS DE CLASSE Diplome).
	// Renvoie true seulement si le médecin vient d'être validé.
	public boolean verifierMedecin (Medecin medecin)
		{
		// RPPS invalide : refusé tout de suite, avec un motif.
		if (!ServiceInscription.rppsValide(medecin.getNumeroRpps()))
			{
			this.refuserMedecin(medecin, "Numéro RPPS invalide");
			return false;
			}

		// Aucun diplôme déposé : on ne peut rien décider.
		if (medecin.getDiplomes().isEmpty())
			return false;

		// Un diplôme pas encore vérifié : le médecin reste « en attente ».
		for (Document d : medecin.getDiplomes())
			if (!d.estVerifie())
				return false;

		medecin.setStatutVerification(StatutVerification.VALIDE);
		medecin.setMotifRefus(null);
		return true;
		}

	/*----- US.MOD.1 : refuser un médecin (motif obligatoire) -----*/
	// DÉCISION SANS ACCORD : MÉTHODE AJOUTÉE. AVANT : ELLE N'EXISTAIT PAS (ON POUVAIT VALIDER, PAS REFUSER).
	// DÉCISION SANS ACCORD : UN REFUS SANS MOTIF EST IGNORÉ EN SILENCE (AUCUN MESSAGE).
	public void refuserMedecin (Medecin medecin, String motif)
		{
		if (motif == null || motif.length() == 0)
			return;

		medecin.setStatutVerification(StatutVerification.REFUSE);
		medecin.setMotifRefus(motif);
		}

	/*----- US.MOD.1 : liste des demandes en attente -----*/
	// DÉCISION SANS ACCORD : MÉTHODE AJOUTÉE ICI. AVANT : ELLE N'EXISTAIT PAS.
	// ELLE EST DANS Moderateur (ET PAS DANS UNE CLASSE DE SERVICE) POUR NE PAS CRÉER DE NOUVELLE CLASSE.
	// On donne la liste de tous les utilisateurs (par exemple depot.lister()) : on garde les médecins en attente qui ont déposé un diplôme.
	// Le modérateur reçoit des médecins, jamais des données de patients.
	public List<Medecin> demandesEnAttente (List<Utilisateur> utilisateurs)
		{
		List<Medecin> enAttente = new ArrayList<>();

		for (Utilisateur u : utilisateurs)
			if (u instanceof Medecin m							// "u est un Medecin ?" et, si oui, on l'appelle m.
				&& m.getStatutVerification() == StatutVerification.EN_ATTENTE
				&& !m.getDiplomes().isEmpty())
				enAttente.add(m);

		return enAttente;
		}

	/*----- US.MOD.1 : valider un diplôme -----*/
	// DÉCISION SANS ACCORD : AVANT : CORPS VIDE. MAINTENANT : MARQUE LE DOCUMENT COMME VÉRIFIÉ (valider() existait déjà chez Hiba).
	public void verifierDocument (Document doc)
		{
		doc.valider();
		}

	/*----- US.MOD.2 -----*/
	public void traiterSignalement (String contenu)
		{
		// A définir plus tard (US.MOD.2, hors sprint).
		}

	/*----- US.MOD.3 -----*/
	public void traiterContestation (Medecin medecin, String motif)
		{
		// A définir plus tard (US.MOD.3, hors sprint).
		}

} /*----- Fin de la classe Moderateur -----*/
