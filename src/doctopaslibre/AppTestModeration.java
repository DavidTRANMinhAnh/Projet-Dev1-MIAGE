package doctopaslibre;

import doctopaslibre.depot.DepotUtilisateurs;
import doctopaslibre.depot.DepotUtilisateursMemoire;
import doctopaslibre.modele.Document;
import doctopaslibre.modele.Medecin;
import doctopaslibre.modele.Moderateur;
import doctopaslibre.modele.Patient;
import doctopaslibre.modele.PolitiqueAnnulation;
import doctopaslibre.modele.StatutVerification;
import doctopaslibre.modele.Utilisateur;
import doctopaslibre.securite.ControleAcces;
import doctopaslibre.securite.OutilsMotDePasse;
import doctopaslibre.service.ServiceInscription;
import java.util.List;


/**
 * Programme pour tester les tâches d'Assia : US.M.3, US.M.4 et US.MOD.1.
 */
public class AppTestModeration
{
	/*----- Affiche le résultat d'un test -----*/
	private static void verifier (String test, boolean resultat)
		{
		System.out.println((resultat ? "[OK]     " : "[ECHEC]  ") + test);
		}


	public static void main (String[] args)
		{
		DepotUtilisateurs depot = new DepotUtilisateursMemoire();
		ServiceInscription inscription = new ServiceInscription(depot);

		Medecin martin = inscription.inscrireMedecin("Martin", "Paul", "dr.martin@mail.fr", "CardioLogue26!", "10001234567", true);
		Patient camille = inscription.inscrirePatient("Durand", "Camille", "12/03/1990", "camille@mail.fr", "MotDePasse1!", true);
		Moderateur vincent = new Moderateur("MOD-1", "Leroy", "Vincent", "vincent@doctopaslibre.fr", OutilsMotDePasse.hacher("Moderation26!"));
		depot.ajouter(vincent);

		/*----- US.M.3 : politique d'annulation -----*/
		System.out.println("----- US.M.3 : politique d'annulation -----");
		verifier("Pas de regle au depart", martin.getRegleAnnulation() == null && martin.getPolitique() == null);
		martin.definirPolitiqueAnnulation(new PolitiqueAnnulation(PolitiqueAnnulation.BLOCAGE, 24));
		verifier("Blocage avec un delai precis",
				 martin.getRegleAnnulation().getType() == PolitiqueAnnulation.BLOCAGE && martin.getRegleAnnulation().getDelaiHeures() == 24);
		verifier("Texte affiche aux patients mis a jour", martin.getPolitique().equals("Blocage de la réservation en ligne si annulation moins de 24 h avant le rendez-vous : il faudra appeler le médecin"));
		verifier("Annulation a 10 h : la regle s'applique", martin.getRegleAnnulation().estAppliquee(10));
		verifier("Annulation a 30 h : la regle ne s'applique pas", !martin.getRegleAnnulation().estAppliquee(30));
		martin.definirPolitiqueAnnulation(new PolitiqueAnnulation(PolitiqueAnnulation.BLOCAGE, 48));
		verifier("Le medecin peut changer le delai", martin.getPolitique().contains("48 h") && martin.getRegleAnnulation().getDelaiHeures() == 48);

		/*----- US.M.4 : dépôt des diplômes -----*/
		System.out.println("\n----- US.M.4 : depot des diplomes -----");
		Document doctorat = new Document("D1", "Doctorat en medecine", "doctorat.PDF");
		martin.deposerDiplome(doctorat);
		martin.deposerDiplome(doctorat);
		verifier("PDF accepte, depose une seule fois", martin.getDiplomes().size() == 1);
		martin.deposerDiplome(new Document("D0", "Mauvais format", "diplome.docx"));
		verifier("Autre format refuse", martin.getDiplomes().size() == 1);
		martin.deposerDiplome(null);
		verifier("Depot vide ignore", martin.getDiplomes().size() == 1);
		martin.deposerDiplome(new Document("D2", "Scan", "scan.jpeg"));
		verifier("Image acceptee", martin.getDiplomes().size() == 2);
		verifier("Statut visible : en attente", martin.getStatutVerification() == StatutVerification.EN_ATTENTE);
		}

} /*----- Fin de la classe AppTestModeration -----*/
