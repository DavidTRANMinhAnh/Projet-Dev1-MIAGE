package doctopaslibre;

import doctopaslibre.depot.DepotUtilisateurs;
import doctopaslibre.depot.DepotUtilisateursMemoire;
import doctopaslibre.modele.Document;
import doctopaslibre.modele.Medecin;
import doctopaslibre.modele.Medecin.TypeAnnulation;
import doctopaslibre.modele.Moderateur;
import doctopaslibre.modele.Patient;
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
		verifier("Pas de regle au depart", martin.getTypeAnnulation() == TypeAnnulation.AUCUNE && martin.getPolitique() == null && !martin.politiqueEstAppliquee(1));
		martin.definirPolitiqueAnnulation(TypeAnnulation.BLOCAGE, 24);
		verifier("Blocage avec un delai precis", martin.getTypeAnnulation() == TypeAnnulation.BLOCAGE && martin.getDelaiAnnulationHeures() == 24);
		verifier("Texte affiche aux patients mis a jour", martin.getPolitique().equals("Blocage de la réservation en ligne si annulation moins de 24 h avant le rendez-vous : il faudra appeler le médecin"));
		verifier("Annulation a 10 h : la regle s'applique", martin.politiqueEstAppliquee(10));
		verifier("Annulation a 30 h : la regle ne s'applique pas", !martin.politiqueEstAppliquee(30));
		verifier("Annulation a 24 h pile : la regle ne s'applique pas", !martin.politiqueEstAppliquee(24));
		verifier("Blocage : pas de courrier de facture", martin.courrierFactureSeanceDue(camille, 10) == null);
		martin.definirPolitiqueAnnulation(TypeAnnulation.SEANCE_DUE, 48);
		verifier("Seance due : le medecin change de regle et de delai", martin.getTypeAnnulation() == TypeAnnulation.SEANCE_DUE && martin.getDelaiAnnulationHeures() == 48);
		verifier("Texte seance due : facture par e-mail, pas de paiement", martin.getPolitique().contains("48 h") && martin.getPolitique().contains("facture") && martin.getPolitique().contains("aucun paiement"));
		String courrier = martin.courrierFactureSeanceDue(camille, 10);
		verifier("Seance due : courrier prepare pour le patient", courrier != null && courrier.contains("camille@mail.fr") && courrier.contains("Facture") && courrier.contains("Dr Martin"));
		verifier("Seance due : pas de courrier si annulation assez tot", martin.courrierFactureSeanceDue(camille, 60) == null);
		verifier("Seance due : pas de courrier sans patient", martin.courrierFactureSeanceDue(null, 10) == null);
		martin.definirPolitiqueAnnulation(null, 10);
		martin.definirPolitiqueAnnulation(TypeAnnulation.AUCUNE, 10);
		martin.definirPolitiqueAnnulation(TypeAnnulation.BLOCAGE, -5);
		verifier("Type vide, AUCUNE ou delai negatif : ignore", martin.getTypeAnnulation() == TypeAnnulation.SEANCE_DUE && martin.getDelaiAnnulationHeures() == 48);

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
