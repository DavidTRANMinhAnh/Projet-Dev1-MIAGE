package com.doctopaslibre.mondocteur.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.doctopaslibre.mondocteur.entity.Document;
import com.doctopaslibre.mondocteur.entity.Medecin;
import com.doctopaslibre.mondocteur.entity.Moderateur;
import com.doctopaslibre.mondocteur.model.StatutVerification;
import com.doctopaslibre.mondocteur.repository.DocumentRepository;
import com.doctopaslibre.mondocteur.repository.MedecinRepository;
import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;

/** US.MOD.1 : vérification d'un médecin (critères de AppTestModeration du prototype). */
@ExtendWith(MockitoExtension.class)
class VerificationMedecinServiceTest {

    private static final String MODERATEUR = "vincent@doctopaslibre.fr";

    @Mock private MedecinRepository medecinRepository;
    @Mock private DocumentRepository documentRepository;
    @Mock private UtilisateurRepository utilisateurRepository;
    @Mock private DiplomeService diplomeService;

    private VerificationMedecinService service;
    private Medecin martin;
    private Document doctorat;
    private Document scan;

    @BeforeEach
    void setUp() {
        service = new VerificationMedecinService(medecinRepository, documentRepository, utilisateurRepository, diplomeService);
        martin = new Medecin();
        martin.setId(1);
        martin.setNumeroRpps("10001234567");
        doctorat = document(10);
        scan = document(11);
        lenient().when(medecinRepository.findById(1)).thenReturn(Optional.of(martin));
        lenient().when(diplomeService.diplomes(1)).thenReturn(List.of(doctorat, scan));
        lenient().when(utilisateurRepository.findByAdressemailIgnoreCase(MODERATEUR)).thenReturn(Optional.of(new Moderateur()));
    }

    private static Document document(int id) {
        Document d = new Document();
        d.setId(id);
        d.setVerifier(false);
        return d;
    }

    @Test
    void leModerateurVoitLesDemandesEnAttenteAvecDiplome() {
        Medecin sansDiplome = new Medecin();
        sansDiplome.setId(2);
        when(medecinRepository.findByStatutVerification(StatutVerification.EN_ATTENTE)).thenReturn(List.of(martin, sansDiplome));
        when(diplomeService.diplomes(2)).thenReturn(List.of());

        assertEquals(List.of(martin), List.copyOf(service.demandesEnAttente().keySet()));
    }

    @Test
    void pasValideTantQueLesDiplomesNeSontPasVerifies() {
        assertFalse(service.validerMedecin(1, MODERATEUR));
        assertFalse(martin.estValide());

        when(diplomeService.diplome(10)).thenReturn(doctorat);
        service.verifierDocument(10, MODERATEUR);
        assertTrue(doctorat.estVerifie());
        assertFalse(service.validerMedecin(1, MODERATEUR)); // un diplôme sur deux
        assertEquals(StatutVerification.EN_ATTENTE, martin.getStatutVerification());
    }

    @Test
    void tousLesDiplomesVerifiesMedecinValide() {
        doctorat.valider();
        scan.valider();

        assertTrue(service.validerMedecin(1, MODERATEUR));
        assertTrue(martin.estValide());
    }

    @Test
    void sansDiplomePasDeValidation() {
        when(diplomeService.diplomes(1)).thenReturn(List.of());
        assertFalse(service.validerMedecin(1, MODERATEUR));
    }

    @Test
    void refusImpossibleSansMotif() {
        assertThrows(IllegalArgumentException.class, () -> service.refuserMedecin(1, "", MODERATEUR));
        assertThrows(IllegalArgumentException.class, () -> service.refuserMedecin(1, "   ", MODERATEUR));
        assertThrows(IllegalArgumentException.class, () -> service.refuserMedecin(1, null, MODERATEUR));
        assertEquals(StatutVerification.EN_ATTENTE, martin.getStatutVerification());
    }

    @Test
    void refusAvecMotif() {
        service.refuserMedecin(1, "Scan illisible", MODERATEUR);

        assertEquals(StatutVerification.REFUSE, martin.getStatutVerification());
        assertEquals("Scan illisible", martin.getMotifRefus());
    }

    @Test
    void rppsInvalideMedecinRefuseAvecMotif() {
        martin.setNumeroRpps("123");
        doctorat.valider();
        scan.valider();

        assertFalse(service.validerMedecin(1, MODERATEUR));
        assertEquals(StatutVerification.REFUSE, martin.getStatutVerification());
        assertNotNull(martin.getMotifRefus());
    }

    @Test
    void unAutreCompteQuUnModerateurNePeutPasVerifier() {
        when(utilisateurRepository.findByAdressemailIgnoreCase("patient@mail.fr")).thenReturn(Optional.of(new Medecin()));
        assertThrows(IllegalArgumentException.class, () -> service.validerMedecin(1, "patient@mail.fr"));
    }
}
