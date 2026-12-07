package ca.cegep.incidents.repository;

import ca.cegep.incidents.model.Poste;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PosteRepositoryTest {

    private final PosteRepository repository = new PosteRepository();

    @Test
    void findByLocalId_filtreParLocal() {
        List<Poste> postes = repository.findByLocalId(1L);

        assertEquals(3, postes.size());
        assertTrue(postes.stream().allMatch(poste -> poste.getLocalId().equals(1L)));
    }

    @Test
    void findByLocalId_localSansPoste_retourneListeVide() {
        assertTrue(repository.findByLocalId(3L).isEmpty());
    }
}
