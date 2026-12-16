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

		/*----- US.MOD.1 : vérification d'un médecin -----*/
		System.out.println("\n----- US.MOD.1 : verification d'un medecin -----");
		List<Utilisateur> tous = depot.lister();
		verifier("Le moderateur voit la demande en attente", vincent.demandesEnAttente(tous).size() == 1);
		verifier("Pas valide tant que les diplomes ne sont pas verifies", !vincent.verifierMedecin(martin) && !martin.estValide());
		vincent.verifierDocument(doctorat);
		verifier("Un diplome sur deux verifie : pas encore valide", !vincent.verifierMedecin(martin));
		vincent.refuserMedecin(martin, "");
		verifier("Refus impossible sans motif", martin.getStatutVerification() == StatutVerification.EN_ATTENTE);
		vincent.refuserMedecin(martin, "Scan illisible");
		verifier("Refus avec motif", martin.getStatutVerification() == StatutVerification.REFUSE && martin.getMotifRefus().equals("Scan illisible"));
		verifier("Plus de demande en attente", vincent.demandesEnAttente(tous).size() == 0);
		martin.deposerDiplome(new Document("D3", "Nouveau scan", "nouveau.pdf"));
		verifier("Nouveau depot : le medecin repasse en attente", martin.getStatutVerification() == StatutVerification.EN_ATTENTE && martin.getMotifRefus() == null);
		for (Document d : martin.getDiplomes())
			vincent.verifierDocument(d);
		verifier("Tous les diplomes verifies : medecin valide", vincent.verifierMedecin(martin) && martin.estValide());
		verifier("Le moderateur n'a pas acces au dossier d'un patient", !ControleAcces.peutConsulterDossier(vincent, camille));

		Medecin faux = new Medecin("MED-9", "Faux", "Docteur", "faux@mail.fr", OutilsMotDePasse.hacher("CardioLogue26!"), "123");
		faux.deposerDiplome(new Document("F1", "Diplome", "f.pdf"));
		vincent.verifierDocument(faux.getDiplomes().get(0));
		verifier("RPPS invalide : medecin refuse avec motif",
				 !vincent.verifierMedecin(faux) && faux.getStatutVerification() == StatutVerification.REFUSE && faux.getMotifRefus() != null);
		}

} /*----- Fin de la classe AppTestModeration -----*/
