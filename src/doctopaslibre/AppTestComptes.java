package doctopaslibre;

import doctopaslibre.depot.DepotUtilisateurs;
import doctopaslibre.depot.DepotUtilisateursMemoire;
import doctopaslibre.modele.Abonnement;
import doctopaslibre.modele.Consentement;
import doctopaslibre.modele.Laboratoire;
import doctopaslibre.modele.Medecin;
import doctopaslibre.modele.Moderateur;
import doctopaslibre.modele.Patient;
import doctopaslibre.modele.RendezVous;
import doctopaslibre.modele.Role;
import doctopaslibre.modele.StatutVerification;
import doctopaslibre.securite.ControleAcces;
import doctopaslibre.securite.OutilsMotDePasse;
import doctopaslibre.service.ServiceInscription;


/**
 * Programme pour tester US.TECH.4, US.U.NI.1 et US.U.NI.2 (scénarios de test des fiches).
 */
public class AppTestComptes
{
	/*----- Affiche le résultat d'un test -----*/
	private static void verifier (String test, boolean resultat)
		{
		System.out.println((resultat ? "[OK]     " : "[ECHEC]  ") + test);
		}


	/**
	 * Programme principal.
	 */
	public static void main (String[] args)
		{
		DepotUtilisateurs depot = new DepotUtilisateursMemoire();
		ServiceInscription inscription = new ServiceInscription(depot);

		/*----- US.U.NI.1 : création d'un compte patient -----*/
		System.out.println("----- US.U.NI.1 : compte patient -----");
		Patient camille = inscription.inscrirePatient("Durand", "Camille", "12/03/1990",
													  "Camille.Durand@mail.fr ", "MotDePasse1!", true);
		verifier("Compte patient cree", camille != null);
		verifier("Role PATIENT", camille.getRole() == Role.PATIENT);
		verifier("Nom, prenom et date de naissance enregistres",
				 camille.getNom().equals("Durand") && camille.getPrenom().equals("Camille") && camille.getDateNaissance().equals("12/03/1990"));
		verifier("CGU acceptees enregistrees", camille.isCguAcceptees());
		verifier("Email mis en minuscules", camille.getAdressemail().equals("camille.durand@mail.fr"));
		verifier("Mot de passe non stocke en clair", !camille.getMdp().equals("MotDePasse1!"));
		verifier("Compte cree en sante (pas sante+)", camille.getAbonement() == Abonnement.SANTE);
		verifier("Refus si email deja utilise",
				 inscription.inscrirePatient("X", "Y", "01/01/2000", "camille.durand@mail.fr", "MotDePasse1!", true) == null);
		verifier("Refus si CGU non acceptees",
				 inscription.inscrirePatient("X", "Y", "01/01/2000", "autre@mail.fr", "MotDePasse1!", false) == null);
		verifier("Refus si nom vide",
				 inscription.inscrirePatient("", "Y", "01/01/2000", "autre@mail.fr", "MotDePasse1!", true) == null);
		verifier("Refus si mot de passe trop faible",
				 inscription.inscrirePatient("X", "Y", "01/01/2000", "autre@mail.fr", "abc", true) == null);
		verifier("Regex : refus sans caractere special", !OutilsMotDePasse.estRobuste("MotDePasse12"));
		verifier("Regex : refus si moins de 12 caracteres", !OutilsMotDePasse.estRobuste("MotPasse1!"));
		verifier("Connexion avec le bon mot de passe", camille.seConnecter("camille.durand@mail.fr", "MotDePasse1!"));
		verifier("Connexion refusee avec un mauvais mot de passe", !camille.seConnecter("camille.durand@mail.fr", "Mauvais1!xyz"));

		/*----- Consentements (pour les tests de la vague 2) -----*/
		System.out.println("\n----- Consentements -----");
		verifier("Aucun consentement par defaut", !camille.aConsenti(Consentement.USAGE_DONNEES_SANTE));
		camille.donnerConsentement(Consentement.USAGE_DONNEES_SANTE);
		verifier("Consentement donne et horodate",
				 camille.aConsenti(Consentement.USAGE_DONNEES_SANTE) && camille.getConsentement(Consentement.USAGE_DONNEES_SANTE).getDate() != null);
		verifier("Un consentement par usage", !camille.aConsenti(Consentement.USAGE_LOCALISATION));
		camille.retirerConsentement(Consentement.USAGE_DONNEES_SANTE);
		verifier("Consentement retire", !camille.aConsenti(Consentement.USAGE_DONNEES_SANTE));

		/*----- US.U.NI.2 : création d'un compte médecin -----*/
		System.out.println("\n----- US.U.NI.2 : compte medecin -----");
		Medecin martin = inscription.inscrireMedecin("Martin", "Paul", "dr.martin@mail.fr", "CardioLogue26!", "10001234567", true);
		verifier("Compte medecin cree", martin != null);
		verifier("Role MEDECIN", martin.getRole() == Role.MEDECIN);
		verifier("Statut en attente de verification", martin.getStatutVerification() == StatutVerification.EN_ATTENTE);
		verifier("Non visible des patients avant validation", !martin.estValide());
		verifier("Refus si RPPS invalide",
				 inscription.inscrireMedecin("A", "B", "a@mail.fr", "CardioLogue26!", "123", true) == null);

		/*----- US.TECH.4 : rôles et droits -----*/
		System.out.println("\n----- US.TECH.4 : roles et droits -----");
		Moderateur vincent = new Moderateur("MOD-1", "Leroy", "Vincent", "vincent@doctopaslibre.fr", OutilsMotDePasse.hacher("Moderation26!"));
		Laboratoire biosud = new Laboratoire("LAB-1", "BioSud", "Petit", "Anne", "contact@biosud.fr", OutilsMotDePasse.hacher("Laboratoire26!"));
		depot.ajouter(vincent);
		depot.ajouter(biosud);

		verifier("Les 4 roles", vincent.getRole() == Role.MODERATEUR && biosud.getRole() == Role.LABORATOIRE);
		verifier("Le patient voit son propre dossier", ControleAcces.peutConsulterDossier(camille, camille));
		verifier("Medecin en attente : acces refuse", !ControleAcces.peutConsulterDossier(martin, camille));

		martin.setStatutVerification(StatutVerification.VALIDE);		// Fait plus tard par verifierMedecin (US.MOD.1).
		verifier("Medecin valide qui ne suit pas le patient : acces refuse", !ControleAcces.peutConsulterDossier(martin, camille));

		martin.getRendezVous().add(new RendezVous(camille, martin));	// Fait plus tard par prendreRdv (US.P.S.8).
		verifier("Medecin qui suit le patient : acces autorise", ControleAcces.peutConsulterDossier(martin, camille));
		verifier("Moderateur : jamais acces au dossier", !ControleAcces.peutConsulterDossier(vincent, camille));
		verifier("Laboratoire : pas acces au dossier", !ControleAcces.peutConsulterDossier(biosud, camille));
		verifier("Moderateur : acces aux diplomes", ControleAcces.peutVoirDiplomes(vincent, martin));
		verifier("Patient : pas acces aux diplomes", !ControleAcces.peutVoirDiplomes(camille, martin));
		verifier("Seul le moderateur verifie les medecins",
				 ControleAcces.peutVerifierMedecin(vincent) && !ControleAcces.peutVerifierMedecin(martin));

		System.out.println("\nUtilisateurs : " + depot);
		}

} /*----- Fin de la classe AppTestComptes -----*/
