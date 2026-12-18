package com.doctopaslibre.mondocteur.model.parcours;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.doctopaslibre.mondocteur.entity.Specialite;

class DemandeParcoursTest {

    private Specialite specialite(int id) {
        Specialite specialite = new Specialite();
        specialite.setId(id);
        return specialite;
    }

    @Test
    void shouldKeepSpecialtiesInPrescriptionOrder() {
        Specialite first = specialite(1);
        Specialite second = specialite(2);

        DemandeParcours demande = new DemandeParcours(List.of(first, second), true);

        assertEquals(2, demande.getOrientations().size());
        assertSame(first, demande.getOrientations().get(0));
        assertSame(second, demande.getOrientations().get(1));
    }

    @Test
    void shouldExposeOrderedRequest() {
        assertTrue(new DemandeParcours(List.of(specialite(1)), true).isOrdonne());
    }

    @Test
    void shouldExposeUnorderedRequest() {
        assertFalse(new DemandeParcours(List.of(specialite(1)), false).isOrdonne());
    }

    @Test
    void shouldAcceptEmptyList() {
        DemandeParcours demande = new DemandeParcours(List.of(), true);

        assertTrue(demande.getOrientations().isEmpty());
    }

    @Test
    void shouldRejectNullList() {
        assertThrows(IllegalArgumentException.class,
                () -> new DemandeParcours(null, true));
    }

    @Test
    void shouldRejectNullSpecialty() {
        assertThrows(IllegalArgumentException.class,
                () -> new DemandeParcours(Arrays.asList(specialite(1), null), true));
    }

    @Test
    void shouldCopyTheListDefensively() {
        List<Specialite> source = new ArrayList<>();
        source.add(specialite(1));

        DemandeParcours demande = new DemandeParcours(source, true);
        source.add(specialite(2));

        assertEquals(1, demande.getOrientations().size());
    }

    @Test
    void shouldExposeReadOnlyOrientations() {
        DemandeParcours demande = new DemandeParcours(List.of(specialite(1)), true);

        assertThrows(UnsupportedOperationException.class,
                () -> demande.getOrientations().add(specialite(2)));
    }
}
