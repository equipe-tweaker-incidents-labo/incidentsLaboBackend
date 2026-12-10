package ca.cegep.incidents.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ca.cegep.incidents.dto.CommentaireRequete;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.Commentaire;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.repository.CommentaireRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CommentaireServiceTest {

    @Mock
    private CommentaireRepository repository;
    @Mock
    private IncidentService incidentService;

    private CommentaireService service;
    private Incident incident;

    @BeforeEach
    void setUp() {
        service = new CommentaireService(repository, incidentService);
        incident = new Incident(1L, "Écran noir", Priorite.HAUTE, Statut.OUVERT, 1L,
                LocalDateTime.now(), null);
    }

    @Test
    void ajouter_commentaireValide_estSauvegardeEtNettoye() {
        when(incidentService.trouver(1L)).thenReturn(incident);
        when(repository.save(any(Commentaire.class))).thenAnswer(inv -> inv.getArgument(0));

        Commentaire resultat = service.ajouter(1L, new CommentaireRequete("  Will ", " Câble changé "));

        assertEquals("Will", resultat.getAuteur());
        assertEquals("Câble changé", resultat.getContenu());
        assertEquals(1L, resultat.getIncidentId());
        verify(repository).save(any(Commentaire.class));
    }

    @Test
    void ajouter_auteurNull_lanceIllegalArgument() {
        when(incidentService.trouver(1L)).thenReturn(incident);

        assertThrows(IllegalArgumentException.class,
                () -> service.ajouter(1L, new CommentaireRequete(null, "Texte")));

        verify(repository, never()).save(any());
    }

    @Test
    void ajouter_auteurVide_lanceIllegalArgument() {
        when(incidentService.trouver(1L)).thenReturn(incident);

        assertThrows(IllegalArgumentException.class,
                () -> service.ajouter(1L, new CommentaireRequete("   ", "Texte")));

        verify(repository, never()).save(any());
    }

    @Test
    void ajouter_contenuNull_lanceIllegalArgument() {
        when(incidentService.trouver(1L)).thenReturn(incident);

        assertThrows(IllegalArgumentException.class,
                () -> service.ajouter(1L, new CommentaireRequete("Angel", null)));

        verify(repository, never()).save(any());
    }

    @Test
    void ajouter_contenuVide_lanceIllegalArgument() {
        when(incidentService.trouver(1L)).thenReturn(incident);

        assertThrows(IllegalArgumentException.class,
                () -> service.ajouter(1L, new CommentaireRequete("Angel", "   ")));

        verify(repository, never()).save(any());
    }

    @Test
    void ajouter_incidentInexistant_lanceRessourceIntrouvable() {
        when(incidentService.trouver(99L)).thenThrow(new RessourceIntrouvableException("Incident", 99L));

        assertThrows(RessourceIntrouvableException.class,
                () -> service.ajouter(99L, new CommentaireRequete("Alex", "Texte")));

        verify(repository, never()).save(any());
    }

    @Test
    void lister_retourneLesCommentairesDeLIncident() {
        Commentaire commentaire = new Commentaire(1L, 1L, "Alex", "Texte", LocalDateTime.now());
        when(incidentService.trouver(1L)).thenReturn(incident);
        when(repository.findByIncidentId(1L)).thenReturn(List.of(commentaire));

        assertEquals(List.of(commentaire), service.lister(1L));
    }

    @Test
    void lister_incidentInexistant_lanceRessourceIntrouvable() {
        when(incidentService.trouver(99L)).thenThrow(new RessourceIntrouvableException("Incident", 99L));

        assertThrows(RessourceIntrouvableException.class, () -> service.lister(99L));

        verify(repository, never()).findByIncidentId(any());
    }
}