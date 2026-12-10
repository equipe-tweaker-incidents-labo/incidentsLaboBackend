package ca.cegep.incidents.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ChangementStatutTest {

    @Test
    void constructeurComplet_creationInitiale_conserveAncienStatutNull() {
        // Arrange : date fixe et création initiale d'un incident 
        LocalDateTime date = LocalDateTime.of(2026, 12, 9, 17, 0);

        // Act : on instancie un ChangementStatut avec le constructeur complet
        ChangementStatut changement = new ChangementStatut(1L, 10L, null, Statut.OUVERT, date);

        // Assert : chaque champ correspond bien à ce qui a été passé
        assertEquals(1L, changement.getId());
        assertEquals(10L, changement.getIncidentId());
        assertNull(changement.getAncienStatut());
        assertEquals(Statut.OUVERT, changement.getNouveauStatut());
        assertEquals(date, changement.getDateChangement());
    }

    @Test
    void gettersEtSetters_modificationDesChamps_metAJourLesValeurs() {
        // Arrange : on part d'un objet vide créé avec le constructeur par défaut
        ChangementStatut changement = new ChangementStatut();
        LocalDateTime date = LocalDateTime.of(2026, 12, 9, 17, 30);

        // Act : on remplit chaque propriété via les setters
        changement.setId(5L);
        changement.setIncidentId(20L);
        changement.setAncienStatut(Statut.OUVERT);
        changement.setNouveauStatut(Statut.ASSIGNE);
        changement.setDateChangement(date);

        // Assert : on vérifie que les getters retournent les bonnes valeurs
        assertEquals(5L, changement.getId());
        assertEquals(20L, changement.getIncidentId());
        assertEquals(Statut.OUVERT, changement.getAncienStatut());
        assertEquals(Statut.ASSIGNE, changement.getNouveauStatut());
        assertEquals(date, changement.getDateChangement());
    }
}