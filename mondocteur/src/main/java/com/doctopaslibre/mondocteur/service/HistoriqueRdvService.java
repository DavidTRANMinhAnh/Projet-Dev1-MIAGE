package com.doctopaslibre.mondocteur.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.doctopaslibre.mondocteur.entity.Patient;
import com.doctopaslibre.mondocteur.entity.Rendezvous;
import com.doctopaslibre.mondocteur.repository.RendezvousRepository;
import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;

/**
 * US.P.S.9 : historique des rendez-vous du patient connecté (passés, à venir et annulés).
 * Un patient ne voit que ses propres rendez-vous : il est retrouvé par l'e-mail de sa connexion.
 */
@Service
public class HistoriqueRdvService {

    // Le plus récent d'abord ; le même jour, l'heure la plus tardive d'abord ; sans date à la fin
    private static final Comparator<Rendezvous> PLUS_RECENT_D_ABORD =
            Comparator.comparing(Rendezvous::getDater, Comparator.nullsFirst(Comparator.<java.time.LocalDate>naturalOrder()))
                    .thenComparing(Rendezvous::getHeured, Comparator.nullsFirst(Comparator.<java.time.LocalTime>naturalOrder()))
                    .reversed();

    private final RendezvousRepository rendezvousRepository;
    private final UtilisateurRepository utilisateurRepository;

    public HistoriqueRdvService(RendezvousRepository rendezvousRepository,
                                UtilisateurRepository utilisateurRepository) {
        this.rendezvousRepository = rendezvousRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    /** Rendez-vous du patient connecté, le plus récent d'abord (nouvelle liste à chaque appel). */
    public List<Rendezvous> historique(String email) {
        Patient patient = utilisateurRepository.findByAdressemailIgnoreCase(email)
                .filter(u -> u instanceof Patient)
                .map(u -> (Patient) u)
                .orElseThrow(() -> new IllegalArgumentException("Patient introuvable."));
        return rendezvousRepository.findByCodePatien(patient).stream()
                .sorted(PLUS_RECENT_D_ABORD)
                .toList();
    }
}
