package com.doctopaslibre.mondocteur.service.Specialite;

import com.doctopaslibre.mondocteur.service.Specialite.StrategieRdv.StrategieMonoRdv;

public class SpecialiteCardiologue extends Specialite{



    public SpecialiteCardiologue() {
        super(new StrategieMonoRdv());
    }
}
