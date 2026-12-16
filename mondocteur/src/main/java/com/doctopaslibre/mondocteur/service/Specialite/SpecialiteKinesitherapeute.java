package com.doctopaslibre.mondocteur.service.Specialite;

import com.doctopaslibre.mondocteur.service.Specialite.StrategieRdv.StrategieMultiRdv;

public class SpecialiteKinesitherapeute extends Specialite{



    public SpecialiteKinesitherapeute() {
        super(new StrategieMultiRdv());
    }
}
