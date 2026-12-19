package com.doctopaslibre.mondocteur.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.doctopaslibre.mondocteur.model.Abonnement;
import com.doctopaslibre.mondocteur.model.Calendrier;
import com.doctopaslibre.mondocteur.model.Consentement;
import com.doctopaslibre.mondocteur.model.Role;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.Size;

/**
 * Classe Patient, reprise du prototype (Prototypes/src/doctopaslibre/modele/Patient.java).
 * Un patient est un utilisateur (role = PATIENT).
 * US : US.U.NI.1 (création), US.P.S.1 (santé+).
 */
@Entity
@DiscriminatorValue("PATIENT")
public class Patient extends Utilisateur {

    // Obligatoire à l'inscription (InscriptionService), affichée au format JJ/MM/AAAA
    @Column(name = "date_naissance")
    private LocalDate dateNaissance;

    // Acceptation des CGU à l'inscription ; null pour un compte créé avant cette colonne
    @Column(name = "cgu_acceptees")
    private Boolean cguAcceptees;

    // Texte = nom d'une constante de Abonnement ; un compte est créé en SANTE (gratuit), comme dans le prototype
    @Size(max = 50)
    @Column(name = "abonement", length = 50)
    private String abonement = Abonnement.SANTE.name();

    @Size(max = 50)
    @Column(name = "mutuelle", length = 50)
    private String mutuelle;

    public Patient() {
        setRole(Role.PATIENT.name());
    }

    @Override
    protected String prefixe() {
        return "PAT";
    }

    // ----- Méthodes du diagramme UML -----

    /** US.P.S.1 : passage en santé+. */
    public void passerSantePlus() {
        // À définir plus tard (US.P.S.1) : vérifier le paiement (US.TECH.3) avant de changer l'abonnement.
    }

    /** US.P.S+.1 : résiliation de santé+. */
    public void resilierSantePlus() {
        // À définir plus tard (US.P.S+.1, hors sprint).
    }

    /** US.P.S+.3 : mutuelle. */
    public void renseignerMutuelle(String mutuelle) {
        // À définir plus tard (US.P.S+.3, hors sprint) : nécessite aConsenti(USAGE_SECU_MUTUELLE).
    }

    /** Consentement pour un usage, null s'il n'a jamais été donné. */
    public Consentement getConsentement(String usage) {
        // À définir plus tard (US.P.S.2) : pas encore de table pour les consentements.
        return null;
    }

    /** Le patient a-t-il accepté cet usage ? (false par défaut : jamais pré-coché) */
    public boolean aConsenti(String usage) {
        Consentement c = getConsentement(usage);
        return c != null && c.isAccepte();
    }

    /** US.P.S.2 : donne son consentement pour un usage. */
    public void donnerConsentement(String usage) {
        // À définir plus tard (US.P.S.2) : pas encore de table pour les consentements.
    }

    /** US.P.S.3 : retire son consentement pour un usage. */
    public void retirerConsentement(String usage) {
        // À définir plus tard (US.P.S.3) : pas encore de table pour les consentements.
    }

    /** US.P.S.4 : export des données. */
    public Document exporterDonnees() {
        // À définir plus tard (US.P.S.4, hors sprint).
        return null;
    }

    /** US.P.S.5 : suppression des données de santé. */
    public void supprimerDonneesSante() {
        // À définir plus tard (US.P.S.5, hors sprint).
    }

    /** US.P.S.7 : recherche de praticiens. */
    public List<Medecin> rechercherPraticien(Specialite spe, Lieu lieu, double rayonKm) {
        // À définir plus tard (US.P.S.7) : requête dans un service.
        return new ArrayList<>();
    }

    /** US.P.S.8 : prise de rendez-vous. */
    public Rendezvous prendreRdv(Medecin medecin, Specialite spe, Calendrier creneau, String motif) {
        // À définir plus tard (US.P.S.8).
        return null;
    }

    /** US.P.S.10 : annulation. */
    public void annulerRdv(Rendezvous rdv) {
        // À définir plus tard (US.P.S.10).
    }

    /** US.P.S.9 : historique des rendez-vous. */
    public List<Rendezvous> consulterHistoriqueRdv() {
        // Fait dans HistoriqueRdvService.historique (lecture des rendez-vous en base, page /patient/historique).
        return new ArrayList<>();
    }

    /** US.P.S.12 : noter un praticien. */
    public void noterPraticien(Medecin medecin, int note) {
        // À définir plus tard (US.P.S.12, hors sprint).
    }

    /** US.P.S+.6 : disponibilités du patient. */
    public void definirDisponibilites(Disponibilitepatient dispo) {
        // À définir plus tard (US.P.S+.6) : enregistrement via DisponibiliteService.
    }

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(LocalDate dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public boolean isCguAcceptees() {
        return Boolean.TRUE.equals(cguAcceptees);
    }

    public void setCguAcceptees(boolean cguAcceptees) {
        this.cguAcceptees = cguAcceptees;
    }

    public String getAbonement() {
        return abonement;
    }

    public void setAbonement(String abonement) {
        this.abonement = abonement;
    }

    public String getMutuelle() {
        return mutuelle;
    }

    public void setMutuelle(String mutuelle) {
        this.mutuelle = mutuelle;
    }
}
