package com.doctopaslibre.mondocteur.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "prescrit")
public class Prescrit {
    @EmbeddedId
    private PrescritId id;

    @MapsId("codespe")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codespe", nullable = false)
    private Specialite codespe;

    @MapsId("codemedica")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codemedica", nullable = false)
    private Medicament codemedica;

    public PrescritId getId() {
        return id;
    }

    public void setId(PrescritId id) {
        this.id = id;
    }

    public Specialite getCodespe() {
        return codespe;
    }

    public void setCodespe(Specialite codespe) {
        this.codespe = codespe;
    }

    public Medicament getCodemedica() {
        return codemedica;
    }

    public void setCodemedica(Medicament codemedica) {
        this.codemedica = codemedica;
    }

}