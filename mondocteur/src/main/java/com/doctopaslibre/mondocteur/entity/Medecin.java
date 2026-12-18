package com.doctopaslibre.mondocteur.entity;

import com.doctopaslibre.mondocteur.model.Role;
import com.doctopaslibre.mondocteur.model.StatutVerification;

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

    // Politique d'annulation (US.M.3)
    @Size(max = 50)
    @Column(name = "politique", length = 50)
    private String politique;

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
