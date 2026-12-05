package ca.cegep.incidents.service;

import ca.cegep.incidents.dto.IncidentDto;
import ca.cegep.incidents.dto.StatutDto;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.repository.IncidentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires de IncidentService : 1 simple (sans mock), 1 sur une exception
 * (assertThrows), 1 avec mock (Mockito, interactions vérifiées avec verify(...)).
 */
@ExtendWith(MockitoExtension.class)
class IncidentServiceTest {

    @Mock
    private IncidentRepository repository;

    private IncidentService service;

    @BeforeEach
    void setUp() {
        // Recréé avant chaque test : aucun état partagé entre les tests
        service = new IncidentService(repository);
    }

    @Test
    void calculerDelaiCibleHeures_prioriteHaute_estPlafonneA4Heures() {
        // Act : 100 heures écoulées, bien au-delà du plafond
        int delai = service.calculerDelaiCibleHeures(Priorite.HAUTE, 100);

        // Assert
        assertEquals(4, delai);
    }

    @Test
    void changerStatut_incidentDejaFerme_lanceIllegalStateException() {
        // Arrange : le repository simulé retourne un incident déjà FERME
        Incident incidentFerme = new Incident(1L, "Écran noir", Priorite.HAUTE, Statut.FERME, 1L,
                LocalDateTime.now(), "Alex");
        when(repository.findById(1L)).thenReturn(Optional.of(incidentFerme));

        // Act + Assert : rouvrir un incident fermé est interdit
        assertThrows(IllegalStateException.class,
                () -> service.changerStatut(1L, new StatutDto(Statut.OUVERT)));

        // L'incident ne doit jamais avoir été sauvegardé
        verify(repository, never()).save(any());
        assertEquals(Statut.FERME, incidentFerme.getStatut());
    }

    @Test
    void creer_incidentValide_estSauvegardeParLeRepository() {
        // Arrange : save(...) retourne l'incident qu'on lui passe
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        IncidentDto dto = new IncidentDto("Clavier brisé", Priorite.MOYENNE, 3L, null);

        // Act
        Incident cree = service.creer(dto);

        // Assert
        verify(repository).save(any());
        assertAll("incident créé",
                () -> assertEquals("Clavier brisé", cree.getDescription()),
                () -> assertEquals(Priorite.MOYENNE, cree.getPriorite()),
                () -> assertEquals(Statut.OUVERT, cree.getStatut()),
                () -> assertEquals(3L, cree.getPosteId()));
    }
}
