package com.doctopaslibre.mondocteur.service.Specialite;

import com.doctopaslibre.mondocteur.service.Specialite.StrategieRdv.StrategieMultiRdv;

public class Specialitekinesitherapeute extends Specialite{



    public Specialitekinesitherapeute() {
        super(new StrategieMultiRdv());
    }
}
