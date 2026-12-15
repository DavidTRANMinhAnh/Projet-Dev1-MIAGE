package com.doctopaslibre.mondocteur.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "diplomer")
public class Diplomer {
    @EmbeddedId
    private DiplomerId id;

    @MapsId("code")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "code", nullable = false)
    private Utilisateur code;

    @MapsId("id")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id", nullable = false)
    private Document id1;

    public DiplomerId getId() {
        return id;
    }

    public void setId(DiplomerId id) {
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

}