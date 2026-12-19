package com.doctopaslibre.mondocteur.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.doctopaslibre.mondocteur.model.Role;
import com.doctopaslibre.mondocteur.model.StatutVerification;
import com.doctopaslibre.mondocteur.model.TypeAnnulation;
import com.doctopaslibre.mondocteur.model.TypeChirurgie;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Size;

/**
 * Classe Medecin, reprise du prototype (Prototypes/src/doctopaslibre/modele/Medecin.java).
 * Un médecin est un utilisateur (role = MEDECIN).
 * US : US.U.NI.2 (création), US.MOD.1 (vérification par un modérateur).
 */
@Entity
@DiscriminatorValue("MEDECIN")
public class Medecin extends Utilisateur {

    // Numéro RPPS (11 chiffres)
    @Size(max = 50)
    @Column(name = "numeropps", length = 50)
    private String numeroRpps;

    // Politique d'annulation (US.M.3), en texte : affichée aux patients avant la réservation
    @Size(max = 255)
    @Column(name = "politique", length = 255)
    private String politique;

    // US.M.3 : la règle choisie (vide en base = AUCUNE) et son délai en heures (vide = 0)
    @Enumerated(EnumType.STRING)
    @Column(name = "type_annulation", length = 20)
    private TypeAnnulation typeAnnulation;

    @Column(name = "delai_annulation_heures")
    private Integer delaiAnnulationHeures;

    // US.SP.CHIR.1 : types de chirurgie séparés par une virgule (ex. "ORTHOPEDIQUE,CARDIAQUE"), vide = aucun
    @Size(max = 50)
    @Column(name = "types_chirurgie", length = 50)
    private String typesChirurgie;

    // Un compte médecin est toujours créé "en attente"
    @Enumerated(EnumType.STRING)
    @Column(name = "statut_verification", length = 20)
    private StatutVerification statutVerification = StatutVerification.EN_ATTENTE;

    // Rempli par le modérateur quand il refuse le compte
    @Size(max = 255)
    @Column(name = "motif_refus", length = 255)
    private String motifRefus;

    public Medecin() {
        setRole(Role.MEDECIN.name());
    }

    @Override
    protected String prefixe() {
        return "MED";
    }

    /** Visible des patients seulement une fois validé par un modérateur (US.MOD.1). */
    public boolean estValide() {
        return statutVerification == StatutVerification.VALIDE;
    }

    // ----- Méthodes du diagramme UML -----

    /** Le médecin suit-il ce patient ? (US.TECH.4) */
    public boolean suitPatient(Patient p) {
        // À définir plus tard (US.TECH.4) : chercher un rendez-vous ou une ordonnance en commun
        // (RendezvousRepository, OrdonancerRepository) dans un service. false = accès refusé par défaut.
        return false;
    }

    /** US.M.1 */
    public void activerSpecialite(Specialite spe) {
        // À définir plus tard (US.M.1) : ligne Pratique (PratiqueRepository) dans un service.
    }

    /** US.M.1 */
    public void desactiverSpecialite(Specialite spe) {
        // À définir plus tard (US.M.1).
    }

    /** US.M.2 */
    public void definirHonoraires(Specialite spe, double honoraire) {
        // À définir plus tard (US.M.2) : voir Pratique.modifierHonoraire.
    }

    /** US.M.7 */
    public void souscrirePremium(Specialite spe) {
        // À définir plus tard (US.M.7, hors sprint) : voir Pratique.activerPremium.
    }

    /** US.M.2 */
    public void definirDisponibilites(Specialite spe, Disponibilite dispo) {
        // À définir plus tard (US.M.2) : enregistrement via MedecinAgendaService.
    }

    /** US.M.2 */
    public void declarerIndisponibilite(Indisponibilite indispo) {
        // À définir plus tard (US.M.2) : enregistrement via MedecinAgendaService.
    }

    /** US.M.3 : politique d'annulation affichée aux patients avant la réservation. */
    public void definirPolitiqueAnnulation(String politique) {
        this.politique = politique;
    }

