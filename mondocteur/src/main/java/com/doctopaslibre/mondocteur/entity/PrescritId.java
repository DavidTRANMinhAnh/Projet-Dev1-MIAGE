package com.doctopaslibre.mondocteur.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class PrescritId implements Serializable {
    @Serial
    private static final long serialVersionUID = -4346079656807586292L;
    @NotNull
    @Column(name = "codespe", nullable = false)
    private Integer codespe;

    @NotNull
    @Column(name = "codemedica", nullable = false)
    private Integer codemedica;

    public Integer getCodespe() {
        return codespe;
    }

    public void setCodespe(Integer codespe) {
        this.codespe = codespe;
    }

    public Integer getCodemedica() {
        return codemedica;
    }

    public void setCodemedica(Integer codemedica) {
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