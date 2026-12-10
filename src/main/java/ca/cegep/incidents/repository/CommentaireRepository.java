package ca.cegep.incidents.repository;

import ca.cegep.incidents.model.Commentaire;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CommentaireRepository extends RepositoryEnMemoire<Commentaire> {

    public List<Commentaire> findByIncidentId(Long incidentId) {
        return filtrer(commentaire -> commentaire.getIncidentId().equals(incidentId));
    }
}