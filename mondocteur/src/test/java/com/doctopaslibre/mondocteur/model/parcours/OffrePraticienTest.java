package com.doctopaslibre.mondocteur.model.parcours;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.doctopaslibre.mondocteur.entity.Pratique;
import com.doctopaslibre.mondocteur.entity.PratiqueId;
import com.doctopaslibre.mondocteur.entity.Specialite;
import com.doctopaslibre.mondocteur.model.planification.Coordonnees;
import com.doctopaslibre.mondocteur.model.planification.Disponible;
import com.doctopaslibre.mondocteur.model.planification.Indisponiblite;
import com.doctopaslibre.mondocteur.model.planification.Intervalle;

class OffrePraticienTest {

    private static final LocalDateTime NINE = LocalDateTime.of(2026, 12, 21, 9, 0);

    private Pratique pratique(int medecinId, int specialiteId) {
        PratiqueId id = new PratiqueId();
        id.setCode(medecinId);
        id.setCodespe(specialiteId);

        Pratique pratique = new Pratique();
        pratique.setId(id);
        return pratique;
    }

    private OffrePraticien offre() {
        return new OffrePraticien(pratique(7, 3), true, Duration.ofMinutes(30));
    }

    private Specialite specialite(int id) {
        Specialite specialite = new Specialite();
        specialite.setId(id);
        return specialite;
    }

    private Intervalle<LocalDateTime> slot(int startHour, int endHour) {
        return new Intervalle<>(NINE.withHour(startHour), NINE.withHour(endHour));
    }

    @Test
    void shouldMatchItsOwnSpecialty() {
        assertTrue(offre().proposeSpecialite(specialite(3)));
    }

    @Test
    void shouldNotMatchAnotherSpecialty() {
        assertFalse(offre().proposeSpecialite(specialite(4)));
    }

    @Test
    void shouldExposeVerificationStatus() {
        assertTrue(new OffrePraticien(pratique(7, 3), true, Duration.ofMinutes(30)).isVerifie());
        assertFalse(new OffrePraticien(pratique(7, 3), false, Duration.ofMinutes(30)).isVerifie());
    }

    @Test
    void shouldBeAvailableWhenAWindowContainsTheSlot() {
        OffrePraticien offre = offre();
        offre.ajouterDisponible(new Disponible(slot(9, 12)));

        assertTrue(offre.estDisponible(slot(10, 11)));
    }

    @Test
    void shouldNotBeAvailableWhenSlotExceedsTheWindow() {
        OffrePraticien offre = offre();
        offre.ajouterDisponible(new Disponible(slot(9, 12)));

        assertFalse(offre.estDisponible(slot(11, 13)));
    }

    @Test
    void shouldNotBeAvailableWithoutAnyWindow() {
        assertFalse(offre().estDisponible(slot(9, 10)));
    }

    @Test
    void shouldBeFreeOfConstraintsWithoutUnavailability() {
        assertTrue(offre().estLibreDeContraintes(slot(9, 10)));
    }

    @Test
    void shouldRejectSlotOverlappingUnavailability() {
        OffrePraticien offre = offre();
        offre.ajouterIndisponibilite(new Indisponiblite(slot(10, 11)));

        assertFalse(offre.estLibreDeContraintes(slot(10, 12)));
        assertTrue(offre.estLibreDeContraintes(slot(11, 12)));
    }

    @Test
    void shouldDetectConflictWithExistingAppointment() {
        OffrePraticien offre = offre();
        offre.ajouterOccupation(slot(9, 10));

        assertTrue(offre.estOccupe(slot(9, 11)));
        assertFalse(offre.estOccupe(slot(10, 11)));
    }

    @Test
    void shouldNotBeOccupiedWithoutAppointments() {
        assertFalse(offre().estOccupe(slot(9, 10)));
    }

    @Test
    void shouldKeepTheSlotDuration() {
        assertEquals(Duration.ofMinutes(30), offre().getDureeCreneau());
    }

    @Test
    void shouldRejectInvalidDuration() {
        Pratique pratique = pratique(7, 3);

        assertThrows(IllegalArgumentException.class,
                () -> new OffrePraticien(pratique, true, null));
        assertThrows(IllegalArgumentException.class,
                () -> new OffrePraticien(pratique, true, Duration.ZERO));
        assertThrows(IllegalArgumentException.class,
                () -> new OffrePraticien(pratique, true, Duration.ofMinutes(-5)));
    }

    @Test
    void shouldReturnTheLocationOfTheContainingWindow() {
        OffrePraticien offre = offre();
        Coordonnees cabinet = new Coordonnees(43.6045, 1.4440);
        offre.ajouterDisponible(new Disponible(slot(9, 12), cabinet));

        assertSame(cabinet, offre.getLieuDuCreneau(slot(10, 11)).get());
    }

    @Test
    void shouldUseTheLocationOfEachWindow() {
        OffrePraticien offre = offre();
        Coordonnees morning = new Coordonnees(43.6045, 1.4440);
        Coordonnees afternoon = new Coordonnees(43.4614, 1.3264);
        offre.ajouterDisponible(new Disponible(slot(9, 12), morning));
        offre.ajouterDisponible(new Disponible(slot(14, 18), afternoon));

        assertSame(morning, offre.getLieuDuCreneau(slot(10, 11)).get());
        assertSame(afternoon, offre.getLieuDuCreneau(slot(15, 16)).get());
    }

    @Test
    void shouldReturnEmptyLocationWhenTheWindowHasNone() {
        OffrePraticien offre = offre();
        offre.ajouterDisponible(new Disponible(slot(9, 12)));

        assertTrue(offre.getLieuDuCreneau(slot(10, 11)).isEmpty());
    }

    @Test
    void shouldRejectLocationRequestOutsideAnyWindow() {
        OffrePraticien offre = offre();
        offre.ajouterDisponible(new Disponible(slot(9, 12), new Coordonnees(43.6, 1.4)));

        assertThrows(IllegalArgumentException.class,
                () -> offre.getLieuDuCreneau(slot(13, 14)));
    }

    @Test
    void shouldReturnThePractitionerId() {
        assertEquals(7, offre().getMedecinId());
    }

    @Test
    void shouldRejectNullArguments() {
        OffrePraticien offre = offre();

        assertThrows(IllegalArgumentException.class,
                () -> new OffrePraticien(null, true, Duration.ofMinutes(30)));
        assertThrows(IllegalArgumentException.class,
                () -> new OffrePraticien(new Pratique(), true, Duration.ofMinutes(30)));
        assertThrows(IllegalArgumentException.class, () -> offre.ajouterDisponible(null));
        assertThrows(IllegalArgumentException.class, () -> offre.ajouterIndisponibilite(null));
        assertThrows(IllegalArgumentException.class, () -> offre.ajouterOccupation(null));
        assertThrows(IllegalArgumentException.class, () -> offre.proposeSpecialite(null));
        assertThrows(IllegalArgumentException.class, () -> offre.estDisponible(null));
        assertThrows(IllegalArgumentException.class, () -> offre.estLibreDeContraintes(null));
        assertThrows(IllegalArgumentException.class, () -> offre.estOccupe(null));
        assertThrows(IllegalArgumentException.class, () -> offre.getLieuDuCreneau(null));
    }

    @Test
    void shouldExposeReadOnlyWindows() {
        OffrePraticien offre = offre();

        assertThrows(UnsupportedOperationException.class,
                () -> offre.getDisponibles().add(new Disponible(slot(9, 10))));
    }
}
