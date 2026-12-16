package com.doctopaslibre.mondocteur.service;

import com.doctopaslibre.mondocteur.entity.Medicament;
import com.doctopaslibre.mondocteur.entity.Prescrit;
import com.doctopaslibre.mondocteur.entity.Specialite;
import com.doctopaslibre.mondocteur.repository.PrescritRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PrescriptionService {

    private final PrescritRepository prescritRepository;

    public PrescriptionService(PrescritRepository prescritRepository) {
        this.prescritRepository = prescritRepository;
    }

    public boolean peutPrescrire(String codeSpecialite, Medicament medicament) {
        List<Medicament> autorises = prescritRepository.findMedicamentsByCodeSpecialite(codeSpecialite);
        return autorises.contains(medicament);
    }

    public void  autoriserMedicament(Medicament medicament, Specialite spe){
        Prescrit p =new Prescrit();
        p.setCodemedica(medicament);
        p.setCodespe(spe);
        prescritRepository.save(p);
    }
}