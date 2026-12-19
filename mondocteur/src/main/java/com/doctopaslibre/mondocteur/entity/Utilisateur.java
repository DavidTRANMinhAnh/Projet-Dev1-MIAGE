package com.doctopaslibre.mondocteur.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.hibernate.annotations.DiscriminatorOptions;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.doctopaslibre.mondocteur.model.Role;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;

/**
 * Classe abstraite Utilisateur, reprise du prototype (Prototypes/src/doctopaslibre/modele/Utilisateur.java).
 * Sous-classes : Patient, Medecin, Moderateur, Laboratoire, Administrateur.
 *
 * Une seule table "utilisateur" : la colonne role indique la sous-classe.
 * insert = false : c'est le champ role qui écrit la colonne, ce qui permet à
 * l'administrateur de changer le rôle d'un compte.
 */
@Entity
@Table(name = "utilisateur")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "role", discriminatorType = DiscriminatorType.STRING, length = 50)
@DiscriminatorOptions(insert = false)
public abstract class Utilisateur {

    @Id
    @Column(name = "code", nullable = false)
    private Integer id;

    @Size(max = 50)
    @Column(name = "nom", length = 50)
    private String nom;

    @Size(max = 50)
    @Column(name = "prenom", length = 50)
    private String prenom;

    @Size(max = 50)
    @Column(name = "adressemail", length = 50)
    private String adressemail;

    // Empreinte BCrypt du mot de passe, jamais le mot de passe en clair
    @Size(max = 60)
    @Column(name = "mdp", length = 60)
    private String mdp;

    @Size(max = 50)
    @Column(name = "role", length = 50)
    private String role;

    // Token du prestataire de paiement, jamais les vraies coordonnées bancaires
    @Size(max = 50)
    @Column(name = "coordonnees_banque", length = 50)
    private String coordonneesBanque;

    // Numéro de sécurité sociale (à chiffrer en base, US.TECH.6)
    @Size(max = 50)
    @Column(name = "numerocq", length = 50)
    private String numerocq;

    /** Compte vide de la sous-classe qui correspond à ce rôle. */
    public static Utilisateur nouveau(Role role) {
        return switch (role) {
            case PATIENT -> new Patient();
            case MEDECIN -> new Medecin();
            case MODERATEUR -> new Moderateur();
            case LABORATOIRE -> new Laboratoire();
            case ADMINISTRATEUR -> new Administrateur();
        };
    }

    /** Préfixe de l'identifiant affiché (PAT, MED...). */
    protected abstract String prefixe();

    /** Identifiant affiché, comme dans le prototype (PAT-1, MED-1) ; le code reste un entier en base. */
    public String getIdentifiant() {
        return prefixe() + "-" + id;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getCoordonneesBanque() {
        return coordonneesBanque;
    }

    public void setCoordonneesBanque(String coordonneesBanque) {
        this.coordonneesBanque = coordonneesBanque;
    }

    public String getNumerocq() {
        return numerocq;
    }

    public void setNumerocq(String numerocq) {
        this.numerocq = numerocq;
    }

    // ----- Méthodes du diagramme UML -----

    /** US.U.NI.3 : vérifie l'email et le mot de passe saisis (la connexion web passe par Spring Security). */
    public boolean seConnecter(String adressemail, String mdp) {
        return adressemail != null && mdp != null && this.adressemail != null && this.mdp != null
                && this.adressemail.equalsIgnoreCase(adressemail.trim())
                && new BCryptPasswordEncoder().matches(mdp, this.mdp);
    }

    /** US.U.I.1 : déconnexion. */
    public void seDeconnecter() {
        // À définir plus tard (US.U.I.1) : la session est fermée par Spring Security (/logout).
    }

    /** US.U.NI.4 : mot de passe oublié. */
    public void reinitialiserMotDePasse() {
        // À définir plus tard (US.U.NI.4, hors sprint).
    }

    /** US.U.I.2 : modification du compte. */
    public void modifierCompte(String adressemail, String mdp) {
        // À définir plus tard (US.U.I.2) : vérifier dans un service que le nouvel email est libre
        // (UtilisateurRepository) et hacher le mot de passe avec le PasswordEncoder.
    }

    /** US.U.I.3 : double authentification. */
    public void activerDoubleAuthentification() {
        // À définir plus tard (US.U.I.3, hors sprint).
    }

    /** US.P.S+.2 / US.M.5 : coordonnées bancaires. */
    public void renseignerCoordonneesBancaires(String coordonnees) {
        // À définir plus tard (US.TECH.3) : le prestataire de paiement reçoit les coordonnées
        // et renvoie un token ; seul ce token est enregistré dans coordonneesBanque.
    }

    /** Association "écrit" : ajoute un document écrit par l'utilisateur. */
    public void ecrireDocument(Document doc) {
        // À définir plus tard : enregistrer une ligne Ecrire (EcrireRepository) dans un service.
    }

    /** Association "partage" : partage un document avec un autre utilisateur. */
    public void partagerDocument(Document doc, Utilisateur destinataire) {
        // À définir plus tard : contrôle des droits puis ligne Partager (PartagerRepository) dans un service.
    }

    /** Documents écrits et partagés. */
    public List<Document> consulterDocuments() {
        // À définir plus tard : lecture via EcrireRepository et PartagerRepository dans un service.
        return new ArrayList<>();
    }

    // Le mot de passe n'apparaît jamais dans toString (prototype)
    @Override
    public String toString() {
        return role + "{code=" + id + ", nom=" + nom + ", prenom=" + prenom + ", adressemail=" + adressemail + '}';
    }

    // Deux comptes sont égaux s'ils ont le même code (prototype)
    @Override
    public boolean equals(Object obj) {
        return obj instanceof Utilisateur u && id != null && Objects.equals(id, u.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

}
