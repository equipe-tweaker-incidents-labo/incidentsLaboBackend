package ca.cegep.incidents.repository;

import ca.cegep.incidents.model.ChangementStatut;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

@Repository
public class ChangementStatutRepository extends RepositoryEnMemoire<ChangementStatut> {
    
    public List<ChangementStatut> findByIncidentidOrderByDateChangementAsc(Long incidentId) {
        return findAll().stream()
                .filter(c -> incidentId.equals(c.getIncidentId()))
                .sorted(Comparator.comparing(ChangementStatut::getDateChangement))
                .collect(Collectors.toList());
    }
}
