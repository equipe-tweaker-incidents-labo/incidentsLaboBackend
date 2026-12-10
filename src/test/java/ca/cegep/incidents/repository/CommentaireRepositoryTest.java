package ca.cegep.incidents.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ca.cegep.incidents.model.Commentaire;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class CommentaireRepositoryTest {

    @Test
    void findByIncidentId_retourneSeulementLesCommentairesDeLIncident() {
        CommentaireRepository repository = new CommentaireRepository();
        repository.save(new Commentaire(null, 1L, "Will", "Premier", LocalDateTime.now()));
        repository.save(new Commentaire(null, 2L, "Angel", "Autre incident", LocalDateTime.now()));
        repository.save(new Commentaire(null, 1L, "Alex", "Deuxième", LocalDateTime.now()));

        List<Commentaire> resultat = repository.findByIncidentId(1L);

        assertEquals(2, resultat.size());
        assertEquals("Premier", resultat.get(0).getContenu());
        assertEquals("Deuxième", resultat.get(1).getContenu());
    }

    @Test
    void findByIncidentId_aucunCommentaire_retourneUneListeVide() {
        CommentaireRepository repository = new CommentaireRepository();

        assertTrue(repository.findByIncidentId(1L).isEmpty());
    }

    @Test
    void save_attribueUnIdentifiant() {
        CommentaireRepository repository = new CommentaireRepository();

        Commentaire commentaire = repository.save(
                new Commentaire(null, 1L, "Will", "Texte", LocalDateTime.now()));

        assertEquals(1L, commentaire.getId());
    }
}