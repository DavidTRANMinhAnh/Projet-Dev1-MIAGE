package doctopaslibre;

import doctopaslibre.depot.DepotUtilisateurs;
import doctopaslibre.depot.DepotUtilisateursMemoire;
import doctopaslibre.modele.Calendrier;
import doctopaslibre.modele.Medecin;
import doctopaslibre.modele.Medecin.TypeChirurgie;
import doctopaslibre.modele.Patient;
import doctopaslibre.modele.RendezVous;
import doctopaslibre.modele.RendezVous.StatutRdv;
import doctopaslibre.service.ServiceInscription;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


/**
 * Programme pour tester les tâches d'Assia : US.SP.CHIR.1 (type de chirurgie) et US.P.S.9 (historique des rendez-vous).
 */
public class AppTestChirurgieHistorique
{
	/*----- Affiche le résultat d'un test -----*/
	private static void verifier (String test, boolean resultat)
		{
		System.out.println((resultat ? "[OK]     " : "[ECHEC]  ") + test);
		}

	/*----- Transforme "JJ/MM/AAAA" en Date -----*/
	private static Date date (String jjmmaaaa)
		{
		try
			{
			return new SimpleDateFormat("dd/MM/yyyy").parse(jjmmaaaa);
			}
		catch (ParseException e)
			{
			throw new IllegalArgumentException(jjmmaaaa);
			}
		}

