package ca.cegep.incidents.controller;

import ca.cegep.incidents.model.ChangementStatut;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.service.IncidentService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ca.cegep.incidents.dto.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** CONTRÔLEUR REST : signalement et suivi des incidents. */
@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final IncidentService service;

    public IncidentController(IncidentService service) {
        this.service = service;
    }

    @GetMapping
    public List<Incident> lister(@RequestParam(required = false) Long localId,
            @RequestParam(required = false) Statut statut, @RequestParam(required = false) Priorite priorite,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return service.rechercher(new CriteresRechercheDto(localId, statut, priorite, dateDebut, dateFin));
    }

    @GetMapping("/{id}")
    public Incident trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Incident creer(@RequestBody IncidentDto incidentDto) {
        return service.creer(incidentDto);
    }

    @PutMapping("/{id}")
    public Incident modifier(@PathVariable Long id, @RequestBody IncidentDto incidentDto) {
        return service.modifier(id, incidentDto);
    }

    @PatchMapping("/{id}/statut")
    public Incident changerStatut(@PathVariable Long id, @RequestBody StatutDto statutDto) {
        return service.changerStatut(id, statutDto);
    }

    @PatchMapping("/{id}/assigner")
    public Incident assignerTechnicien(@PathVariable Long id, @RequestBody TechnicienDto technicienDto) {
        return service.assignerTechnicien(id, technicienDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }

    @GetMapping("/{id}/delai-cible")
    public Map<String, Integer> delaiCible(@PathVariable Long id, @RequestParam int heuresEcoulees) {
        Incident incident = service.trouver(id);
        return Map.of("delaiCibleHeures", service.calculerDelaiCibleHeures(incident.getPriorite(), heuresEcoulees));
    }

    @GetMapping("/{id}/historique")
    public ResponseEntity<List<ChangementStatut>> obtenirHistorique(@PathVariable Long id) {
        return ResponseEntity.ok(service.historique(id));
    }

    /**
     * Convertit le texte reçu en enum. Une valeur absente reste {@code null} (le
     * service répond
     * « obligatoire »); une valeur inconnue (ex. « URGENTE ») lève
     * IllegalArgumentException → 400.
     * Temporaire : la PR des DTO remplacera ces Map par des objets typés.
     */
    private static Priorite enPriorite(Object valeur) {
        return valeur == null ? null : Priorite.valueOf(valeur.toString());
    }

    private static Statut enStatut(Object valeur) {
        return valeur == null ? null : Statut.valueOf(valeur.toString());
    }
}