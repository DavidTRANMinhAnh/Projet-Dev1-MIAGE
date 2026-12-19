package com.doctopaslibre.mondocteur.model;

/**
 * Statut d'un rendez-vous (US.P.S.9), repris du prototype (RendezVous.StatutRdv).
 * Stocké en texte dans la colonne rendezvous.statut (vide = A_VENIR).
 */
public enum StatutRdv {
    A_VENIR,            // Le rendez-vous n'a pas encore eu lieu (valeur de départ).
    TERMINE,            // Le rendez-vous a eu lieu.
    ANNULE_PAR_PATIENT, // Le patient a annulé.
    ANNULE_PAR_MEDECIN, // Le médecin a annulé.
    MANQUE              // Le patient ne s'est pas présenté.
}
