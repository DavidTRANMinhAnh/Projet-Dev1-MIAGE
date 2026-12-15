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
    @Size(max = 50)
    @Column(name = "coderdv", nullable = false, length = 50)
    private String coderdv;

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

    public String getCoderdv() {
        return coderdv;
    }

    public void setCoderdv(String coderdv) {
        this.coderdv = coderdv;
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

}