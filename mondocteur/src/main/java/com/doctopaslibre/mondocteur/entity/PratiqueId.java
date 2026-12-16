package com.doctopaslibre.mondocteur.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class PratiqueId implements Serializable {
    @Serial
    private static final long serialVersionUID = -6642655906348817833L;
    @NotNull
    @Column(name = "code", nullable = false)
    private Integer code;

    @NotNull
    @Column(name = "codespe", nullable = false)
    private Integer codespe;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public Integer getCodespe() {
        return codespe;
    }

    public void setCodespe(Integer codespe) {
        this.codespe = codespe;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PratiqueId entity = (PratiqueId) o;
        return Objects.equals(this.code, entity.code) &&
                Objects.equals(this.codespe, entity.codespe);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code, codespe);
    }
}