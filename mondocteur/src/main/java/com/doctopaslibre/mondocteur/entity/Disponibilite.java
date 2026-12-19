package com.doctopaslibre.mondocteur.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.doctopaslibre.mondocteur.model.Calendrier;

@Entity
@Table(name = "disponibilite")
public class Disponibilite {
    @Id
    @Column(name = "code", nullable = false)
    private Integer id;

    @Column(name = "dated")
    private LocalDate dated;

    @Size(max = 50)
    @Column(name = "joursemaine", length = 50)
    private String joursemaine;

    @Column(name = "heuredebut")
    private LocalTime heuredebut;

    @Column(name = "heurefin")
    private LocalTime heurefin;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codelieu", nullable = false)
    private Lieu codelieu;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "code_1", nullable = false)
    private Utilisateur code1;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codespe", nullable = false)
    private Specialite codespe;

    // ----- Méthodes du diagramme UML -----

    /** Le créneau tient-il entièrement dans cette disponibilité (bon jour, entre début et fin) ? */
    public boolean contient(Calendrier creneau) {
        if (creneau == null || heuredebut == null || heurefin == null || !memeJour(creneau.getDateR())) {
            return false;
        }
        return !creneau.getHeureD().isBefore(heuredebut) && !creneau.getHeureFin().isAfter(heurefin);
    }

    /** Découpe la disponibilité en créneaux de dureeMin minutes (vide si pas de date précise). */
    public List<Calendrier> genererCreneaux(int dureeMin) {
        List<Calendrier> creneaux = new ArrayList<>();
        if (dated == null || heuredebut == null || heurefin == null || dureeMin <= 0) {
            return creneaux;
        }
        LocalTime debut = heuredebut;
        // debut.plusMinutes(...).isAfter(debut) : arrêt si on passe minuit
        while (debut.plusMinutes(dureeMin).isAfter(debut) && !debut.plusMinutes(dureeMin).isAfter(heurefin)) {
            creneaux.add(new Calendrier(dated, debut, dureeMin));
            debut = debut.plusMinutes(dureeMin);
        }
        return creneaux;
    }

    // Date précise si elle existe, sinon jour de la semaine ("lundi"...)
    private boolean memeJour(LocalDate jour) {
        if (dated != null) {
            return dated.equals(jour);
        }
        return joursemaine != null
                && jour.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.FRENCH).equalsIgnoreCase(joursemaine);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public LocalDate getDated() {
        return dated;
    }

    public void setDated(LocalDate dated) {
        this.dated = dated;
    }

    public String getJoursemaine() {
        return joursemaine;
    }

    public void setJoursemaine(String joursemaine) {
        this.joursemaine = joursemaine;
    }

    public LocalTime getHeuredebut() {
        return heuredebut;
    }

    public void setHeuredebut(LocalTime heuredebut) {
        this.heuredebut = heuredebut;
    }

    public LocalTime getHeurefin() {
        return heurefin;
    }

    public void setHeurefin(LocalTime heurefin) {
        this.heurefin = heurefin;
    }

    public Lieu getCodelieu() {
        return codelieu;
    }

    public void setCodelieu(Lieu codelieu) {
        this.codelieu = codelieu;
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

}