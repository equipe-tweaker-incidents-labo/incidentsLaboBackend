package ca.cegep.incidents.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ca.cegep.incidents.dto.PosteDto;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.EtatPoste;
import ca.cegep.incidents.model.Local;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.LocalRepository;
import ca.cegep.incidents.repository.PosteRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PosteServiceTest {

    @Mock
    private PosteRepository repository;
    @Mock
    private LocalRepository localRepository;
    @Mock
    private IncidentRepository incidentRepository;

    private PosteService service;
    private Poste poste;

    @BeforeEach
    void setUp() {
        service = new PosteService(repository, localRepository, incidentRepository);
        poste = new Poste(1L, "Poste 1", EtatPoste.FONCTIONNEL, 1L);
    }

    private static PosteDto dto(String numero, EtatPoste etat, Long localId) {
        return new PosteDto(etat, localId, numero);
    }

    @Test
    void lister_retourneLesPostesDuRepository() {
        when(repository.findAll()).thenReturn(List.of(poste));

        assertEquals(List.of(poste), service.lister());
    }

    @Test
    void listerParLocal_localExistant_retourneSesPostes() {
        when(localRepository.findById(1L)).thenReturn(Optional.of(mock(Local.class)));
        when(repository.findByLocalId(1L)).thenReturn(List.of(poste));

        List<Poste> resultat = service.listerParLocal(dto(null, null, 1L));

        assertEquals(List.of(poste), resultat);
    }

    @Test
    void listerParLocal_localInexistant_lanceRessourceIntrouvableException() {
        when(localRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RessourceIntrouvableException.class,
                () -> service.listerParLocal(dto(null, null, 99L)));

        verify(repository, never()).findByLocalId(any());
    }

    @Test
    void trouver_posteExistant_retourneLePoste() {
        when(repository.findById(1L)).thenReturn(Optional.of(poste));

        assertEquals(poste, service.trouver(1L));
    }

    @Test
    void trouver_posteInexistant_lanceRessourceIntrouvableException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RessourceIntrouvableException.class, () -> service.trouver(99L));
    }

    @Test
    void creer_posteValide_estSauvegarde() {
        when(localRepository.findById(1L)).thenReturn(Optional.of(mock(Local.class)));
        when(repository.save(any(Poste.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Poste resultat = service.creer(dto("Poste 7", EtatPoste.FONCTIONNEL, 1L));

        assertEquals("Poste 7", resultat.getNumero());
        assertEquals(1L, resultat.getLocalId());
        verify(repository).save(any(Poste.class));
    }

    @Test
    void creer_numeroNull_lanceIllegalArgumentEtNeSauvegardePas() {
        assertThrows(IllegalArgumentException.class,
                () -> service.creer(dto(null, EtatPoste.FONCTIONNEL, 1L)));

        verify(repository, never()).save(any());
    }

    @Test
    void creer_numeroVide_lanceIllegalArgumentEtNeSauvegardePas() {
        assertThrows(IllegalArgumentException.class,
                () -> service.creer(dto("   ", EtatPoste.FONCTIONNEL, 1L)));

        verify(repository, never()).save(any());
    }

    @Test
    void creer_localInexistant_lanceRessourceIntrouvableException() {
        when(localRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RessourceIntrouvableException.class,
                () -> service.creer(dto("Poste 7", EtatPoste.FONCTIONNEL, 99L)));

        verify(repository, never()).save(any());
    }

    @Test
    void creer_localIdNull_lanceIllegalArgumentEtNeSauvegardePas() {
        assertThrows(IllegalArgumentException.class,
                () -> service.creer(dto("Poste 7", EtatPoste.FONCTIONNEL, null)));

        verifyNoInteractions(localRepository);
        verify(repository, never()).save(any());
    }

    @Test
    void creer_etatNull_lanceIllegalArgumentEtNeSauvegardePas() {
        assertThrows(IllegalArgumentException.class,
                () -> service.creer(dto("Poste 7", null, 1L)));

        verify(repository, never()).save(any());
    }

    @Test
    void changerEtat_etatNull_lanceIllegalArgumentEtNeSauvegardePas() {
        when(repository.findById(1L)).thenReturn(Optional.of(poste));

        assertThrows(IllegalArgumentException.class,
                () -> service.changerEtat(1L, dto(null, null, null)));

        verify(repository, never()).save(any());
    }

    @Test
    void changerEtat_posteExistant_sauvegardeLeNouvelEtat() {
        when(repository.findById(1L)).thenReturn(Optional.of(poste));
        when(repository.save(any(Poste.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Poste resultat = service.changerEtat(1L, dto(null, EtatPoste.HORS_SERVICE, null));

        assertEquals(EtatPoste.HORS_SERVICE, resultat.getEtat());
        verify(repository).save(poste);
    }

    @Test
    void changerEtat_posteInexistant_lanceRessourceIntrouvableException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RessourceIntrouvableException.class,
                () -> service.changerEtat(99L, dto(null, EtatPoste.HORS_SERVICE, null)));

        verify(repository, never()).save(any());
    }

    @Test
    void supprimer_posteExistant_appelleDeleteById() {
        when(repository.findById(1L)).thenReturn(Optional.of(poste));

        service.supprimer(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void supprimer_posteInexistant_lanceRessourceIntrouvableException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RessourceIntrouvableException.class, () -> service.supprimer(99L));

        verify(repository, never()).deleteById(any());
    }
}