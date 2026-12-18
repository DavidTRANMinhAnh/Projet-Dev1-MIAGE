package com.doctopaslibre.mondocteur.model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Créneau horaire : une date, une heure de début et une durée en minutes.
 *
 * Ce n'est pas une entité : aucune table ne lui correspond.
 * Il est utilisé par les disponibilités (contient) et par les rendez-vous.
 * À valider avec l'équipe, car RendezVous en a aussi besoin.
 */
public class Calendrier {

    // Date du créneau
    private LocalDate dateR;

    // Heure de début du créneau
    private LocalTime heureD;

    // Durée du créneau, en minutes
    private int duree;

    public Calendrier() {
    }

    public Calendrier(LocalDate dateR, LocalTime heureD, int duree) {
        this.dateR = dateR;
        this.heureD = heureD;
        this.duree = duree;
    }

    /**
     * Heure de fin du créneau = heure de début + durée.
     */
    public LocalTime getHeureFin() {
        return heureD.plusMinutes(duree);
    }

    // ----- Getters et setters -----

    public LocalDate getDateR() {
        return dateR;
    }

    public void setDateR(LocalDate dateR) {
        this.dateR = dateR;
    }

    public LocalTime getHeureD() {
        return heureD;
    }

    public void setHeureD(LocalTime heureD) {
        this.heureD = heureD;
    }

    public int getDuree() {
        return duree;
    }

    public void setDuree(int duree) {
        this.duree = duree;
    }
}
