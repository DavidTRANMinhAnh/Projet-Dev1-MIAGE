package com.doctopaslibre.mondocteur.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import com.doctopaslibre.mondocteur.entity.Diplomer;
import com.doctopaslibre.mondocteur.entity.DiplomerId;
import com.doctopaslibre.mondocteur.entity.Document;
import com.doctopaslibre.mondocteur.entity.Medecin;
import com.doctopaslibre.mondocteur.model.StatutVerification;
import com.doctopaslibre.mondocteur.repository.DiplomerRepository;
import com.doctopaslibre.mondocteur.repository.DocumentRepository;
import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;

/** US.M.4 : dépôt des diplômes (critères de AppTestModeration du prototype). */
@ExtendWith(MockitoExtension.class)
class DiplomeServiceTest {

    private static final String EMAIL = "dr.martin@mail.fr";

    @Mock private DocumentRepository documentRepository;
    @Mock private DiplomerRepository diplomerRepository;
    @Mock private UtilisateurRepository utilisateurRepository;

    @TempDir Path dossier;

    private DiplomeService service;
    private Medecin martin;

    @BeforeEach
    void setUp() {
        service = new DiplomeService(documentRepository, diplomerRepository, utilisateurRepository, dossier.toString());
        martin = new Medecin();
        martin.setId(1);
        lenient().when(utilisateurRepository.findByAdressemailIgnoreCase(EMAIL)).thenReturn(Optional.of(martin));
        lenient().when(documentRepository.findTopByOrderByIdDesc()).thenReturn(Optional.empty());
    }

    private static MockMultipartFile fichier(String nom, int taille) {
        return new MockMultipartFile("fichier", nom, "application/octet-stream", new byte[taille]);
    }

    @Test
    void unPdfEstAccepteEtEnregistre() throws Exception {
        Document doc = service.deposer(fichier("doctorat.PDF", 10), EMAIL);

        assertEquals(1, doc.getId());
        assertEquals("doctorat.PDF", doc.getNom());
        assertTrue(doc.getLien().endsWith(".pdf"));
        assertFalse(doc.estVerifie());
        assertTrue(Files.exists(dossier.resolve(doc.getLien())));
        verify(diplomerRepository).save(any(Diplomer.class));
        assertEquals(StatutVerification.EN_ATTENTE, martin.getStatutVerification()); // statut visible : en attente
    }

    @Test
    void uneImageEstAcceptee() {
        assertTrue(service.deposer(fichier("scan.jpeg", 10), EMAIL).getLien().endsWith(".jpeg"));
    }

    @Test
    void unAutreFormatEstRefuseAvecUnMessage() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.deposer(fichier("diplome.docx", 10), EMAIL));
        assertTrue(e.getMessage().contains("PDF"));
        verify(documentRepository, never()).save(any());
    }

    @Test
    void unDepotVideEstRefuse() {
        assertThrows(IllegalArgumentException.class, () -> service.deposer(null, EMAIL));
        assertThrows(IllegalArgumentException.class, () -> service.deposer(fichier("vide.pdf", 0), EMAIL));
        verify(documentRepository, never()).save(any());
    }

    @Test
    void unFichierDePlusDe5MoEstRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> service.deposer(fichier("gros.pdf", (int) DiplomeService.TAILLE_MAX + 1), EMAIL));
        verify(documentRepository, never()).save(any());
    }

    @Test
    void unMedecinRefuseQuiRedeposeRepasseEnAttente() {
        martin.setStatutVerification(StatutVerification.REFUSE);
        martin.setMotifRefus("Scan illisible");

        service.deposer(fichier("nouveau.pdf", 10), EMAIL);

        assertEquals(StatutVerification.EN_ATTENTE, martin.getStatutVerification());
        assertNull(martin.getMotifRefus());
        verify(utilisateurRepository).save(martin);
    }

    @Test
    void unMedecinNeVoitPasLesDiplomesDUnAutre() {
        DiplomerId id = new DiplomerId();
        id.setCode(2); // autre médecin
        id.setId(5);
        Diplomer lien = new Diplomer();
        lien.setId(id);
        lien.setId1(new Document());
        when(diplomerRepository.findByIdId(5)).thenReturn(Optional.of(lien));

        assertThrows(IllegalArgumentException.class, () -> service.diplomeDuMedecin(5, EMAIL));
    }

    @Test
    void unNomDeFichierEnregistreHorsDuDossierEstRefuse() {
        Document doc = new Document();
        doc.setLien("../secret.pdf");
        assertThrows(IllegalArgumentException.class, () -> service.chemin(doc));
    }
}
