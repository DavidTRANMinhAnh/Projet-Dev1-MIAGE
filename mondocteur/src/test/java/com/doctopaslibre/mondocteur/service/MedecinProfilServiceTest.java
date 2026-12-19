package com.doctopaslibre.mondocteur.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.doctopaslibre.mondocteur.entity.Medecin;
import com.doctopaslibre.mondocteur.entity.Patient;
import com.doctopaslibre.mondocteur.model.TypeAnnulation;
import com.doctopaslibre.mondocteur.model.TypeChirurgie;
import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;

/**
 * US.M.3 (politique d'annulation) et US.SP.CHIR.1 (types de chirurgie) :
 * mêmes critères que AppTestModeration et AppTestChirurgieHistorique du prototype.
 */
@ExtendWith(MockitoExtension.class)
class MedecinProfilServiceTest {

    private static final String EMAIL = "dr.martin@mail.fr";

    @Mock private UtilisateurRepository utilisateurRepository;

    private MedecinProfilService service;
    private Medecin martin;

    @BeforeEach
    void setUp() {
        service = new MedecinProfilService(utilisateurRepository);
        martin = medecin("Martin", "Paul");
    }

    private static Medecin medecin(String nom, String prenom) {
        Medecin m = new Medecin();
        m.setNom(nom);
        m.setPrenom(prenom);
        return m;
    }

    private void connecte() {
        when(utilisateurRepository.findByAdressemailIgnoreCase(EMAIL)).thenReturn(Optional.of(martin));
    }

    // ===================== US.M.3 =====================

    @Test
    void pasDeRegleAuDepart() {
        assertEquals(TypeAnnulation.AUCUNE, martin.getTypeAnnulation());
        assertNull(martin.getPolitique());
        assertFalse(martin.politiqueEstAppliquee(1));
    }

    @Test
    void blocageAvecUnDelaiPrecis() {
        connecte();
        service.definirPolitiqueAnnulation(TypeAnnulation.BLOCAGE, 24, EMAIL);

        assertEquals(TypeAnnulation.BLOCAGE, martin.getTypeAnnulation());
        assertEquals(24, martin.getDelaiAnnulationHeures());
        assertEquals("Blocage de la réservation en ligne si annulation moins de 24 h avant le rendez-vous : il faudra appeler le médecin",
                martin.getPolitique());
        assertTrue(martin.politiqueEstAppliquee(10));
        assertFalse(martin.politiqueEstAppliquee(30));
        assertFalse(martin.politiqueEstAppliquee(24)); // 24 h pile : non appliquée
        assertNull(martin.courrierFactureSeanceDue(new Patient(), 10));
        verify(utilisateurRepository).save(martin);
    }

    @Test
    void seanceDueAvecCourrierDeFacture() {
        connecte();
        service.definirPolitiqueAnnulation(TypeAnnulation.BLOCAGE, 24, EMAIL);
        service.definirPolitiqueAnnulation(TypeAnnulation.SEANCE_DUE, 48, EMAIL);

        assertEquals(TypeAnnulation.SEANCE_DUE, martin.getTypeAnnulation());
        assertEquals(48, martin.getDelaiAnnulationHeures());
        assertTrue(martin.getPolitique().contains("48 h") && martin.getPolitique().contains("facture")
                && martin.getPolitique().contains("aucun paiement"));

        Patient camille = new Patient();
        camille.setAdressemail("camille@mail.fr");
        camille.setPrenom("Camille");
        camille.setNom("Durand");
        String courrier = martin.courrierFactureSeanceDue(camille, 10);
        assertNotNull(courrier);
        assertTrue(courrier.contains("camille@mail.fr") && courrier.contains("Facture") && courrier.contains("Dr Martin"));
        assertNull(martin.courrierFactureSeanceDue(camille, 60)); // annulation assez tôt
        assertNull(martin.courrierFactureSeanceDue(null, 10));    // pas de patient
    }

    @Test
    void typeVideAucuneOuDelaiNegatifDonnentUneErreurEtNeChangentRien() {
        connecte();
        service.definirPolitiqueAnnulation(TypeAnnulation.SEANCE_DUE, 48, EMAIL);

        assertThrows(IllegalArgumentException.class, () -> service.definirPolitiqueAnnulation(null, 10, EMAIL));
        assertThrows(IllegalArgumentException.class, () -> service.definirPolitiqueAnnulation(TypeAnnulation.AUCUNE, 10, EMAIL));
        assertThrows(IllegalArgumentException.class, () -> service.definirPolitiqueAnnulation(TypeAnnulation.BLOCAGE, -5, EMAIL));
        assertThrows(IllegalArgumentException.class, () -> service.definirPolitiqueAnnulation(TypeAnnulation.BLOCAGE, null, EMAIL));

        assertEquals(TypeAnnulation.SEANCE_DUE, martin.getTypeAnnulation());
        assertEquals(48, martin.getDelaiAnnulationHeures());
    }

