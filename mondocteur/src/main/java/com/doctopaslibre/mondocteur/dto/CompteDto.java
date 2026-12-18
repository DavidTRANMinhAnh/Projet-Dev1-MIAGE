package com.doctopaslibre.mondocteur.dto;

import java.time.LocalDate;

import com.doctopaslibre.mondocteur.entity.Laboratoire;
import com.doctopaslibre.mondocteur.entity.Medecin;
import com.doctopaslibre.mondocteur.entity.Patient;
import com.doctopaslibre.mondocteur.entity.Utilisateur;

/**
 * DTO du formulaire "Modifier un compte" de l'administrateur (admin/utilisateur.html).
 *
 * Utilisateur est abstraite : Spring ne peut pas la créer à partir du formulaire,
 * d'où ce DTO. Il réunit les champs de toutes les sous-classes ; le service ne recopie
 * que ceux qui existent pour le rôle du compte (abonnement et mutuelle : patient,
 * n° RPPS : médecin, raison sociale : laboratoire). id et role servent seulement à l'affichage.
 */
public class CompteDto {

    private Integer id;
    private String role;
    private String prenom;
    private String nom;
    private String adressemail;
    private String numerocq;
    private String abonement;
    private String mutuelle;
    private String numeroRpps;
    private String raisonSociale;
    // Affichage seulement (patient) : jamais recopiée depuis le formulaire
    private LocalDate dateNaissance;

    /** Formulaire pré-rempli avec les informations du compte. */
    public static CompteDto depuis(Utilisateur compte) {
        CompteDto dto = new CompteDto();
        dto.id = compte.getId();
        dto.role = compte.getRole();
        dto.prenom = compte.getPrenom();
        dto.nom = compte.getNom();
        dto.adressemail = compte.getAdressemail();
        dto.numerocq = compte.getNumerocq();
        if (compte instanceof Patient patient) {
            dto.abonement = patient.getAbonement();
            dto.mutuelle = patient.getMutuelle();
            dto.dateNaissance = patient.getDateNaissance();
        } else if (compte instanceof Medecin medecin) {
            dto.numeroRpps = medecin.getNumeroRpps();
        } else if (compte instanceof Laboratoire laboratoire) {
            dto.raisonSociale = laboratoire.getRaisonSociale();
        }
        return dto;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getAdressemail() {
        return adressemail;
    }

    public void setAdressemail(String adressemail) {
        this.adressemail = adressemail;
    }

    public String getNumerocq() {
        return numerocq;
    }

    public void setNumerocq(String numerocq) {
        this.numerocq = numerocq;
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

    public String getNumeroRpps() {
        return numeroRpps;
    }

    public void setNumeroRpps(String numeroRpps) {
        this.numeroRpps = numeroRpps;
    }

    public String getRaisonSociale() {
        return raisonSociale;
    }

    public void setRaisonSociale(String raisonSociale) {
        this.raisonSociale = raisonSociale;
    }

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(LocalDate dateNaissance) {
        this.dateNaissance = dateNaissance;
    }
}
