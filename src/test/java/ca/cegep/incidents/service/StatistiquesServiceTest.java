package ca.cegep.incidents.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.cegep.incidents.dto.StatistiquesLocalDto;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.ChangementStatut;
import ca.cegep.incidents.model.EtatPoste;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Local;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.repository.ChangementStatutRepository;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.LocalRepository;
import ca.cegep.incidents.repository.PosteRepository;

@ExtendWith(MockitoExtension.class)
class StatistiquesServiceTest {
    @Mock
    private LocalRepository localRepository;
    
    @Mock
    private PosteRepository posteRepository;
    
    @Mock
    private IncidentRepository incidentRepository;
    
    @Mock
    private ChangementStatutRepository changementStatutRepository;

    @InjectMocks
    private StatistiquesService service;
    
    private static final LocalDateTime SIGNALE = LocalDateTime.of(2026, 12, 1, 8, 0);

    private Incident incident(long id, Statut statut, Long posteId) {
        return new Incident(id, "Desc " + id, Priorite.HAUTE, statut, posteId, SIGNALE, null);
    }
    private Local local(long id, String nom) {
        return new Local(id, nom, "Bâtiment A");
    }

    @Test
    void statistiquesPourLocal_localInexistant_lanceRessourceIntrouvableException() {

        when(localRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RessourceIntrouvableException.class, () -> service.statistiquesPourLocal(99L));
    }
    @Test
    void statistiquesPourLocal_localVide_retourneDesZerosEtPasDePoste() {
        // Arrange
        when(localRepository.findById(1L)).thenReturn(Optional.of(local(1L, "A-101")));
        when(posteRepository.findAll()).thenReturn(List.of());
        when(incidentRepository.findAll()).thenReturn(List.of());

        // Act
        StatistiquesLocalDto dto = service.statistiquesPourLocal(1L);

        // Assert
        assertEquals(0L, dto.incidentsOuverts());
        assertEquals(0.0, dto.tempsMoyenResolutionHeures(), 0.001);
        assertNull(dto.postePlusSignaleId());
    }

    @Test
    void statistiquesTousLocaux_retourneUnDtoParLocal() {
        // Arrange
        Local a = local(1L, "A-101");
        Local b = local(2L, "B-202");
        when(localRepository.findAll()).thenReturn(List.of(a, b));
        when(localRepository.findById(1L)).thenReturn(Optional.of(a));
        when(localRepository.findById(2L)).thenReturn(Optional.of(b));
        when(posteRepository.findAll()).thenReturn(List.of());
        when(incidentRepository.findAll()).thenReturn(List.of());

        // Act
        List<StatistiquesLocalDto> result = service.statistiquesTousLocaux();

        // Assert
        assertEquals(2, result.size());
    }

    @Test
    void statistiquesPourLocal_filtreLesIncidentsEtCompteLesOuverts() {
        // Arrange : poste 1 dans le local 1, poste 2 dans un autre local
        when(localRepository.findById(1L)).thenReturn(Optional.of(local(1L, "A-101")));
        when(posteRepository.findAll()).thenReturn(List.of(
                new Poste(1L, "P1", EtatPoste.FONCTIONNEL, 1L),
                new Poste(2L, "P2", EtatPoste.FONCTIONNEL, 2L)));
        when(incidentRepository.findAll()).thenReturn(List.of(
                incident(1L, Statut.OUVERT, 1L),     // compté
                incident(2L, Statut.ASSIGNE, 1L),    // pas ouvert
                incident(3L, Statut.OUVERT, 2L),     // autre local : ignoré
                incident(4L, Statut.OUVERT, null))); // sans poste : ignoré

        // Act
        StatistiquesLocalDto dto = service.statistiquesPourLocal(1L);

        // Assert
        assertEquals(1L, dto.incidentsOuverts());
        assertEquals(1L, dto.postePlusSignaleId());
    }
    
    @Test
    void statistiquesPourLocal_incidentFerme_tempsMoyenEnHeures() {
        // Arrange : un incident fermé en 2 h, un incident jamais fermé
        when(localRepository.findById(1L)).thenReturn(Optional.of(local(1L, "A-101")));
        when(posteRepository.findAll()).thenReturn(List.of(
                new Poste(1L, "P1", EtatPoste.FONCTIONNEL, 1L)));
        when(incidentRepository.findAll()).thenReturn(List.of(
                incident(10L, Statut.FERME, 1L),
                incident(11L, Statut.OUVERT, 1L)));
        when(changementStatutRepository.findAll()).thenReturn(List.of(
                new ChangementStatut(1L, 10L, Statut.RESOLU, Statut.FERME, SIGNALE.plusHours(2)),
                new ChangementStatut(2L, 11L, Statut.OUVERT, Statut.ASSIGNE, SIGNALE.plusHours(1))));

        // Act
        StatistiquesLocalDto dto = service.statistiquesPourLocal(1L);

        // Assert
        assertEquals(2.0, dto.tempsMoyenResolutionHeures(), 0.001);
    }
}
