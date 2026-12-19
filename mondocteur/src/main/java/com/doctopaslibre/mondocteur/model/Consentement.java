package com.doctopaslibre.mondocteur.model;

import java.time.LocalDateTime;

/**
 * Consentement (US.P.S.2 et US.P.S.3), repris du prototype.
 * Un consentement par usage, jamais coché par défaut, horodaté, retirable.
 *
 * Ce n'est pas une entité : aucune table ne lui correspond pour l'instant.
 */
public class Consentement {

    public static final String USAGE_DONNEES_SANTE = "DONNEES_SANTE";
    public static final String USAGE_SECU_MUTUELLE = "SECU_MUTUELLE";
    public static final String USAGE_LOCALISATION = "LOCALISATION";

    private final String usage;
    private boolean accepte;
    // Date du dernier changement (acceptation ou retrait)
    private LocalDateTime date;

    public Consentement(String usage, boolean accepte) {
        this.usage = usage;
        this.accepte = accepte;
        this.date = LocalDateTime.now();
    }

    /** Accepte ou retire le consentement, en mettant à jour la date. */
    public void changer(boolean accepte) {
        this.accepte = accepte;
        this.date = LocalDateTime.now();
    }

    public String getUsage() {
        return usage;
    }

    public boolean isAccepte() {
        return accepte;
    }

    public LocalDateTime getDate() {
        return date;
    }
}
