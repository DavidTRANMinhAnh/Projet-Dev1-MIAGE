package com.doctopaslibre.mondocteur.service.Specialite;

import com.doctopaslibre.mondocteur.entity.Medicament;
import com.doctopaslibre.mondocteur.repository.PrescritRepository;
import com.doctopaslibre.mondocteur.service.Specialite.StrategieRdv.StrategieRdv;
import org.springframework.stereotype.Service;


public abstract class Specialite extends com.doctopaslibre.mondocteur.entity.Specialite {

    private StrategieRdv strategieRdv;

    public Specialite(StrategieRdv strategieRdv) {
        this.strategieRdv = strategieRdv;
    }

}
