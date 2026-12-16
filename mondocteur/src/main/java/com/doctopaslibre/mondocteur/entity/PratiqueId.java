package com.doctopaslibre.mondocteur.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class PratiqueId implements Serializable {
    @Serial
    private static final long serialVersionUID = 3443083661442400626L;
    @Size(max = 50)
    @NotNull
    @Column(name = "code", nullable = false, length = 50)
    private String code;

    @Size(max = 50)
    @NotNull
    @Column(name = "codespe", nullable = false, length = 50)
    private String codespe;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getCodespe() {
        return codespe;
    }

    public void setCodespe(String codespe) {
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