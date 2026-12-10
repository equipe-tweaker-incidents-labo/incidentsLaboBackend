package ca.cegep.incidents.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ca.cegep.incidents.model.ChangementStatut;
import ca.cegep.incidents.model.Statut;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ChangementStatutRepositoryTest {

    private ChangementStatutRepository repository;

    @BeforeEach
    void setUp() {
        // Arrange : dépôt propre avant chaque test
        repository = new ChangementStatutRepository();
    }

    @Test
    void findByIncidentIdOrderByDateChangementAsc_filtreEtTrieParDate() {
        // Arrange : on enregistre deux changements pour l'incident 1 (dans le désordre) et un pour l'incident 2
        LocalDateTime plusTot = LocalDateTime.of(2026, 12, 9, 10, 0);
        LocalDateTime plusTard = LocalDateTime.of(2026, 12, 9, 11, 0);

        repository.save(new ChangementStatut(null, 1L, Statut.OUVERT, Statut.ASSIGNE, plusTard));
        repository.save(new ChangementStatut(null, 1L, null, Statut.OUVERT, plusTot));
        repository.save(new ChangementStatut(null, 2L, null, Statut.OUVERT, plusTot));

        // Act : on demande l'historique uniquement pour l'incident 1
        List<ChangementStatut> resultat = repository.findByIncidentidOrderByDateChangementAsc(1L);

        // Assert : seuls les 2 éléments de l'incident 1 sont retournés, du plus ancien au plus récent
        assertEquals(2, resultat.size());
        assertEquals(plusTot, resultat.get(0).getDateChangement());
        assertEquals(plusTard, resultat.get(1).getDateChangement());
    }
}