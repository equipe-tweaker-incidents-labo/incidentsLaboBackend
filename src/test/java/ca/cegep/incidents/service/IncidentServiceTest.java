package ca.cegep.incidents.service;

import ca.cegep.incidents.dto.IncidentDto;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.EtatPoste;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.PosteRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Squelettes de tests à compléter (voir ENONCE_PROJET.md).
 * Implémentez les 3 tests ci-dessous : 1 simple (sans mock), 1 sur une exception
 * (assertThrows), 1 avec mock (Mockito, vérifiez les interactions avec verify(...)).
 */
@ExtendWith(MockitoExtension.class)
class IncidentServiceTest {

    @Mock
    private IncidentRepository repository;
    @Mock 
    private PosteRepository posteRepository;

    private Poste poste;

    private IncidentService service;
    
    @BeforeEach
    void setUp() {
        poste = new Poste(9L, "8", EtatPoste.FONCTIONNEL, 9L);
        service = new IncidentService(repository, posteRepository);
    }

    @Test
    @Disabled("À implémenter : calculerDelaiCibleHeures HAUTE avec plafond (4h)")
    void calculerDelaiCibleHeures_prioriteHaute_estPlafonneA4Heures() {
        // Arrange : service sans dépendance à mocker pour ce test
        // Act : appeler calculerDelaiCibleHeures("HAUTE", ...) avec une valeur qui dépasse le plafond
        // Assert : le résultat ne doit jamais dépasser 4
    }

    @Test
    @Disabled("À implémenter : changerStatut sur un incident déjà FERME doit lever une exception (bogue à corriger avant ce test)")
    void changerStatut_incidentDejaFerme_lanceIllegalStateException() {
        // Arrange : mock repository.findById(...) retournant un incident avec statut FERME
        // Act + Assert : assertThrows(IllegalStateException.class, () -> ...)
        // Vérifiez aussi que repository.save(...) n'est jamais appelé (verify(repository, never())...)
    }

    @Test
    void creer_incidentValide_estSauvegardeParLeRepository() {
        IncidentDto dto = new IncidentDto("Flashing lights", Priorite.HAUTE,9L, null);
        when(posteRepository.findById(9L)).thenReturn(Optional.of(poste));
        when(repository.save(any(Incident.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Incident result = service.creer(dto);
        assertEquals(Statut.OUVERT, result.getStatut());
        assertEquals(9L, result.getPosteId());
        verify(repository).save(any(Incident.class));
    }

    @Test
    void creer_posteInexistant_lanceRessourceIntrouvableException() {
        //AAA
        IncidentDto dto = new IncidentDto("Flashing lights", Priorite.HAUTE,8L, null);
        when(posteRepository.findById(8L)).thenReturn(Optional.empty());

        assertThrows(RessourceIntrouvableException.class, () -> service.creer(dto));
        verify(repository, never()).save(any());
    }
    @Test
    void creer_sansPosteId_lanceIllegalArgumentEtNeConsultePasLePoste() {
        IncidentDto dto = new IncidentDto("Flashing lights", Priorite.HAUTE, null, null);

        assertThrows(IllegalArgumentException.class, () -> service.creer(dto));

        verifyNoInteractions(posteRepository);
        verify(repository, never()).save(any());
    }
    @Test
    void modifier_posteInexistant_lanceRessourceIntrouvableException() {
        Incident incidentExistant = new Incident(2L, "Sans plus", Priorite.BASSE, Statut.OUVERT, 5L, LocalDateTime.now(), null);
        IncidentDto dto = new IncidentDto("Update desc", Priorite.HAUTE, 10L, null);

        when(repository.findById(2L)).thenReturn(Optional.of(incidentExistant));
        when(posteRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(RessourceIntrouvableException.class, () -> service.modifier(2L, dto));
        verify(repository, never()).save(any());
    }
    @Test 
    void modifier_posteExistant_estSauvegardeParLeRepository() {
        Incident incidentExistant = new Incident(2L, "Sans plus", Priorite.BASSE, Statut.OUVERT, 5L, LocalDateTime.now(), null);
        IncidentDto dto = new IncidentDto("Update desc", Priorite.HAUTE, 10L, null);

        when(repository.findById(2L)).thenReturn(Optional.of(incidentExistant));
        when(posteRepository.findById(10L)).thenReturn(Optional.of(new Poste(10L, "P99", EtatPoste.FONCTIONNEL, 9L)));
        when(repository.save(any(Incident.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Incident result = service.modifier(2L, dto);
        assertEquals(10L, result.getPosteId());
        verify(repository).save(incidentExistant);
    }
}
