package com.doctopaslibre.mondocteur.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "utilisateur")
public class Utilisateur {
    @Id
    @Column(name = "code", nullable = false)
    private Integer id;

    @Size(max = 50)
    @Column(name = "coordonnees_banque", length = 50)
    private String coordonneesBanque;

    @Size(max = 50)
    @Column(name = "adressemail", length = 50)
    private String adressemail;

    @Size(max = 60)
    @Column(name = "mdp", length = 60)
    private String mdp;

    @Size(max = 50)
    @Column(name = "politique", length = 50)
    private String politique;

    @Size(max = 50)
    @Column(name = "numeropps", length = 50)
    private String numeropps;

    @Size(max = 50)
    @Column(name = "abonement", length = 50)
    private String abonement;

    @Size(max = 50)
    @Column(name = "numerocq", length = 50)
    private String numerocq;

    @Size(max = 50)
    @Column(name = "mutuelle", length = 50)
    private String mutuelle;

    @Size(max = 50)
    @Column(name = "role", length = 50)
    private String role;

    @Size(max = 50)
    @Column(name = "nom", length = 50)
    private String nom;

    @Size(max = 50)
    @Column(name = "prenom", length = 50)
    private String prenom;

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCoordonneesBanque() {
        return coordonneesBanque;
    }

    public void setCoordonneesBanque(String coordonneesBanque) {
        this.coordonneesBanque = coordonneesBanque;
    }

    public String getAdressemail() {
        return adressemail;
    }

    public void setAdressemail(String adressemail) {
        this.adressemail = adressemail;
    }

    public String getMdp() {
        return mdp;
    }

    public void setMdp(String mdp) {
        this.mdp = mdp;
    }

    public String getPolitique() {
        return politique;
    }

    public void setPolitique(String politique) {
        this.politique = politique;
    }

    public String getNumeropps() {
        return numeropps;
    }

    public void setNumeropps(String numeropps) {
        this.numeropps = numeropps;
    }

    public String getAbonement() {
        return abonement;
    }

    public void setAbonement(String abonement) {
        this.abonement = abonement;
    }

    public String getNumerocq() {
        return numerocq;
    }

    public void setNumerocq(String numerocq) {
        this.numerocq = numerocq;
    }

    public String getMutuelle() {
        return mutuelle;
    }

    public void setMutuelle(String mutuelle) {
        this.mutuelle = mutuelle;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

}