package com.doctopaslibre.mondocteur.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "recomendation")
public class Recomendation {
    @Id
    @Size(max = 50)
    @Column(name = "code", nullable = false, length = 50)
    private String code;

    @Size(max = 50)
    @Column(name = "description", length = 50)
    private String description;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "code_1", nullable = false)
    private Utilisateur code1;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codespe", nullable = false)
    private Specialite codespe;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "coderdv", nullable = false)
    private Rendezvous coderdv;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Utilisateur getCode1() {
        return code1;
    }

    public void setCode1(Utilisateur code1) {
        this.code1 = code1;
    }

    public Specialite getCodespe() {
        return codespe;
    }

    public void setCodespe(Specialite codespe) {
        this.codespe = codespe;
    }

    public Rendezvous getCoderdv() {
        return coderdv;
    }

    public void setCoderdv(Rendezvous coderdv) {
        this.coderdv = coderdv;
    }

}