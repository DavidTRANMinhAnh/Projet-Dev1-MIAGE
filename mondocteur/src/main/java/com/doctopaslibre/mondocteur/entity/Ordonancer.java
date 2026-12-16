package com.doctopaslibre.mondocteur.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "ordonancer")
public class Ordonancer {
    @EmbeddedId
    private OrdonancerId id;

    @MapsId("code")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "code", nullable = false)
    private Utilisateur code;

    @MapsId("id")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id", nullable = false)
    private Document id1;

    @MapsId("codemedica")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codemedica", nullable = false)
    private Medicament codemedica;

    @Size(max = 50)
    @Column(name = "posologie", length = 50)
    private String posologie;

    public OrdonancerId getId() {
        return id;
    }

    public void setId(OrdonancerId id) {
        this.id = id;
    }

    public Utilisateur getCode() {
        return code;
    }

    public void setCode(Utilisateur code) {
        this.code = code;
    }

    public Document getId1() {
        return id1;
    }

    public void setId1(Document id1) {
        this.id1 = id1;
    }

    public Medicament getCodemedica() {
        return codemedica;
    }

    public void setCodemedica(Medicament codemedica) {
        this.codemedica = codemedica;
    }

    public String getPosologie() {
        return posologie;
    }

    public void setPosologie(String posologie) {
        this.posologie = posologie;
    }

}