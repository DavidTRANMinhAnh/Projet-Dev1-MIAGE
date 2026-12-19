package com.doctopaslibre.mondocteur.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "pratique")
public class Pratique {
    @EmbeddedId
    private PratiqueId id;

    @MapsId("code")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "code", nullable = false)
    private Utilisateur code;

    @MapsId("codespe")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codespe", nullable = false)
    private Specialite codespe;

    @Size(max = 50)
    @Column(name = "premium", length = 50)
    private String premium;

    @Size(max = 50)
    @Column(name = "honoraire", length = 50)
    private String honoraire;

    @Size(max = 50)
    @Column(name = "referancer", length = 50)
    private String referancer;

    // ----- Méthodes du diagramme UML -----

    /** US.M.2 : change l'honoraire de cette spécialité (colonne texte en base). */
    public void modifierHonoraire(double honoraire) {
        this.honoraire = String.valueOf(honoraire);
    }

    /** US.M.7 : mise en avant sponsorisée. */
    public void activerPremium() {
        this.premium = "true";
    }

    /** US.M.7 */
    public void desactiverPremium() {
        this.premium = "false";
    }

    public PratiqueId getId() {
        return id;
    }

    public void setId(PratiqueId id) {
        this.id = id;
    }

    public Utilisateur getCode() {
        return code;
    }

    public void setCode(Utilisateur code) {
        this.code = code;
    }

    public Specialite getCodespe() {
        return codespe;
    }

    public void setCodespe(Specialite codespe) {
        this.codespe = codespe;
    }

    public String getPremium() {
        return premium;
    }

    public void setPremium(String premium) {
        this.premium = premium;
    }

    public String getHonoraire() {
        return honoraire;
    }

    public void setHonoraire(String honoraire) {
        this.honoraire = honoraire;
    }

    public String getReferancer() {
        return referancer;
    }

    public void setReferancer(String referancer) {
        this.referancer = referancer;
    }

}