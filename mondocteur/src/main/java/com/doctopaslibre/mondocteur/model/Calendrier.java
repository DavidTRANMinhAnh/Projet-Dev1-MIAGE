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

    /**
     * Indique si deux créneaux se chevauchent : même date, et chacun commence
     * avant que l'autre se termine. Deux créneaux qui se touchent
     * (10:00-10:30 puis 10:30-11:00) ne se chevauchent pas.
     */
    public boolean chevauche(Calendrier autre) {
        if (autre == null || !dateR.equals(autre.dateR)) {
            return false;
        }
        return heureD.isBefore(autre.getHeureFin()) && autre.heureD.isBefore(getHeureFin());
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
