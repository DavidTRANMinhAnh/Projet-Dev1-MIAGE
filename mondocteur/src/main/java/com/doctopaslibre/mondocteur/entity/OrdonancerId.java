package com.doctopaslibre.mondocteur.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class OrdonancerId implements Serializable {
    @Serial
    private static final long serialVersionUID = 1471404635525394665L;
    @Size(max = 50)
    @NotNull
    @Column(name = "code", nullable = false, length = 50)
    private String code;

    @Size(max = 50)
    @NotNull
    @Column(name = "id", nullable = false, length = 50)
    private String id;

    @Size(max = 50)
    @NotNull
    @Column(name = "codemedica", nullable = false, length = 50)
    private String codemedica;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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