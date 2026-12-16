package com.doctopaslibre.mondocteur.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class PrescritId implements Serializable {
    @Serial
    private static final long serialVersionUID = -4185837193465718740L;
    @Size(max = 50)
    @NotNull
    @Column(name = "codespe", nullable = false, length = 50)
    private String codespe;

    @Size(max = 50)
    @NotNull
    @Column(name = "codemedica", nullable = false, length = 50)
    private String codemedica;

    public String getCodespe() {
        return codespe;
    }

    public void setCodespe(String codespe) {
        this.codespe = codespe;
    }

    public String getCodemedica() {
        return codemedica;
    }

    public void setCodemedica(String codemedica) {
        this.codemedica = codemedica;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PrescritId entity = (PrescritId) o;
        return Objects.equals(this.codespe, entity.codespe) &&
                Objects.equals(this.codemedica, entity.codemedica);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codespe, codemedica);
    }
}