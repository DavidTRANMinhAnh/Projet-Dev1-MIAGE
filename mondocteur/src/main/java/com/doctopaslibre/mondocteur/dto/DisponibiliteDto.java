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
 * Il correspond à l'entité Disponibilitepatient (table "disponibilitepatient") :
 * code, dated, joursemaine, heuredebut, heurefin, code_1 (le patient).
 */
public class DisponibiliteDto {

    /**
     * Identifiant du créneau (colonne "code").
     * Vide pour un nouveau créneau ; le service calcule alors le code suivant (plus grand code + 1).
     */
    private Integer code;

    /**
     * Date précise du créneau (facultative).
     * Le format ISO "yyyy-MM-dd" est celui envoyé par un champ <input type="date">.
     */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateD;

    /**
     * Jour de la semaine du créneau (ex. "Lundi"), pour un créneau qui se répète
     * chaque semaine. Facultatif.
     */
    private String jourSemaine;

    /**
     * Heure de début du créneau (obligatoire).
     * Le format "HH:mm" est celui envoyé par un champ <input type="time">.
     */
    @NotNull(message = "L'heure de début est obligatoire")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime heureDebut;

    /**
     * Heure de fin du créneau (obligatoire).
     * La vérification "heure de fin après heure de début" est faite dans le service.
     */
    @NotNull(message = "L'heure de fin est obligatoire")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime heureFin;

    /**
     * Code du patient Santé+ à qui appartient ce créneau (colonne "code_1").
     * En attendant l'authentification, il est saisi dans le formulaire.
     */
    @NotNull(message = "Le code patient est obligatoire")
    private Integer codePatient;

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

    public LocalDate getDateD() {
        return dateD;
    }

    public void setDateD(LocalDate dateD) {
        this.dateD = dateD;
    }

    public String getJourSemaine() {
        return jourSemaine;
    }

    public void setJourSemaine(String jourSemaine) {
        this.jourSemaine = jourSemaine;
    }

    public LocalTime getHeureDebut() {
        return heureDebut;
    }

    public void setHeureDebut(LocalTime heureDebut) {
        this.heureDebut = heureDebut;
    }

    public LocalTime getHeureFin() {
        return heureFin;
    }

    public void setHeureFin(LocalTime heureFin) {
        this.heureFin = heureFin;
    }

    public Integer getCodePatient() {
        return codePatient;
    }

    public void setCodePatient(Integer codePatient) {
        this.codePatient = codePatient;
    }
}
