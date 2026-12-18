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
import com.doctopaslibre.mondocteur.model.Role;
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

    private Utilisateur compte(Integer code, String email, String role) {
        Utilisateur u = Utilisateur.nouveau(Role.valueOf(role));
        u.setId(code);
        u.setAdressemail(email);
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
        assertEquals(1, cree.getId()); // table vide : premier code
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
    void refuserUnEmailTropLongPourLaColonne() {
        String email51 = "a".repeat(39) + "@exemple.com"; // 39 + 12 = 51 caractères
        assertThrows(IllegalArgumentException.class, () -> service.creerAdministrateur(email51, MDP_ROBUSTE));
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
        Utilisateur patient = compte(7, "patient@exemple.fr", "PATIENT");
        when(utilisateurRepository.findById(7)).thenReturn(Optional.of(patient));

        service.changerRole(7, "MODERATEUR", ADMIN);

        assertEquals("MODERATEUR", patient.getRole());
        verify(utilisateurRepository).save(patient);
    }

    @Test
    void refuserUnRoleInconnu() {
        assertThrows(IllegalArgumentException.class, () -> service.changerRole(7, "PIRATE", ADMIN));
        verify(utilisateurRepository, never()).save(any());
    }

    @Test
    void refuserDeChangerSonPropreRole() {
        when(utilisateurRepository.findById(1)).thenReturn(Optional.of(compte(1, ADMIN, "ADMINISTRATEUR")));
        assertThrows(IllegalArgumentException.class, () -> service.changerRole(1, "PATIENT", ADMIN));
        verify(utilisateurRepository, never()).save(any());
    }

    // ----- supprimer -----

    @Test
    void supprimerUnAutreCompte() {
        Utilisateur patient = compte(7, "patient@exemple.fr", "PATIENT");
        when(utilisateurRepository.findById(7)).thenReturn(Optional.of(patient));

        service.supprimer(7, ADMIN);

        verify(utilisateurRepository).delete(patient);
    }

    @Test
    void refuserDeSeSupprimerSoiMeme() {
        Utilisateur admin = compte(1, ADMIN, "ADMINISTRATEUR");
        when(utilisateurRepository.findById(1)).thenReturn(Optional.of(admin));
        assertThrows(IllegalArgumentException.class, () -> service.supprimer(1, ADMIN));
        verify(utilisateurRepository, never()).delete(any());
    }

    @Test
    void refuserDeSupprimerUnCompteEncoreLie() {
        when(utilisateurRepository.findById(7)).thenReturn(Optional.of(compte(7, "p@exemple.fr", "PATIENT")));
        doThrow(new DataIntegrityViolationException("fk")).when(utilisateurRepository).flush();

        assertThrows(IllegalArgumentException.class, () -> service.supprimer(7, ADMIN));
    }
}
