package ca.cegep.incidents.repository;

import ca.cegep.incidents.model.Local;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Accès aux données : les locaux sont gardés en mémoire (perdus à l'arrêt de l'application). */
@Repository
public class LocalRepository extends RepositoryEnMemoire<Local> {

    public LocalRepository() {
        save(new Local(null, "S-021", "S"));
        save(new Local(null, "S-028", "S"));
        save(new Local(null, "S-013", "S"));
        save(new Local(null, "R-105Lab", "R"));
        save(new Local(null, "R-108LAB", "R"));
    }
}
