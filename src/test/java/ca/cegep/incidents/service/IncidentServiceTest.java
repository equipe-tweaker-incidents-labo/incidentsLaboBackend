package ca.cegep.incidents.service;

import ca.cegep.incidents.dto.CriteresRechercheDto;
import ca.cegep.incidents.dto.IncidentDto;
import ca.cegep.incidents.dto.StatutDto;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.repository.IncidentRepository;
import org.junit.jupiter.api.BeforeEach;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.EtatPoste;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.repository.PosteRepository;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires de IncidentService : 1 simple (sans mock), 1 sur une
 * exception
 * (assertThrows), 1 avec mock (Mockito, interactions vérifiées avec
 * verify(...)).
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
        IncidentDto dto = new IncidentDto("Flashing lights", Priorite.HAUTE, 9L, null);
        when(posteRepository.findById(9L)).thenReturn(Optional.of(poste));
        when(repository.save(any(Incident.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Incident result = service.creer(dto);
        assertEquals(Statut.OUVERT, result.getStatut());
        assertEquals(9L, result.getPosteId());
        verify(repository).save(any(Incident.class));
    }

    @Test
    void creer_posteInexistant_lanceRessourceIntrouvableException() {
        // AAA
        IncidentDto dto = new IncidentDto("Flashing lights", Priorite.HAUTE, 8L, null);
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
        Incident incidentExistant = new Incident(2L, "Sans plus", Priorite.BASSE, Statut.OUVERT, 5L,
                LocalDateTime.now(), null);
        IncidentDto dto = new IncidentDto("Update desc", Priorite.HAUTE, 10L, null);

        when(repository.findById(2L)).thenReturn(Optional.of(incidentExistant));
        when(posteRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(RessourceIntrouvableException.class, () -> service.modifier(2L, dto));
        verify(repository, never()).save(any());
    }

    @Test
    void modifier_posteExistant_estSauvegardeParLeRepository() {
        Incident incidentExistant = new Incident(2L, "Sans plus", Priorite.BASSE, Statut.OUVERT, 5L,
                LocalDateTime.now(), null);
        IncidentDto dto = new IncidentDto("Update desc", Priorite.HAUTE, 10L, null);

        when(repository.findById(2L)).thenReturn(Optional.of(incidentExistant));
        when(posteRepository.findById(10L)).thenReturn(Optional.of(new Poste(10L, "P99", EtatPoste.FONCTIONNEL, 9L)));
        when(repository.save(any(Incident.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Incident result = service.modifier(2L, dto);
        assertEquals(10L, result.getPosteId());
        verify(repository).save(incidentExistant);
    }

    private Incident incident(long id, Priorite priorite, Statut statut, Long posteId, LocalDateTime date) {
        return new Incident(id, "Desc " + id, priorite, statut, posteId, date, null);
    }

    @Test
    void rechercher_criteresNull_retourneTousLesIncidents() {
        List<Incident> tous = List.of(
                incident(1L, Priorite.HAUTE, Statut.OUVERT, 1L, LocalDateTime.now()),
                incident(2L, Priorite.BASSE, Statut.FERME, 2L, LocalDateTime.now()));
        when(repository.findAll()).thenReturn(tous);

        List<Incident> result = service.rechercher(null);

        assertEquals(tous, result);
        verifyNoInteractions(posteRepository);
    }

    @Test
    void rechercher_aucunCritere_retourneTousLesIncidents() {
        List<Incident> tous = List.of(
                incident(1L, Priorite.HAUTE, Statut.OUVERT, 1L, LocalDateTime.now()),
                incident(2L, Priorite.BASSE, Statut.FERME, null, null));
        when(repository.findAll()).thenReturn(tous);

        List<Incident> result = service.rechercher(
                new CriteresRechercheDto(null, null, null, null, null));

        assertEquals(tous, result);
        verifyNoInteractions(posteRepository);
    }

    @Test
    void rechercher_dateDebutApresDateFin_lanceIllegalArgumentException() {
        CriteresRechercheDto criteres = new CriteresRechercheDto(null, null, null, LocalDate.of(2026, 12, 25),
                LocalDate.of(2026, 12, 24));

        assertThrows(IllegalArgumentException.class, () -> service.rechercher(criteres));
        verifyNoInteractions(repository);
    }

    @Test
    void rechercher_filtreParLocal_gardeQueIncidentsPostesDuLocal() {
        when(posteRepository.findAll()).thenReturn(List.of(
                new Poste(1L, "A", EtatPoste.FONCTIONNEL, 10L),
                new Poste(2L, "B", EtatPoste.FONCTIONNEL, 20L)));
        Incident duLocal = incident(1L, Priorite.HAUTE, Statut.OUVERT, 1L, LocalDateTime.now());
        Incident autreLocal = incident(2L, Priorite.HAUTE, Statut.OUVERT, 2L, LocalDateTime.now());
        Incident sansPoste = incident(3L, Priorite.HAUTE, Statut.OUVERT, null, LocalDateTime.now());
        when(repository.findAll()).thenReturn(List.of(duLocal, autreLocal, sansPoste));

        List<Incident> result = service.rechercher(new CriteresRechercheDto(10L, null, null, null, null));
        assertEquals(List.of(duLocal), result);
    }

    @Test
    void rechercher_localSansPoste_retourneListeVide() {
        when(posteRepository.findAll()).thenReturn(List.of());
        when(repository.findAll()).thenReturn(List.of(
                incident(1L, Priorite.HAUTE, Statut.OUVERT, 1L, LocalDateTime.now())));

        List<Incident> result = service.rechercher(
                new CriteresRechercheDto(99L, null, null, null, null));

        assertTrue(result.isEmpty());
    }

    @Test
    void rechercher_statutEtPriorite_combinesEnET() {
        Incident match = incident(1L, Priorite.HAUTE, Statut.OUVERT, 1L, LocalDateTime.now());
        Incident mauvaisStatut = incident(2L, Priorite.HAUTE, Statut.FERME, 1L, LocalDateTime.now());
        Incident mauvaisePriorite = incident(3L, Priorite.BASSE, Statut.OUVERT, 1L, LocalDateTime.now());
        when(repository.findAll()).thenReturn(List.of(match, mauvaisStatut, mauvaisePriorite));

        List<Incident> result = service.rechercher(
                new CriteresRechercheDto(null, Statut.OUVERT, Priorite.HAUTE, null, null));

        assertEquals(List.of(match), result);
    }

    @Test
    void rechercher_plageDates_inclutLesBornesEtExclutLeReste() {
        Incident avant = incident(1L, Priorite.HAUTE, Statut.OUVERT, 1L, LocalDateTime.of(2026, 11, 30, 23, 59));
        Incident surDebut = incident(2L, Priorite.HAUTE, Statut.OUVERT, 1L, LocalDateTime.of(2026, 12, 1, 8, 0));
        Incident surFin = incident(3L, Priorite.HAUTE, Statut.OUVERT, 1L, LocalDateTime.of(2026, 12, 10, 23, 59));
        Incident apres = incident(4L, Priorite.HAUTE, Statut.OUVERT, 1L, LocalDateTime.of(2026, 12, 11, 0, 0));
        when(repository.findAll()).thenReturn(List.of(avant, surDebut, surFin, apres));

        List<Incident> result = service.rechercher(new CriteresRechercheDto(
                null, null, null, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 10)));

        assertEquals(List.of(surDebut, surFin), result);
    }

    @Test
    void rechercher_dateSignalementNulleAvecFiltreDate_estExclu() {
        when(repository.findAll()).thenReturn(List.of(
                incident(1L, Priorite.HAUTE, Statut.OUVERT, 1L, null)));

        List<Incident> result = service.rechercher(new CriteresRechercheDto(
                null, null, null, LocalDate.of(2026, 12, 1), null));

        assertTrue(result.isEmpty());
    }
}
