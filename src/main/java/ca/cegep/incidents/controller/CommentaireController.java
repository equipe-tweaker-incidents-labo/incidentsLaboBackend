package ca.cegep.incidents.controller;

import ca.cegep.incidents.dto.CommentaireRequete;
import ca.cegep.incidents.model.Commentaire;
import ca.cegep.incidents.service.CommentaireService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** CONTRÔLEUR REST : commentaires de suivi d'un incident. */
@RestController
@RequestMapping("/api/incidents/{incidentId}/commentaires")
public class CommentaireController {

    private final CommentaireService service;

    public CommentaireController(CommentaireService service) {
        this.service = service;
    }

    @GetMapping
    public List<Commentaire> lister(@PathVariable Long incidentId) {
        return service.lister(incidentId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Commentaire ajouter(@PathVariable Long incidentId, @RequestBody CommentaireRequete requete) {
        return service.ajouter(incidentId, requete);
    }
}