package ca.cegep.incidents.repository;

import ca.cegep.incidents.model.EtatPoste;
import ca.cegep.incidents.model.Poste;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Accès aux données : les postes sont gardés en mémoire (perdus à l'arrêt de l'application). */
@Repository
public class PosteRepository extends RepositoryEnMemoire<Poste> {

    public PosteRepository() {
        // Local 1 = S-021
        save(new Poste(null, "Poste 1", EtatPoste.FONCTIONNEL, 1L));
        save(new Poste(null, "Poste 2", EtatPoste.FONCTIONNEL, 1L));
        save(new Poste(null, "Poste 3", EtatPoste.HORS_SERVICE, 1L));
        // Local 2 = S-028
        save(new Poste(null, "Poste 1", EtatPoste.FONCTIONNEL, 2L));
        save(new Poste(null, "Poste 2", EtatPoste.FONCTIONNEL, 2L));
        // Local 4 = R-105Lab
        save(new Poste(null, "Poste 1", EtatPoste.FONCTIONNEL, 4L));
    }

    public List<Poste> findByLocalId(Long localId) {
        return filtrer(poste -> poste.getLocalId().equals(localId));
    }
}
