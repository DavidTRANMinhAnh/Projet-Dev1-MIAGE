package com.doctopaslibre.mondocteur.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "disponibilitepatient")
public class Disponibilitepatient {
    @Id
    @Column(name = "code", nullable = false)
    private Integer id;

    @Column(name = "dated")
    private LocalDate dated;

    @Size(max = 50)
    @Column(name = "joursemaine", length = 50)
    private String joursemaine;

    @Column(name = "heuredebut")
    private LocalTime heuredebut;

    @Column(name = "heurefin")
    private LocalTime heurefin;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "code_1", nullable = false)
    private Utilisateur code1;

    /** Le créneau tient-il entièrement dans cette disponibilité du patient ? (diagramme UML) */
    public boolean contient(com.doctopaslibre.mondocteur.model.Calendrier creneau) {
        if (creneau == null || heuredebut == null || heurefin == null) {
            return false;
        }
        boolean memeJour = dated != null
                ? dated.equals(creneau.getDateR())
                : joursemaine != null && creneau.getDateR().getDayOfWeek()
                        .getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.FRENCH)
                        .equalsIgnoreCase(joursemaine);
        return memeJour && !creneau.getHeureD().isBefore(heuredebut) && !creneau.getHeureFin().isAfter(heurefin);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public LocalDate getDated() {
        return dated;
    }

    public void setDated(LocalDate dated) {
        this.dated = dated;
    }

    public String getJoursemaine() {
        return joursemaine;
    }

    public void setJoursemaine(String joursemaine) {
        this.joursemaine = joursemaine;
    }

    public LocalTime getHeuredebut() {
        return heuredebut;
    }

    public void setHeuredebut(LocalTime heuredebut) {
        this.heuredebut = heuredebut;
    }

    public LocalTime getHeurefin() {
        return heurefin;
    }

    public void setHeurefin(LocalTime heurefin) {
        this.heurefin = heurefin;
    }

    public Utilisateur getCode1() {
        return code1;
    }

    public void setCode1(Utilisateur code1) {
        this.code1 = code1;
    }

}