package com.doctopaslibre.mondocteur.entity;

import jakarta.persistence.*;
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