	private static Calendrier creneau (String jjmmaaaa, int heure)
		{
		return new Calendrier(date(jjmmaaaa), LocalTime.of(heure, 0), 30);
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

		/*----- US.SP.CHIR.1 : type de chirurgie -----*/
		System.out.println("----- US.SP.CHIR.1 : type de chirurgie -----");
		verifier("Au depart : aucun type choisi", martin.getTypesChirurgie().isEmpty());
		martin.definirTypesChirurgie(TypeChirurgie.CARDIAQUE);
		verifier("Choix cardiaque seul", martin.estReferenceEn(TypeChirurgie.CARDIAQUE) && !martin.estReferenceEn(TypeChirurgie.ORTHOPEDIQUE));
		bernard.definirTypesChirurgie(TypeChirurgie.ORTHOPEDIQUE);
		verifier("Choix orthopedique seul", bernard.estReferenceEn(TypeChirurgie.ORTHOPEDIQUE) && !bernard.estReferenceEn(TypeChirurgie.CARDIAQUE));
		petit.definirTypesChirurgie(TypeChirurgie.ORTHOPEDIQUE, TypeChirurgie.CARDIAQUE);
		verifier("Les deux types a la fois", petit.estReferenceEn(TypeChirurgie.ORTHOPEDIQUE) && petit.estReferenceEn(TypeChirurgie.CARDIAQUE));
		petit.definirTypesChirurgie(TypeChirurgie.CARDIAQUE, TypeChirurgie.CARDIAQUE);
		verifier("Un type donne deux fois ne compte qu'une fois", petit.getTypesChirurgie().size() == 1);
		petit.definirTypesChirurgie(TypeChirurgie.ORTHOPEDIQUE, TypeChirurgie.CARDIAQUE);
		martin.definirTypesChirurgie(TypeChirurgie.ORTHOPEDIQUE);
		verifier("Un nouveau choix remplace l'ancien", martin.estReferenceEn(TypeChirurgie.ORTHOPEDIQUE) && !martin.estReferenceEn(TypeChirurgie.CARDIAQUE));
		martin.definirTypesChirurgie(TypeChirurgie.CARDIAQUE);
		martin.definirTypesChirurgie();
		verifier("Sans argument : plus aucun type", martin.getTypesChirurgie().isEmpty());
		martin.definirTypesChirurgie(TypeChirurgie.CARDIAQUE, null);
		verifier("Un null est ignore", martin.getTypesChirurgie().size() == 1 && martin.estReferenceEn(TypeChirurgie.CARDIAQUE));
		martin.definirTypesChirurgie((TypeChirurgie[]) null);
		verifier("Tableau null : plus aucun type, pas d'erreur", martin.getTypesChirurgie().isEmpty());
		martin.definirTypesChirurgie(TypeChirurgie.CARDIAQUE);
		verifier("estReferenceEn(null) donne false", !martin.estReferenceEn(null));

		boolean modifiable = true;
		try
			{
			martin.getTypesChirurgie().add(TypeChirurgie.ORTHOPEDIQUE);
			}
		catch (UnsupportedOperationException e)
			{
			modifiable = false;
			}
		verifier("La liste rendue ne peut pas etre modifiee de l'exterieur", !modifiable && !martin.estReferenceEn(TypeChirurgie.ORTHOPEDIQUE));

		List<Medecin> tous = new ArrayList<>();
		tous.add(martin);		// cardiaque
		tous.add(bernard);		// orthopedique
		tous.add(petit);		// les deux
		tous.add(null);
		List<Medecin> cardiaques = Medecin.filtrerParTypeChirurgie(tous, TypeChirurgie.CARDIAQUE);
		verifier("Recherche cardiaque : Martin et Petit", cardiaques.size() == 2 && cardiaques.contains(martin) && cardiaques.contains(petit) && !cardiaques.contains(bernard));
		List<Medecin> ortho = Medecin.filtrerParTypeChirurgie(tous, TypeChirurgie.ORTHOPEDIQUE);
		verifier("Recherche orthopedique : Bernard et Petit", ortho.size() == 2 && ortho.contains(bernard) && ortho.contains(petit) && !ortho.contains(martin));
		verifier("Filtre : type null ou liste null donne une liste vide",
				 Medecin.filtrerParTypeChirurgie(tous, null).isEmpty() && Medecin.filtrerParTypeChirurgie(null, TypeChirurgie.CARDIAQUE).isEmpty());
		verifier("Le filtre ne change pas la liste de depart", tous.size() == 4);

		/*----- US.P.S.9 : historique des rendez-vous -----*/
		System.out.println("\n----- US.P.S.9 : historique des rendez-vous -----");
		verifier("Historique vide au depart", camille.consulterHistoriqueRdv().isEmpty());

		RendezVous r1 = new RendezVous(camille, martin, creneau("20/12/2026", 14), "Controle du coeur");
		RendezVous r2 = new RendezVous(camille, bernard, creneau("10/12/2026", 9), "Douleur au genou");
		RendezVous r3 = new RendezVous(camille, martin, creneau("05/01/2027", 11), null);
		RendezVous r4 = new RendezVous(camille, petit);			// ancien constructeur : sans date
		RendezVous r5 = new RendezVous(camille, petit, creneau("20/12/2026", 16), "Suivi");
		RendezVous autre = new RendezVous(lucas, martin, creneau("15/12/2026", 10), "Consultation");
		camille.getRendezVous().add(r1);
		camille.getRendezVous().add(r2);
		camille.getRendezVous().add(r3);
		camille.getRendezVous().add(r4);
		camille.getRendezVous().add(r5);
		lucas.getRendezVous().add(autre);

		List<RendezVous> histo = camille.consulterHistoriqueRdv();
		verifier("5 rendez-vous dans l'historique de Camille", histo.size() == 5);
		verifier("Tri : le plus recent d'abord", histo.get(0) == r3 && histo.get(1) == r5 && histo.get(2) == r1 && histo.get(3) == r2);
		verifier("Meme jour : l'heure la plus tardive d'abord", histo.indexOf(r5) < histo.indexOf(r1));
		verifier("Sans date : a la fin", histo.get(4) == r4);
		verifier("Camille ne voit pas le rendez-vous de Lucas", !histo.contains(autre) && lucas.consulterHistoriqueRdv().size() == 1);

		verifier("Ligne avec la date", r1.resume().contains("20/12/2026"));
		verifier("Ligne avec l'heure", r1.resume().contains("14:00"));
		verifier("Ligne avec le praticien", r1.resume().contains("Dr Paul Martin"));
		verifier("Ligne avec le motif", r1.resume().contains("Controle du coeur"));
		verifier("Ligne avec le statut : a venir au depart", r1.getStatut() == StatutRdv.A_VENIR && r1.resume().contains("à venir"));
		verifier("Motif absent : message clair", r3.resume().contains("motif non précisé"));
		verifier("Sans date : message clair", r4.resume().contains("date inconnue") && r4.resume().contains("Dr Hugo Petit"));

		r1.setStatut(StatutRdv.ANNULE_PAR_PATIENT);
		verifier("Statut change : annule par le patient", r1.getStatut() == StatutRdv.ANNULE_PAR_PATIENT && r1.resume().contains("annulé par le patient"));
		r1.setStatut(null);
		verifier("Statut null ignore", r1.getStatut() == StatutRdv.ANNULE_PAR_PATIENT);
		r2.setStatut(StatutRdv.TERMINE);
		verifier("Statut termine", r2.resume().contains("terminé"));
		r5.setStatut(StatutRdv.MANQUE);
		verifier("Statut manque", r5.resume().contains("manqué"));
		r3.setStatut(StatutRdv.ANNULE_PAR_MEDECIN);
		verifier("Statut annule par le medecin", r3.resume().contains("annulé par le médecin"));
		verifier("Un rendez-vous annule reste dans l'historique", camille.consulterHistoriqueRdv().size() == 5);

		histo.clear();
		verifier("Vider la liste recue ne vide pas l'historique", camille.consulterHistoriqueRdv().size() == 5 && camille.getRendezVous().size() == 5);
		}

} /*----- Fin de la classe AppTestChirurgieHistorique -----*/
