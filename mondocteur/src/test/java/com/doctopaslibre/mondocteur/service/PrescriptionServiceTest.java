package com.doctopaslibre.mondocteur.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import com.doctopaslibre.mondocteur.entity.Medicament;
import com.doctopaslibre.mondocteur.entity.Prescrit;
import com.doctopaslibre.mondocteur.entity.Specialite;
import com.doctopaslibre.mondocteur.repository.PrescritRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

    @ExtendWith(MockitoExtension.class)
    class PrescriptionServiceTest {

        @Mock
        private PrescritRepository prescritRepository;

        @InjectMocks
        private PrescriptionService prescriptionService;

        private Specialite cardio;
        private Specialite dermato;
        private Medicament doliprane;
        private Medicament autreMedicament;

        @BeforeEach
        void setUp() {
            cardio = new Specialite();
            cardio.setId(1);

            dermato = new Specialite();
            dermato.setId(2);

            doliprane = new Medicament();
            doliprane.setId(10);

            autreMedicament = new Medicament();
            autreMedicament.setId(99);
        }

        @Test
        void peutPrescrire_devraitRetournerTrueSiMedicamentAutorisePourLaSpecialite() {
            Prescrit p = new Prescrit();
            p.setCodespe(cardio);
            p.setCodemedica(doliprane);

            when(prescritRepository.findAll()).thenReturn(List.of(p));

            boolean resultat = prescriptionService.peutPrescrire(1, doliprane);

            assertTrue(resultat);
            verify(prescritRepository, times(1)).findAll();
        }

        @Test
        void peutPrescrire_devraitRetournerFalseSiMedicamentHorsSpecialite() {
            Prescrit p = new Prescrit();
            p.setCodespe(cardio);
            p.setCodemedica(doliprane);

            when(prescritRepository.findAll()).thenReturn(List.of(p));

            boolean resultat = prescriptionService.peutPrescrire(1, autreMedicament);

            assertFalse(resultat);
        }

        @Test
        void autoriserMedicament_devraitEnregistrerUnPrescritAvecBonnesEntites() {
            prescriptionService.autoriserMedicament(doliprane, dermato);

            ArgumentCaptor<Prescrit> captor = ArgumentCaptor.forClass(Prescrit.class);
            verify(prescritRepository, times(1)).save(captor.capture());

            Prescrit sauvegarde = captor.getValue();
            assertEquals(doliprane, sauvegarde.getCodemedica());
            assertEquals(dermato, sauvegarde.getCodespe());
        }
    }