    /**
     * US.M.3 (prototype) : le médecin choisit sa règle (BLOCAGE ou SEANCE_DUE) et son délai.
     * Un type vide, AUCUNE ou un délai négatif est ignoré : la règle précédente reste.
     * Le texte affiché aux patients est mis à jour en même temps.
     */
    public void definirPolitiqueAnnulation(TypeAnnulation type, int delaiHeures) {
        if (type == null || type == TypeAnnulation.AUCUNE || delaiHeures < 0) {
            return;
        }
        this.typeAnnulation = type;
        this.delaiAnnulationHeures = delaiHeures;
        if (type == TypeAnnulation.BLOCAGE) {
            this.politique = "Blocage de la réservation en ligne si annulation moins de " + delaiHeures
                    + " h avant le rendez-vous : il faudra appeler le médecin";
        } else {
            this.politique = "Séance due si annulation moins de " + delaiHeures
                    + " h avant le rendez-vous : une facture sera envoyée par e-mail (aucun paiement sur la plateforme)";
        }
    }

    /**
     * US.M.3 : la règle s'applique-t-elle à une annulation faite heuresAvantRdv heures avant le rendez-vous ?
     * Oui si l'annulation est strictement plus tardive que le délai (24 h pile avec un délai de 24 h : non).
     */
    public boolean politiqueEstAppliquee(int heuresAvantRdv) {
        return getTypeAnnulation() != TypeAnnulation.AUCUNE && heuresAvantRdv < getDelaiAnnulationHeures();
    }

    /**
     * US.M.3, séance due : texte du courrier (e-mail) de facture pour le patient.
     * Il n'est pas envoyé ici (pas de service d'e-mail) : c'est l'annulation (US.P.S.10) qui l'enverra.
     * Renvoie null si la règle est un blocage, si elle ne s'applique pas ou s'il n'y a pas de patient.
     */
    public String courrierFactureSeanceDue(Patient patient, int heuresAvantRdv) {
        if (patient == null || getTypeAnnulation() != TypeAnnulation.SEANCE_DUE || !politiqueEstAppliquee(heuresAvantRdv)) {
            return null;
        }
        return "À : " + patient.getAdressemail() + "\n"
                + "Objet : Facture pour une séance annulée tardivement\n"
                + "Bonjour " + patient.getPrenom() + " " + patient.getNom() + ",\n"
                + "Vous avez annulé votre rendez-vous avec le Dr " + getNom() + " moins de " + getDelaiAnnulationHeures()
                + " h avant l'heure prévue.\n"
                + "Selon la politique d'annulation de ce médecin, la séance est due : une facture est jointe à ce courrier.\n"
                + "Le paiement se fait en dehors de la plateforme.";
    }

    /**
     * US.M.4 : dépôt d'un diplôme (PDF ou image). Un fichier vide ou au mauvais format est ignoré.
     * Un médecin refusé qui dépose un nouveau diplôme repasse "en attente" (motif effacé).
     * L'enregistrement du fichier et du lien Diplomer se fait dans DiplomeService.
     */
    public void deposerDiplome(Document diplome) {
        if (diplome == null || !formatDiplomeAccepte(diplome.getLien())) {
            return;
        }
        if (statutVerification == StatutVerification.REFUSE) {
            statutVerification = StatutVerification.EN_ATTENTE;
            motifRefus = null;
        }
    }

    /** US.M.4 : le fichier est-il un PDF ou une image (.pdf, .png, .jpg, .jpeg, majuscules acceptées) ? */
    public static boolean formatDiplomeAccepte(String lien) {
        if (lien == null) {
            return false;
        }
        String n = lien.toLowerCase();
        return n.endsWith(".pdf") || n.endsWith(".png") || n.endsWith(".jpg") || n.endsWith(".jpeg");
    }

