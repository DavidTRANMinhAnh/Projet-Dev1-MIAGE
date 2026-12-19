package com.doctopaslibre.mondocteur.entity;

import jakarta.persistence.*;

import com.doctopaslibre.mondocteur.model.StatutRdv;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "rendezvous")
public class Rendezvous {
    @Id
    @Column(name = "coderdv", nullable = false)
    private Integer id;

    @Size(max = 50)
    @Column(name = "note", length = 50)
    private String note;

    @Size(max = 50)
    @Column(name = "present", length = 50)
    private String present;

    @NotNull
    @Column(name = "dater", nullable = false)
    private LocalDate dater;

    @NotNull
    @Column(name = "heured", nullable = false)
    private LocalTime heured;

    @NotNull
    @Column(name = "duree", nullable = false)
    private Integer duree;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codelieu", nullable = false)
    private Lieu codelieu;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "code_personnelsante", nullable = false)
    private Utilisateur codePersonnelsante;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codespe", nullable = false)
    private Specialite codespe;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "code_patien", nullable = false)
    private Utilisateur codePatien;

    // US.P.S.9 : motif de la consultation
    @Size(max = 255)
    @Column(name = "motif", length = 255)
    private String motif;

    // US.P.S.9 : statut (vide en base = A_VENIR)
    @Enumerated(EnumType.STRING)
    @Column(name = "statut", length = 30)
    private StatutRdv statut;

    // ----- Méthodes du diagramme UML -----

    /** US.P.S.9 : une ligne de l'historique : date, praticien, motif et statut. */
    public String resume() {
        String date = "date inconnue";
        if (dater != null) {
            date = dater.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            if (heured != null) {
                date += " " + heured;
            }
        }
        String praticien = codePersonnelsante == null ? "praticien inconnu"
                : "Dr " + codePersonnelsante.getPrenom() + " " + codePersonnelsante.getNom();
        String motifTexte = (motif == null || motif.isBlank()) ? "motif non précisé" : motif;
        return date + " | " + praticien + " | " + motifTexte + " | " + libelleStatut();
    }

    /** US.P.S.9 : le statut en français, pour l'affichage. */
    public String libelleStatut() {
        return switch (getStatut()) {
            case TERMINE -> "terminé";
            case ANNULE_PAR_PATIENT -> "annulé par le patient";
            case ANNULE_PAR_MEDECIN -> "annulé par le médecin";
            case MANQUE -> "manqué";
            default -> "à venir";
        };
    }

    /** Un rendez-vous peut être annulé tant qu'il n'a pas commencé. */
    public boolean estAnnulable() {
        return dater != null && heured != null
                && java.time.LocalDateTime.of(dater, heured).isAfter(java.time.LocalDateTime.now());
    }

    /** US.P.S.10 : annulation. */
    public void annuler() {
        // À définir plus tard (US.P.S.10) : pas de colonne statut ; suppression ou statut à décider avec l'équipe.
    }

    /** Le patient s'est présenté (colonne texte en base). */
    public void marquerPresent() {
        this.present = "true";
    }

    /** Note du médecin sur le rendez-vous. */
    public void ajouterNote(String note) {
        this.note = note;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    /** A_VENIR si rien n'est enregistré en base. */
    public StatutRdv getStatut() {
        return statut == null ? StatutRdv.A_VENIR : statut;
    }

    /** Change le statut (null ignoré). Appelé plus tard par l'annulation (US.P.S.10). */
    public void setStatut(StatutRdv statut) {
        if (statut != null) {
            this.statut = statut;
        }
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getPresent() {
        return present;
    }

    public void setPresent(String present) {
        this.present = present;
    }

    public LocalDate getDater() {
        return dater;
    }

    public void setDater(LocalDate dater) {
        this.dater = dater;
    }

    public LocalTime getHeured() {
        return heured;
    }

    public void setHeured(LocalTime heured) {
        this.heured = heured;
    }

    public Integer getDuree() {
        return duree;
    }

    public void setDuree(Integer duree) {
        this.duree = duree;
    }

    public Lieu getCodelieu() {
        return codelieu;
    }

    public void setCodelieu(Lieu codelieu) {
        this.codelieu = codelieu;
    }

    public Utilisateur getCodePersonnelsante() {
        return codePersonnelsante;
    }

    public void setCodePersonnelsante(Utilisateur codePersonnelsante) {
        this.codePersonnelsante = codePersonnelsante;
    }

    public Specialite getCodespe() {
        return codespe;
    }

    public void setCodespe(Specialite codespe) {
        this.codespe = codespe;
    }

    public Utilisateur getCodePatien() {
        return codePatien;
    }

    public void setCodePatien(Utilisateur codePatien) {
        this.codePatien = codePatien;
    }

}