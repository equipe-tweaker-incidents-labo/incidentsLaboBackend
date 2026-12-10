package ca.cegep.incidents.controller;

import ca.cegep.incidents.model.ChangementStatut;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.service.IncidentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ca.cegep.incidents.dto.*;
import ca.cegep.incidents.service.ExportCsvService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Map;

/** CONTRÔLEUR REST : signalement et suivi des incidents. */
@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final IncidentService service;

    private final ExportCsvService exportCsvService;

    public IncidentController(IncidentService service, ExportCsvService exportCsvService) 1{
        this.service = service;
        this.exportCsvService = exportCsvService;
    }

    @GetMapping
    public List<Incident> lister() {
        return service.lister();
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

    @GetMapping(value = "/export", produces = "text/csv; charset=UTF-8")
    public ResponseEntity<byte[]> exporterCsv() {
        byte[] contenu = exportCsvService.genererCsvOctets();

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"incidents.csv\"");
        headers.setContentType(MediaType.parseMediaType("text/csv; charset=UTF-8"));
        headers.setContentLength(contenu.length);

    return new ResponseEntity<>(contenu, headers, HttpStatus.OK);
}

    /**
     * Convertit le texte reçu en enum. Une valeur absente reste {@code null} (le service répond
     * « obligatoire »); une valeur inconnue (ex. « URGENTE ») lève IllegalArgumentException → 400.
     * Temporaire : la PR des DTO remplacera ces Map par des objets typés.
     */
    private static Priorite enPriorite(Object valeur) {
        return valeur == null ? null : Priorite.valueOf(valeur.toString());
    }

    private static Statut enStatut(Object valeur) {
        return valeur == null ? null : Statut.valueOf(valeur.toString());
    }
}