    @Test
    void laRegleDuPrototypeIgnoreAussiLesValeursInvalides() {
        martin.definirPolitiqueAnnulation(TypeAnnulation.SEANCE_DUE, 48);
        martin.definirPolitiqueAnnulation(null, 10);
        martin.definirPolitiqueAnnulation(TypeAnnulation.AUCUNE, 10);
        martin.definirPolitiqueAnnulation(TypeAnnulation.BLOCAGE, -5);

        assertEquals(TypeAnnulation.SEANCE_DUE, martin.getTypeAnnulation());
        assertEquals(48, martin.getDelaiAnnulationHeures());
    }

    @Test
    void unAutreCompteQuUnMedecinEstRefuse() {
        when(utilisateurRepository.findByAdressemailIgnoreCase(EMAIL)).thenReturn(Optional.of(new Patient()));

        assertThrows(IllegalArgumentException.class,
                () -> service.definirPolitiqueAnnulation(TypeAnnulation.BLOCAGE, 24, EMAIL));
        verify(utilisateurRepository, never()).save(any());
    }

    // ===================== US.SP.CHIR.1 =====================

    @Test
    void choixDesTypesDeChirurgie() {
        connecte();
        assertTrue(martin.getTypesChirurgie().isEmpty());

        service.definirTypesChirurgie(List.of(TypeChirurgie.CARDIAQUE), EMAIL);
        assertTrue(martin.estReferenceEn(TypeChirurgie.CARDIAQUE));
        assertFalse(martin.estReferenceEn(TypeChirurgie.ORTHOPEDIQUE));

        service.definirTypesChirurgie(List.of(TypeChirurgie.ORTHOPEDIQUE, TypeChirurgie.CARDIAQUE), EMAIL);
        assertEquals(2, martin.getTypesChirurgie().size());

        service.definirTypesChirurgie(List.of(TypeChirurgie.ORTHOPEDIQUE), EMAIL); // remplace l'ancien choix
        assertTrue(martin.estReferenceEn(TypeChirurgie.ORTHOPEDIQUE));
        assertFalse(martin.estReferenceEn(TypeChirurgie.CARDIAQUE));

        service.definirTypesChirurgie(null, EMAIL); // aucune case cochée
        assertTrue(martin.getTypesChirurgie().isEmpty());
    }

    @Test
    void casLimitesDesTypesDeChirurgie() {
        martin.definirTypesChirurgie(TypeChirurgie.CARDIAQUE, TypeChirurgie.CARDIAQUE);
        assertEquals(1, martin.getTypesChirurgie().size()); // donné deux fois : compte une fois

        martin.definirTypesChirurgie(TypeChirurgie.CARDIAQUE, null);
        assertEquals(1, martin.getTypesChirurgie().size()); // null ignoré

        martin.definirTypesChirurgie((TypeChirurgie[]) null);
        assertTrue(martin.getTypesChirurgie().isEmpty());

        martin.definirTypesChirurgie(TypeChirurgie.CARDIAQUE);
        assertFalse(martin.estReferenceEn(null));
        assertThrows(UnsupportedOperationException.class,
                () -> martin.getTypesChirurgie().add(TypeChirurgie.ORTHOPEDIQUE));
        assertFalse(martin.estReferenceEn(TypeChirurgie.ORTHOPEDIQUE));
    }

    @Test
    void filtreParTypeDeChirurgie() {
        Medecin bernard = medecin("Bernard", "Lea");
        Medecin petit = medecin("Petit", "Hugo");
        martin.definirTypesChirurgie(TypeChirurgie.CARDIAQUE);
        bernard.definirTypesChirurgie(TypeChirurgie.ORTHOPEDIQUE);
        petit.definirTypesChirurgie(TypeChirurgie.ORTHOPEDIQUE, TypeChirurgie.CARDIAQUE);
        List<Medecin> tous = new ArrayList<>(Arrays.asList(martin, bernard, petit, null));

        assertEquals(List.of(martin, petit), Medecin.filtrerParTypeChirurgie(tous, TypeChirurgie.CARDIAQUE));
        assertEquals(List.of(bernard, petit), Medecin.filtrerParTypeChirurgie(tous, TypeChirurgie.ORTHOPEDIQUE));
        assertTrue(Medecin.filtrerParTypeChirurgie(tous, null).isEmpty());
        assertTrue(Medecin.filtrerParTypeChirurgie(null, TypeChirurgie.CARDIAQUE).isEmpty());
        assertEquals(4, tous.size()); // la liste de départ ne change pas
    }
}
