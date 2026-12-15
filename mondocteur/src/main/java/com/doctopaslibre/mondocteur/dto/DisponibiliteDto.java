package com.doctopaslibre.mondocteur.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotNull;

/**
 * DTO (Data Transfer Object) d'un créneau de disponibilité d'un patient Santé+.
 *
 * Un DTO sert uniquement à transporter les données entre le formulaire HTML
 * (page Thymeleaf) et le contrôleur. Il ne contient aucune logique métier.
 *
 * Les noms des champs reprennent les colonnes de la table "disponibilitepatient"
 * de la base Supabase (code, dated, joursemaine, heuredebut, heurefin, codepatient).
 */
public class DisponibiliteDto {

    /**
     * Identifiant du créneau (colonne "code").
     * Il est attribué par la base : il reste vide tant que le créneau n'est pas enregistré.
     */
    private Integer code;

    /**
     * Date précise du créneau (facultative).
     * Le format ISO "yyyy-MM-dd" est celui envoyé par un champ <input type="date">.
     */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dated;

    /**
     * Jour de la semaine du créneau (ex. "Lundi"), pour un créneau qui se répète
     * chaque semaine. Facultatif.
     */
    private String joursemaine;

    /**
     * Heure de début du créneau (obligatoire).
     * Le format "HH:mm" est celui envoyé par un champ <input type="time">.
     */
    @NotNull(message = "L'heure de début est obligatoire")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime heuredebut;

    /**
     * Heure de fin du créneau (obligatoire).
     * La vérification "heure de fin après heure de début" est faite dans le service.
     */
    @NotNull(message = "L'heure de fin est obligatoire")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime heurefin;

    /**
     * Code du patient Santé+ à qui appartient ce créneau (colonne "codepatient").
     * Facultatif pour l'instant : il sera rempli avec le patient connecté
     * quand l'authentification sera en place.
     */
    private Integer codepatient;

    /**
     * Constructeur vide : obligatoire pour que Spring puisse créer l'objet
     * et le remplir avec les valeurs du formulaire.
     */
    public DisponibiliteDto() {
    }

    // ----- Getters et setters (utilisés par Spring et Thymeleaf) -----

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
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

    public Integer getCodepatient() {
        return codepatient;
    }

    public void setCodepatient(Integer codepatient) {
        this.codepatient = codepatient;
    }
}
