package com.doctopaslibre.mondocteur.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.doctopaslibre.mondocteur.entity.Utilisateur;
import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;

/**
 * Tests unitaires de l'AdministrateurService (repository simulé par Mockito).
 */
@ExtendWith(MockitoExtension.class)
class AdministrateurServiceTest {

    private static final String MDP_ROBUSTE = "Admin#Docto2026";
    private static final String ADMIN = "admin@doctopaslibre.example";

    @Mock
    private UtilisateurRepository utilisateurRepository;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private AdministrateurService service;

    @BeforeEach
    void setUp() {
        service = new AdministrateurService(utilisateurRepository, encoder);
    }

    private Utilisateur compte(String code, String email, String role) {
        Utilisateur u = new Utilisateur();
        u.setCode(code);
        u.setAdressemail(email);
        u.setRole(role);
        return u;
    }

    // ----- creerAdministrateur -----

    @Test
    void creerUnAdministrateurAvecMotDePasseHache() {
        when(utilisateurRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.creerAdministrateur("  Admin@DoctoPasLibre.example ", MDP_ROBUSTE);

        ArgumentCaptor<Utilisateur> capture = ArgumentCaptor.forClass(Utilisateur.class);
        verify(utilisateurRepository).save(capture.capture());
        Utilisateur cree = capture.getValue();
        assertEquals(ADMIN, cree.getAdressemail()); // e-mail normalisé
        assertEquals("ADMINISTRATEUR", cree.getRole());
        assertTrue(cree.getCode().startsWith("ADM-"));
        assertNotEquals(MDP_ROBUSTE, cree.getMdp()); // jamais en clair
        assertEquals(60, cree.getMdp().length());    // tient dans la colonne mdp (60)
        assertTrue(encoder.matches(MDP_ROBUSTE, cree.getMdp()));
    }

    @Test
    void refuserUnMotDePasseFaible() {
        assertThrows(IllegalArgumentException.class, () -> service.creerAdministrateur(ADMIN, "admin123"));
        verify(utilisateurRepository, never()).save(any());
    }

    @Test
    void refuserUnEmailInvalide() {
        assertThrows(IllegalArgumentException.class, () -> service.creerAdministrateur("pas-un-email", MDP_ROBUSTE));
        verify(utilisateurRepository, never()).save(any());
    }

    @Test
    void refuserUnEmailDejaPris() {
        when(utilisateurRepository.existsByAdressemailIgnoreCase(ADMIN)).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> service.creerAdministrateur(ADMIN, MDP_ROBUSTE));
        verify(utilisateurRepository, never()).save(any());
    }

    // ----- changerRole -----

    @Test
    void changerLeRoleDUnAutreCompte() {
        Utilisateur patient = compte("PAT-1", "patient@exemple.fr", "PATIENT");
        when(utilisateurRepository.findById("PAT-1")).thenReturn(Optional.of(patient));

        service.changerRole("PAT-1", "MODERATEUR", ADMIN);

        assertEquals("MODERATEUR", patient.getRole());
        verify(utilisateurRepository).save(patient);
    }

    @Test
    void refuserUnRoleInconnu() {
        assertThrows(IllegalArgumentException.class, () -> service.changerRole("PAT-1", "PIRATE", ADMIN));
        verify(utilisateurRepository, never()).save(any());
    }

    @Test
    void refuserDeChangerSonPropreRole() {
        when(utilisateurRepository.findById("ADM-1")).thenReturn(Optional.of(compte("ADM-1", ADMIN, "ADMINISTRATEUR")));
        assertThrows(IllegalArgumentException.class, () -> service.changerRole("ADM-1", "PATIENT", ADMIN));
        verify(utilisateurRepository, never()).save(any());
    }

    // ----- supprimer -----

    @Test
    void supprimerUnAutreCompte() {
        Utilisateur patient = compte("PAT-1", "patient@exemple.fr", "PATIENT");
        when(utilisateurRepository.findById("PAT-1")).thenReturn(Optional.of(patient));

        service.supprimer("PAT-1", ADMIN);

        verify(utilisateurRepository).delete(patient);
    }

    @Test
    void refuserDeSeSupprimerSoiMeme() {
        Utilisateur admin = compte("ADM-1", ADMIN, "ADMINISTRATEUR");
        when(utilisateurRepository.findById("ADM-1")).thenReturn(Optional.of(admin));
        assertThrows(IllegalArgumentException.class, () -> service.supprimer("ADM-1", ADMIN));
        verify(utilisateurRepository, never()).delete(any());
    }

    @Test
    void refuserDeSupprimerUnCompteEncoreLie() {
        when(utilisateurRepository.findById("PAT-1")).thenReturn(Optional.of(compte("PAT-1", "p@exemple.fr", "PATIENT")));
        doThrow(new DataIntegrityViolationException("fk")).when(utilisateurRepository).flush();

        assertThrows(IllegalArgumentException.class, () -> service.supprimer("PAT-1", ADMIN));
    }
}
