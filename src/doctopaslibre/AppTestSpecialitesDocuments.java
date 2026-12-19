package doctopaslibre;

import doctopaslibre.depot.DepotUtilisateurs;
import doctopaslibre.depot.DepotUtilisateursMemoire;
import doctopaslibre.modele.Document;
import doctopaslibre.modele.Medecin;
import doctopaslibre.modele.Moderateur;
import doctopaslibre.modele.Patient;
import doctopaslibre.modele.Pratique;
import doctopaslibre.modele.RendezVous;
import doctopaslibre.modele.Specialite;
import doctopaslibre.securite.OutilsMotDePasse;
import doctopaslibre.service.ServiceInscription;
import java.util.ArrayList;
import java.util.List;


/**
 * Programme pour tester les tâches d'Assia : US.M.1 (activer / désactiver ses spécialités) et US.P.S.11 (espace documents).
 */
public class AppTestSpecialitesDocuments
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
		Medecin bernard = inscription.inscrireMedecin("Bernard", "Lea", "dr.bernard@mail.fr", "OrthoLogue26!", "10007654321", true);
		Medecin petit = inscription.inscrireMedecin("Petit", "Hugo", "dr.petit@mail.fr", "Chirurgie26!!", "10001112223", true);
		Patient camille = inscription.inscrirePatient("Durand", "Camille", "12/03/1990", "camille@mail.fr", "MotDePasse1!", true);
		Patient lucas = inscription.inscrirePatient("Morel", "Lucas", "01/07/1985", "lucas@mail.fr", "MotDePasse2!", true);
		Moderateur vincent = new Moderateur("MOD-1", "Leroy", "Vincent", "vincent@doctopaslibre.fr", OutilsMotDePasse.hacher("Moderation26!"));

		/*----- US.M.1 : activer / désactiver ses spécialités -----*/
		System.out.println("----- US.M.1 : activer / desactiver ses specialites -----");
		verifier("La phase 1 propose 5 specialites", Specialite.phase1().size() == 5);
		verifier("Au depart : aucune specialite activee", martin.getSpecialitesActives().isEmpty() && !martin.estActive(Specialite.CARDIOLOGUE));

		martin.activerSpecialite(Specialite.CARDIOLOGUE);
		verifier("Activer la cardiologie", martin.estActive(Specialite.CARDIOLOGUE) && martin.getSpecialitesActives().size() == 1);
		martin.activerSpecialite(Specialite.CHIRURGIEN_CARDIAQUE);
		verifier("Activer une 2e specialite : on peut en avoir plusieurs", martin.getSpecialitesActives().size() == 2);
		martin.activerSpecialite(Specialite.CARDIOLOGUE);
		verifier("Activer deux fois ne cree pas de doublon", martin.getPratiques().size() == 2 && martin.getSpecialitesActives().size() == 2);

		martin.activerSpecialite(new Specialite("PEDIATRE", "Pediatre", 1));
		verifier("Une specialite hors phase 1 est refusee", martin.getPratiques().size() == 2);
		martin.activerSpecialite(null);
		verifier("Specialite null ignoree", martin.getPratiques().size() == 2);
		martin.activerSpecialite(new Specialite("CARDIOLOGUE", "autre nom", 5));
		verifier("Une specialite est reconnue par son code", martin.getPratiques().size() == 2);

		Pratique cardio = null;
		for (Pratique p : martin.getPratiques())
			if (p.getSpecialite().equals(Specialite.CARDIOLOGUE))
				cardio = p;
		cardio.setHonoraire(50);

		martin.desactiverSpecialite(Specialite.CARDIOLOGUE);
		verifier("Desactiver : la cardiologie n'est plus activee", !martin.estActive(Specialite.CARDIOLOGUE));
		verifier("Desactiver ne touche pas aux autres specialites", martin.estActive(Specialite.CHIRURGIEN_CARDIAQUE) && martin.getSpecialitesActives().size() == 1);
		verifier("Desactiver garde la pratique et son honoraire", martin.getPratiques().size() == 2 && cardio.getHonoraire() == 50);
		martin.desactiverSpecialite(Specialite.DERMATOLOGUE);
		martin.desactiverSpecialite(null);
		verifier("Desactiver une specialite jamais activee, ou null : rien ne se passe", martin.getPratiques().size() == 2);
		martin.activerSpecialite(Specialite.CARDIOLOGUE);
		verifier("Reactiver reprend la meme pratique, avec son honoraire", martin.estActive(Specialite.CARDIOLOGUE) && martin.getPratiques().size() == 2 && cardio.getHonoraire() == 50);
		verifier("Activer sans honoraire defini : 0", Specialite.CARDIOLOGUE.equals(cardio.getSpecialite()) && new Pratique(martin, Specialite.DERMATOLOGUE, 0).getHonoraire() == 0);

		bernard.activerSpecialite(Specialite.CARDIOLOGUE);
		bernard.desactiverSpecialite(Specialite.CARDIOLOGUE);
		petit.activerSpecialite(Specialite.DERMATOLOGUE);
		List<Medecin> tous = new ArrayList<>();
		tous.add(martin);		// cardiologie activee
		tous.add(bernard);		// cardiologie desactivee
		tous.add(petit);		// dermatologie
		tous.add(null);
		List<Medecin> cardiologues = Medecin.filtrerParSpecialite(tous, Specialite.CARDIOLOGUE);
		verifier("Recherche cardiologue : seulement celui qui l'a activee", cardiologues.size() == 1 && cardiologues.contains(martin));
		verifier("Une specialite desactivee n'apparait plus dans la recherche", !cardiologues.contains(bernard));
		verifier("Recherche dermatologue : Petit", Medecin.filtrerParSpecialite(tous, Specialite.DERMATOLOGUE).contains(petit));
		verifier("Filtre : specialite null ou liste null donne une liste vide", Medecin.filtrerParSpecialite(tous, null).isEmpty() && Medecin.filtrerParSpecialite(null, Specialite.CARDIOLOGUE).isEmpty());
		bernard.activerSpecialite(Specialite.CARDIOLOGUE);
		verifier("Apres reactivation, Bernard revient dans la recherche", Medecin.filtrerParSpecialite(tous, Specialite.CARDIOLOGUE).contains(bernard));

		/*----- US.P.S.11 : espace documents -----*/
		System.out.println("\n----- US.P.S.11 : espace documents -----");
		Document analyse = new Document("DOC-1", "Analyse de sang", "analyse.pdf");
		Document ordonnance = new Document("DOC-2", "Ordonnance", "ordonnance.pdf");
		Document carnet = new Document("DOC-3", "Carnet de sante", "carnet.pdf");
		verifier("Espace vide au depart", camille.consulterEspaceDocuments(camille).isEmpty());
		camille.ecrireDocument(carnet);
		martin.ecrireDocument(ordonnance);
		martin.partagerDocument(ordonnance, camille);
		lucas.ecrireDocument(analyse);

		verifier("Compte gratuit (par defaut) : Camille voit ses documents", camille.consulterEspaceDocuments(camille).size() == 2);
		verifier("Elle voit ce qu'elle a ecrit et ce qu'on a partage avec elle", camille.consulterEspaceDocuments(camille).contains(carnet) && camille.consulterEspaceDocuments(camille).contains(ordonnance));
		verifier("Elle ne voit pas les documents d'un autre patient", !camille.consulterEspaceDocuments(camille).contains(analyse));

		verifier("Un autre patient n'a pas acces a l'espace de Camille", lucas.consulterEspaceDocuments(camille).isEmpty());
		verifier("Le moderateur n'a pas acces", camille.consulterEspaceDocuments(vincent).isEmpty());
		verifier("Personne (null) n'a pas acces", camille.consulterEspaceDocuments(null).isEmpty());

		verifier("Un medecin non valide n'a pas acces, meme s'il suit la patiente", acces(martin, camille) == 0);
		martin.getRendezVous().add(new RendezVous(camille, martin));
		Document diplome = new Document("D1", "Doctorat", "doctorat.pdf");
		martin.deposerDiplome(diplome);
		vincent.verifierDocument(diplome);
		vincent.verifierMedecin(martin);
		verifier("Medecin valide qui suit la patiente : acces", acces(martin, camille) == 2);
		verifier("Medecin valide qui ne la suit pas : pas d'acces", bernard.estValide() == false && acces(bernard, camille) == 0);
		bernard.deposerDiplome(new Document("D2", "Doctorat", "d2.pdf"));
		vincent.verifierDocument(bernard.getDiplomes().get(0));
		vincent.verifierMedecin(bernard);
		verifier("Medecin valide mais qui ne suit pas la patiente : pas d'acces", bernard.estValide() && acces(bernard, camille) == 0);

		verifier("Ouvrir / telecharger : le patient obtient le lien", "carnet.pdf".equals(camille.ouvrirDocument(camille, carnet)));
		verifier("Ouvrir un document partage par le medecin", "ordonnance.pdf".equals(camille.ouvrirDocument(camille, ordonnance)));
		verifier("Le medecin qui la suit peut ouvrir", "carnet.pdf".equals(camille.ouvrirDocument(martin, carnet)));
		verifier("Un autre patient ne peut pas ouvrir", camille.ouvrirDocument(lucas, carnet) == null);
		verifier("Le medecin qui ne la suit pas ne peut pas ouvrir", camille.ouvrirDocument(bernard, carnet) == null);
		verifier("Un document qui n'est pas dans l'espace ne s'ouvre pas", camille.ouvrirDocument(camille, analyse) == null);
		verifier("Ouvrir avec null : rien", camille.ouvrirDocument(camille, null) == null && camille.ouvrirDocument(null, carnet) == null);

		List<Document> copie = camille.consulterEspaceDocuments(camille);
		copie.clear();
		verifier("Vider la liste recue ne vide pas l'espace", camille.consulterEspaceDocuments(camille).size() == 2);
		}

	/*----- Nombre de documents de la patiente vus par ce demandeur -----*/
	private static int acces (Medecin demandeur, Patient patient)
		{
		return patient.consulterEspaceDocuments(demandeur).size();
		}

} /*----- Fin de la classe AppTestSpecialitesDocuments -----*/
