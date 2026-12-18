package com.doctopaslibre.mondocteur.service.Specialite;

import com.doctopaslibre.mondocteur.service.Specialite.StrategieRdv.StrategieMonoRdv;

public class SpecialiteChirurgienOrthopedique extends Specialite{



    public SpecialiteChirurgienOrthopedique() {
        super(new StrategieMonoRdv());
    }
}
