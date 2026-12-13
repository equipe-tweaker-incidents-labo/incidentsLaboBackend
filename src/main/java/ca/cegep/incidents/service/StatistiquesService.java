package ca.cegep.incidents.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import ca.cegep.incidents.dto.StatistiquesLocalDto;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.ChangementStatut;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Local;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.repository.ChangementStatutRepository;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.LocalRepository;
import ca.cegep.incidents.repository.PosteRepository;

@Service
public class StatistiquesService {
    private final LocalRepository localRepository;
    private final PosteRepository posteRepository;
    private final IncidentRepository incidentRepository;
    private final ChangementStatutRepository changementStatutRepository;

    public StatistiquesService(LocalRepository localRepository, PosteRepository posteRepository,
            IncidentRepository incidentRepository, ChangementStatutRepository changementStatutRepository) {
        this.localRepository = localRepository;
        this.posteRepository = posteRepository;
        this.incidentRepository = incidentRepository;
        this.changementStatutRepository = changementStatutRepository;
    }

    public StatistiquesLocalDto statistiquesPourLocal(Long localId) {
        Local local = localRepository.findById(localId)
                .orElseThrow(() -> new RessourceIntrouvableException("Local", localId));

        Set<Long> posteIds = posteRepository.findAll().stream()
                .filter(poste -> localId.equals(poste.getLocalId()))
                .map(Poste::getId)
                .collect(Collectors.toSet());

        List<Incident> incidents = incidentRepository.findAll().stream()
                .filter(incident -> incident.getPosteId() != null && posteIds.contains(incident.getPosteId()))
                .toList();

        return new StatistiquesLocalDto(local.getId(),
                local.getNom(),
                compterIncidentsOuverts(incidents),
                calculerTempsMoyenResolution(incidents),
                trouverPostePlusSignale(incidents));
    }

    public List<StatistiquesLocalDto> statistiquesTousLocaux() {
        return localRepository.findAll().stream()
                .map(local -> statistiquesPourLocal(local.getId()))
                .toList();
    }

    private long compterIncidentsOuverts(List<Incident> incidents) {
        return incidents.stream()
                .filter(incident -> incident.getStatut() == Statut.OUVERT)
                .count();
    }

    private double calculerTempsMoyenResolution(List<Incident> incidents) {
        Map<Long, LocalDateTime> fermetures = changementStatutRepository.findAll().stream()
                .filter(changement -> changement.getNouveauStatut() == Statut.FERME)
                .collect(
                        Collectors.toMap(
                                ChangementStatut::getIncidentId,
                                ChangementStatut::getDateChangement,
                                (a, b) -> a.isBefore(b) ? a : b));

        return incidents.stream()
                .filter(incident -> incident.getDateSignalement() != null && fermetures.containsKey(incident.getId()))
                .mapToLong(incident -> Duration.between(incident.getDateSignalement().atZone(ZoneId.systemDefault()), fermetures.get(incident.getId()).atZone(ZoneId.systemDefault()))
                        .toMinutes())
                .average().orElse(0.0) / 60.0;
    }

    // null veut dire aucun incident dans le local
    private Long trouverPostePlusSignale(List<Incident> incidents) {
        return incidents.stream()
                .filter(incident -> incident.getPosteId() != null)
                .collect(Collectors.groupingBy(Incident::getPosteId, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }
}
