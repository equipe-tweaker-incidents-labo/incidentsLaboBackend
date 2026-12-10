package ca.cegep.incidents.service;

import ca.cegep.incidents.dto.*;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.ChangementStatut;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.PosteRepository;
import ca.cegep.incidents.repository.ChangementStatutRepository;
import java.time.Clock;


import org.springframework.stereotype.Service;
import org.hibernate.validator.internal.util.actions.LoadClass;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import java.util.List;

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
                incidentDto.technicienAssigne());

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
            throw new IllegalStateException("Un incident fermer ne peut pas être modifier.");
        }
        validationDesChamps(incidentDto);
        verifierPosteExiste(incidentDto);
        incident.setDescription(incidentDto.description());
        incident.setPriorite(incidentDto.priorite());
        incident.setPosteId(incidentDto.posteId());
        incident.setTechnicienAssigne(incidentDto.technicienAssigne());
        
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

        if (!incident.getStatut().peutPasserA(statutDto.nouveauStatut())) {
            throw new IllegalStateException("Un incident fermé ne peut pas avoir son statut modifié");
        }

        incident.setStatut(statutDto.nouveauStatut());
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

        LOG.info("Technicien " + incident.getTechnicienAssigne() + " assigné à l'incident #" + incident.getId());
        

        Incident sauvegarde = repository.save(incident);
            changementStatutRepository.save(
                    new ChangementStatut(null, sauvegarde.getId(), ancienStatut, Statut.ASSIGNE, LocalDateTime.now(clock))
            );
        return sauvegarde;
    }

    public List<ChangementStatut> historique(Long id) {
        trouver(id);
        return changementStatutRepository.findByIncidentidOrderByDateChangementAsc(id);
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

    
}
