package com.doctopaslibre.mondocteur.entity;

import com.doctopaslibre.mondocteur.model.Role;
import com.doctopaslibre.mondocteur.model.StatutVerification;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Classe Moderateur, reprise du prototype (Prototypes/src/doctopaslibre/modele/Moderateur.java).
 * Employé de DoctoPasLibre : vérifie les médecins (US.MOD.1). Jamais d'accès aux données de santé.
 */
@Entity
@DiscriminatorValue("MODERATEUR")
public class Moderateur extends Utilisateur {

    public Moderateur() {
        setRole(Role.MODERATEUR.name());
    }

    @Override
    protected String prefixe() {
        return "MOD";
    }

    // ----- Méthodes du diagramme UML -----

    /**
     * US.MOD.1 : vérifie un médecin. Un RPPS mal formé (pas 11 chiffres) refuse le compte.
     * Renvoie true seulement si le médecin vient d'être validé.
     */
    public boolean verifierMedecin(Medecin medecin) {
        // Les diplômes sont lus en base : la règle complète est verifierMedecin(Medecin, List<Document>),
        // appelée par VerificationMedecinService. Ici, seul le RPPS est contrôlé.
        verifierRpps(medecin);
        return false;
    }

    /**
     * US.MOD.1 (prototype) : vérifie un médecin avec ses diplômes (lus en base par VerificationMedecinService).
     * RPPS invalide : refusé avec un motif. Aucun diplôme, ou un diplôme pas encore vérifié : reste en attente.
     * Renvoie true seulement si le médecin vient d'être validé.
     */
    public boolean verifierMedecin(Medecin medecin, java.util.List<Document> diplomes) {
        if (!verifierRpps(medecin)) {
            return false;
        }
        if (diplomes == null || diplomes.isEmpty()) {
            return false;
        }
        for (Document d : diplomes) {
            if (!d.estVerifie()) {
                return false;
            }
        }
        medecin.setStatutVerification(StatutVerification.VALIDE);
        medecin.setMotifRefus(null);
        return true;
    }

    // RPPS invalide (pas 11 chiffres) : le médecin est refusé avec un motif
    private boolean verifierRpps(Medecin medecin) {
        String rpps = medecin.getNumeroRpps();
        if (rpps == null || !rpps.matches("\\d{11}")) {
            refuserMedecin(medecin, "Numéro RPPS invalide");
            return false;
        }
        return true;
    }

    /** US.MOD.1 : refuse un médecin. Le motif est obligatoire : un refus sans motif est ignoré. */
    public void refuserMedecin(Medecin medecin, String motif) {
        if (motif == null || motif.isEmpty()) {
            return;
        }
        medecin.setStatutVerification(StatutVerification.REFUSE);
        medecin.setMotifRefus(motif);
    }

    /** US.MOD.1 : valide un diplôme. */
    public void verifierDocument(Document doc) {
        doc.valider();
    }

    /** US.MOD.2 */
    public void traiterSignalement(String contenu) {
        // À définir plus tard (US.MOD.2, hors sprint).
    }

    /** US.MOD.3 */
    public void traiterContestation(Medecin medecin, String motif) {
        // À définir plus tard (US.MOD.3, hors sprint).
    }
}
