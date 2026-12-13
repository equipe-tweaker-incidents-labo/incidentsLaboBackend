package ca.cegep.incidents.service;

import ca.cegep.incidents.dto.*;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.ChangementStatut;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.PosteRepository;
import ca.cegep.incidents.repository.ChangementStatutRepository;
import java.time.Clock;


import org.springframework.stereotype.Service;

import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/** Logique métier des incidents. */
@Service
public class IncidentService {


    private static final Logger LOG = LoggerFactory.getLogger(IncidentService.class);
    private final IncidentRepository repository;
    private final PosteRepository posteRepository;
    private final ChangementStatutRepository changementStatutRepository;
    private final Clock clock;


    public IncidentService(IncidentRepository repository, PosteRepository posteRepository, ChangementStatutRepository changementStatutRepository, Clock clock) {
        this.repository = repository;
        this.posteRepository = posteRepository;
        this.changementStatutRepository = changementStatutRepository;
        this.clock = clock;
    }

    public List<Incident> lister() {
        return repository.findAll();
    }

    public Incident trouver(Long id) {
        return repository.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Incident", id));
    }

    /** Bogue 1 - Correction : Incident est créer avec un poste qui doit exister */
    public Incident creer(IncidentDto incidentDto) {
        validationDesChamps(incidentDto);
        verifierPosteExiste(incidentDto);
         LocalDateTime maintenant = LocalDateTime.now(clock);


        Incident incident = new Incident(null, incidentDto.description(), incidentDto.priorite(), Statut.OUVERT,
                incidentDto.posteId(),
                maintenant,
                formaterTechnicienSiPresent(incidentDto.technicienAssigne()));

        Incident sauvegarde = repository.save(incident);
        changementStatutRepository.save(new ChangementStatut(
            null, sauvegarde.getId(), null, Statut.OUVERT, maintenant
        ));
        
        return sauvegarde;

        
    }

    /** Bogue 1 - Correction : Le poste de l'Incident est modifié avec un poste qui doit exister */ 
    /** Bogue 2 - Correction : Un incident ferme n'est plus modifiable */ 
    public Incident modifier(Long id, IncidentDto incidentDto) {
        Incident incident = trouver(id);
        if (incident.getStatut() == Statut.FERME) {
            throw new IllegalStateException("Un incident fermé ne peut pas être modifié.");
        }
        validationDesChamps(incidentDto);
        verifierPosteExiste(incidentDto);
        incident.setDescription(incidentDto.description());
        incident.setPriorite(incidentDto.priorite());
        incident.setPosteId(incidentDto.posteId());
        incident.setTechnicienAssigne(formaterTechnicienSiPresent(incidentDto.technicienAssigne()));

        return repository.save(incident);
    }

    public void supprimer(Long id) {
        trouver(id);
        repository.deleteById(id);
    }

    /** Bogue 3 - Correction : Les changements de statut interdit sont bloque et refuse */
    public Incident changerStatut(Long id, StatutDto statutDto) {
        Incident incident = trouver(id);
        Statut ancienStatut = incident.getStatut();
        Statut nouveauStatut = statutDto.nouveauStatut();

        if (nouveauStatut == null) {
            throw new IllegalArgumentException("Le nouveau statut est obligatoire");
        }
        if (!ancienStatut.peutPasserA(nouveauStatut)) {
            throw new IllegalStateException("Transition interdite : " + ancienStatut + " vers " + nouveauStatut);
        }

        incident.setStatut(nouveauStatut);
        LocalDateTime maintenant = LocalDateTime.now(clock);
        Incident save = repository.save(incident);
        
        changementStatutRepository.save(
                new ChangementStatut(null, save.getId(), ancienStatut, nouveauStatut, maintenant)
        );
        return save;
    }
    
    /** Bogue 4 - Correction : Statut ne change que s'il est ouvert */
    /** Bogue 5 - Correction : Nom du technicien normalise */
    public Incident assignerTechnicien(Long id, TechnicienDto technicienDto) {
        Incident incident = trouver(id);
        Statut ancienStatut = incident.getStatut();

        incident.setTechnicienAssigne(NomTechnicien.formater(technicienDto.technicien()));

        passerAAssigneSiOuvert(incident);

        LOG.info("Technicien {} assigné à l'incident #{}", incident.getTechnicienAssigne(), incident.getId());


        Incident sauvegarde = repository.save(incident);
        // Historique seulement si le statut a vraiment changé (OUVERT -> ASSIGNE)
        if (ancienStatut != sauvegarde.getStatut()) {
            changementStatutRepository.save(
                    new ChangementStatut(null, sauvegarde.getId(), ancienStatut, Statut.ASSIGNE, LocalDateTime.now(clock))
            );
        }
        return sauvegarde;
    }

