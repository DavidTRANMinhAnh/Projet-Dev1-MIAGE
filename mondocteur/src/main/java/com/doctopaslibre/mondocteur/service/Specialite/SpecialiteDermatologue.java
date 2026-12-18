package com.doctopaslibre.mondocteur.service.Specialite;

import com.doctopaslibre.mondocteur.service.Specialite.StrategieRdv.StrategieMonoRdv;

public class SpecialiteDermatologue extends Specialite{



    public SpecialiteDermatologue() {
        super(new StrategieMonoRdv());
    }
}
