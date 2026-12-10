package ca.cegep.incidents.repository;

import ca.cegep.incidents.model.Identifiable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Stockage en mémoire générique (perdu à l'arrêt de l'application).
 *
 * <p>Réusinage (smell « Duplicated Code ») : les repositories Local, Poste et Incident
 * contenaient chacun une copie identique de findAll/findById/save/deleteById et de la gestion
 * des identifiants. Cette logique est maintenant écrite une seule fois ici.
 *
 * <p>Les méthodes sont {@code synchronized} : Spring traite les requêtes HTTP en parallèle et
 * {@link LinkedHashMap} n'est pas thread-safe.
 */
public abstract class RepositoryEnMemoire<T extends Identifiable> {

    private final Map<Long, T> elements = new LinkedHashMap<>();
    private long prochainId = 1;

    public synchronized List<T> findAll() {
        return new ArrayList<>(elements.values());
    }

    public synchronized Optional<T> findById(Long id) {
        return Optional.ofNullable(elements.get(id));
    }

    public synchronized T save(T element) {
        if (element.getId() == null) {
            element.setId(prochainId++);
        }
        elements.put(element.getId(), element);
        return element;
    }

    public synchronized void deleteById(Long id) {
        elements.remove(id);
    }

    /** Éléments qui satisfont le critère, dans l'ordre d'insertion. */
    protected synchronized List<T> filtrer(Predicate<T> critere) {
        return elements.values().stream().filter(critere).toList();
    }
}