    public List<ChangementStatut> historique(Long id) {
        trouver(id);
        return changementStatutRepository.findByIncidentidOrderByDateChangementAsc(id);
    }

    private String formaterTechnicienSiPresent(String technicien) {
        if (technicien == null || technicien.isBlank()) {
            return null;
        }
        return NomTechnicien.formater(technicien);
    }

    private void passerAAssigneSiOuvert(Incident incident) {
        if (incident.getStatut() == Statut.OUVERT) {
            incident.setStatut(Statut.ASSIGNE);
        }
    }

    /**
     * Délai cible de résolution en heures.
     * les facteurs et plafonds sont maintenant nommés dans {@link Priorite}
     */
    public int calculerDelaiCibleHeures(Priorite priorite, int heuresEcoulees) {
        if (priorite == null) {
            throw new IllegalArgumentException("La priorité est obligatoire");
        }
        return priorite.delaiCibleHeures(heuresEcoulees);
    }

    public List<Incident> rechercher(CriteresRechercheDto criteres) {
        if (criteres == null) {
            return lister();
        }
        validerDates(criteres);
        Optional<Set<Long>> posteIdsDuLocal = trouverPosteIdsPourLocal(criteres.localId());

        return repository.findAll().stream()
                .filter(incident -> correspondCriteresRecherche(incident, criteres, posteIdsDuLocal)).toList();
    }

    private void verifierPosteExiste(IncidentDto incidentDto) {
        posteRepository.findById(incidentDto.posteId())
                .orElseThrow(() -> new RessourceIntrouvableException("Poste", incidentDto.posteId()));
    }

    /** Bogue 6 - Correction : champs validés avant le poste, donc 400 au lieu de 500 si posteId est absent */
    private void validationDesChamps(IncidentDto incidentDto) {
        if (incidentDto.description() == null || incidentDto.description().isBlank()) {
            throw new IllegalArgumentException("La description est obligatoire");
        }
        if (incidentDto.priorite() == null) {
            throw new IllegalArgumentException("La priorité est obligatoire");
        }
        if (incidentDto.posteId() == null) {
            throw new IllegalArgumentException("Le posteId est obligatoire");
        }
    }

    private void validerDates(CriteresRechercheDto criteres) {
        LocalDate debut = criteres.dateDebut();
        LocalDate fin = criteres.dateFin();
        if (debut != null && fin != null && debut.isAfter(fin)) {
            throw new IllegalArgumentException("La date de début ne peut pas être après la date de fin.");
        }
    }

    private boolean correspondCriteresRecherche(Incident incident, CriteresRechercheDto criteres,
            Optional<Set<Long>> posteIdsDuLocal) {
        if (!appartientAuLocal(incident, posteIdsDuLocal)) {
            return false;
        }
        if (criteres.statut() != null && incident.getStatut() != criteres.statut()) {
            return false;
        }
        if (criteres.priorite() != null && incident.getPriorite() != criteres.priorite()) {
            return false;
        }
        return verifierPlageDates(incident.getDateSignalement(), criteres.dateDebut(), criteres.dateFin());
    }

    private boolean appartientAuLocal(Incident incident, Optional<Set<Long>> posteIdsDuLocal) {
        if (posteIdsDuLocal.isEmpty()) {
            return true;
        }
        Long posteId = incident.getPosteId();
        return posteId != null && posteIdsDuLocal.get().contains(posteId);
    }

    private Optional<Set<Long>> trouverPosteIdsPourLocal(Long localId) {
        if (localId == null) {
            return Optional.empty();
        }
        return Optional.of(posteRepository.findAll().stream().filter(poste -> localId.equals(poste.getLocalId()))
                .map(Poste::getId).collect(Collectors.toSet()));
    }

    private boolean verifierPlageDates(LocalDateTime dateSignalement, LocalDate dateDebut, LocalDate dateFin) {
        if (dateDebut == null && dateFin == null) {
            return true;
        }
        if (dateSignalement == null) {
            return false;
        }

        LocalDate date = dateSignalement.toLocalDate();

        if (dateDebut != null && date.isBefore(dateDebut)) {
            return false;
        }
        return dateFin == null || !date.isAfter(dateFin);
    }
}
