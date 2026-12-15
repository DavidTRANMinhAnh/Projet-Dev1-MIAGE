package com.doctopaslibre.mondocteur.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "specialite")
public class Specialite {
    @Id
    @Size(max = 50)
    @Column(name = "codespe", nullable = false, length = 50)
    private String codespe;

    @Size(max = 50)
    @Column(name = "nom", length = 50)
    private String nom;

    @Column(name = "capacitemax")
    private Integer capacitemax;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "coderdv", nullable = false)
    private Rendezvous coderdv;

    public String getCodespe() {
        return codespe;
    }

    public void setCodespe(String codespe) {
        this.codespe = codespe;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Integer getCapacitemax() {
        return capacitemax;
    }

    public void setCapacitemax(Integer capacitemax) {
        this.capacitemax = capacitemax;
    }

    public Rendezvous getCoderdv() {
        return coderdv;
    }

    public void setCoderdv(Rendezvous coderdv) {
        this.coderdv = coderdv;
    }

}