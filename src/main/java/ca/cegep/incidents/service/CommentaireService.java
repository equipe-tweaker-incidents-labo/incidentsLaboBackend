package ca.cegep.incidents.service;

import ca.cegep.incidents.dto.CommentaireRequete;
import ca.cegep.incidents.model.Commentaire;
import ca.cegep.incidents.repository.CommentaireRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/** Logique métier des commentaires de suivi d'un incident. */
@Service
public class CommentaireService {

    private final CommentaireRepository repository;
    private final IncidentService incidentService;

    public CommentaireService(CommentaireRepository repository, IncidentService incidentService) {
        this.repository = repository;
        this.incidentService = incidentService;
    }

    public List<Commentaire> lister(Long incidentId) {
        incidentService.trouver(incidentId);
        return repository.findByIncidentId(incidentId);
    }

    public Commentaire ajouter(Long incidentId, CommentaireRequete requete) {
        incidentService.trouver(incidentId);
        if (requete.auteur() == null || requete.auteur().isBlank()) {
            throw new IllegalArgumentException("L'auteur est obligatoire");
        }
        if (requete.contenu() == null || requete.contenu().isBlank()) {
            throw new IllegalArgumentException("Le contenu est obligatoire");
        }
        Commentaire commentaire = new Commentaire(null, incidentId,
                requete.auteur().trim(), requete.contenu().trim(), LocalDateTime.now());
        return repository.save(commentaire);
    }
}