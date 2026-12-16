package com.doctopaslibre.mondocteur.service.Specialite;

import com.doctopaslibre.mondocteur.service.Specialite.StrategieRdv.StrategieRdv;

public abstract class Specialite {

    private StrategieRdv strategieRdv;

    public Specialite(StrategieRdv strategieRdv) {
        this.strategieRdv = strategieRdv;
    }
}
