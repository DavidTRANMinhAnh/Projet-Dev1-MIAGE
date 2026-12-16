package com.doctopaslibre.mondocteur.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class OrdonancerId implements Serializable {
    @Serial
    private static final long serialVersionUID = 8013208127235205795L;
    @NotNull
    @Column(name = "code", nullable = false)
    private Integer code;

    @NotNull
    @Column(name = "id", nullable = false)
    private Integer id;

    @NotNull
    @Column(name = "codemedica", nullable = false)
    private Integer codemedica;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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
        OrdonancerId entity = (OrdonancerId) o;
        return Objects.equals(this.code, entity.code) &&
                Objects.equals(this.id, entity.id) &&
                Objects.equals(this.codemedica, entity.codemedica);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code, id, codemedica);
    }
}