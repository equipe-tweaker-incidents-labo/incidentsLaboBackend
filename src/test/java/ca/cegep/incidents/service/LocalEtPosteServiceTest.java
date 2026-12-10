package ca.cegep.incidents.service;

import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.EtatPoste;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Local;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.LocalRepository;
import ca.cegep.incidents.repository.PosteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LocalEtPosteServiceTest {

    @Mock
    private LocalRepository localRepository;

    @Mock
    private PosteRepository posteRepository;

    @Mock
    private IncidentRepository incidentRepository;

    private LocalService localService;
    private PosteService posteService;

    @BeforeEach
    void setUp() {
        localService = new LocalService(localRepository, posteRepository);
        posteService = new PosteService(posteRepository, localRepository, incidentRepository);
    }

    @Test
    void supprimerLocal_sansPoste_supprimeLeLocal() {
        // Arrange
        Local local = new Local(1L, "Local 1", "Bâtiment A");


        // Act
        when(posteRepository.findByLocalId(local.getId())).thenReturn(List.of());
        when(localRepository.findById(local.getId())).thenReturn(Optional.of(local));
        localService.supprimer(local.getId());

        // Assert
        verify(localRepository).deleteById(local.getId());
    }

    @Test
    void supprimerLocal_avecPostes_lanceException() {
        // Arrange
        Local local = new Local(1L, "Local 1", "Bâtiment A");
        Poste poste = new Poste(1L, "Poste 1", EtatPoste.FONCTIONNEL, local.getId());

        // Act
        when(posteRepository.findByLocalId(local.getId())).thenReturn(List.of(poste));
        when(localRepository.findById(local.getId())).thenReturn(Optional.of(local));
        assertThrows(IllegalArgumentException.class, () -> localService.supprimer(local.getId()));

        // Assert
        verify(localRepository, never()).deleteById(local.getId());
    }

    @Test
    void supprimerPoste_sansIncident_supprimeLePoste() {
        // Arrange

        Poste poste = new Poste(1L, "Poste 1", EtatPoste.FONCTIONNEL, 1L);

        // Act
        when(incidentRepository.findByPosteId(poste.getId())).thenReturn(List.of()); 
        when(posteRepository.findById(poste.getId())).thenReturn(Optional.of(poste));
        posteService.supprimer(poste.getId());

        // Assert
        verify(posteRepository).deleteById(poste.getId());
    }

    @Test
    void supprimerPoste_avecIncidents_lanceException() {
        // Arrange
        Poste poste = new Poste(1L, "Poste 1", EtatPoste.FONCTIONNEL, 1L);
        Incident incident = new Incident(1L, "Incident 1", null, null, poste.getId(), null, null);

        // Act
        when(incidentRepository.findByPosteId(poste.getId())).thenReturn(List.of(incident));
        when(posteRepository.findById(poste.getId())).thenReturn(Optional.of(poste));
        assertThrows(IllegalArgumentException.class, () -> posteService.supprimer(poste.getId()));

        // Assert
        verify(posteRepository, never()).deleteById(poste.getId());
    }
}