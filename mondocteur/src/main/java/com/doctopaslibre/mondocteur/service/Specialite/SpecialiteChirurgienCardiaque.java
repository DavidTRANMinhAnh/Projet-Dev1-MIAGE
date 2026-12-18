package com.doctopaslibre.mondocteur.service.Specialite;

import com.doctopaslibre.mondocteur.service.Specialite.StrategieRdv.StrategieMonoRdv;

public class SpecialiteChirurgienCardiaque extends Specialite{



    public SpecialiteChirurgienCardiaque() {
        super(new StrategieMonoRdv());
    }
}