    /** US.SP.CHIR.1 : le médecin choisit 0, 1 ou 2 types. Remplace le choix précédent ; les null sont ignorés. */
    public void definirTypesChirurgie(TypeChirurgie... types) {
        Set<TypeChirurgie> choix = EnumSet.noneOf(TypeChirurgie.class);
        if (types != null) {
            for (TypeChirurgie t : types) {
                if (t != null) {
                    choix.add(t);
                }
            }
        }
        // Ordre de l'enum, un type donné deux fois ne compte qu'une fois
        this.typesChirurgie = choix.isEmpty() ? null
                : choix.stream().map(Enum::name).collect(Collectors.joining(","));
    }

    /** US.SP.CHIR.1 : les types choisis (copie en lecture seule). */
    public Set<TypeChirurgie> getTypesChirurgie() {
        Set<TypeChirurgie> copie = EnumSet.noneOf(TypeChirurgie.class);
        if (typesChirurgie != null) {
            for (String nom : typesChirurgie.split(",")) {
                if (!nom.isBlank()) {
                    copie.add(TypeChirurgie.valueOf(nom.trim()));
                }
            }
        }
        return Collections.unmodifiableSet(copie);
    }

    /** US.SP.CHIR.1 : le médecin est-il référencé dans ce type de chirurgie ? */
    public boolean estReferenceEn(TypeChirurgie type) {
        return type != null && getTypesChirurgie().contains(type);
    }

    /** US.SP.CHIR.1 : filtre pour la recherche (US.P.S.7). Type ou liste null : liste vide. */
    public static List<Medecin> filtrerParTypeChirurgie(List<Medecin> medecins, TypeChirurgie type) {
        List<Medecin> resultat = new ArrayList<>();
        if (medecins == null || type == null) {
            return resultat;
        }
        for (Medecin m : medecins) {
            if (m != null && m.estReferenceEn(type)) {
                resultat.add(m);
            }
        }
        return resultat;
    }

    /** US.M.9 : simple alerte, le médecin garde la décision. */
    public boolean verifierChampCompetence(Medicament m) {
        // À définir plus tard (US.M.9) : voir PrescriptionService.peutPrescrire.
        return true;
    }

    /** US.M.8 */
    public Ordonancer prescrire(Patient patient, Medicament m, String posologie) {
        // À définir plus tard (US.M.8).
        return null;
    }

    /** Orientation vers un spécialiste. */
    public Recomendation emettreRecommandation(Rendezvous rdv, Specialite spe, String description) {
        // À définir plus tard.
        return null;
    }

    /** US.M.10 */
    public List<Rendezvous> consulterRdv() {
        // À définir plus tard (US.M.10) : RendezvousRepository dans un service.
        return new ArrayList<>();
    }

    /** US.M.10 */
    public List<Patient> consulterPatients() {
        // À définir plus tard (US.M.10).
        return new ArrayList<>();
    }

    /** US.M.11 */
    public double calculerRevenus(LocalDate debut, LocalDate fin) {
        // À définir plus tard (US.M.11, hors sprint).
        return 0;
    }

    public String getNumeroRpps() {
        return numeroRpps;
    }

    public void setNumeroRpps(String numeroRpps) {
        this.numeroRpps = numeroRpps;
    }

    public String getPolitique() {
        return politique;
    }

    public void setPolitique(String politique) {
        this.politique = politique;
    }

    /** AUCUNE si rien n'est enregistré en base. */
    public TypeAnnulation getTypeAnnulation() {
        return typeAnnulation == null ? TypeAnnulation.AUCUNE : typeAnnulation;
    }

    /** 0 si rien n'est enregistré en base. */
    public int getDelaiAnnulationHeures() {
        return delaiAnnulationHeures == null ? 0 : delaiAnnulationHeures;
    }

    public StatutVerification getStatutVerification() {
        return statutVerification;
    }

    public void setStatutVerification(StatutVerification statutVerification) {
        this.statutVerification = statutVerification;
    }

    public String getMotifRefus() {
        return motifRefus;
    }

    public void setMotifRefus(String motifRefus) {
        this.motifRefus = motifRefus;
    }
}
