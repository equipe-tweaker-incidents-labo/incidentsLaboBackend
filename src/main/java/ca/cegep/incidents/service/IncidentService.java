package ca.cegep.incidents.service;

import ca.cegep.incidents.dto.*;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.PosteRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/** Logique métier des incidents. */
@Service
public class IncidentService {

    private final IncidentRepository repository;
    private final PosteRepository posteRepository;

    public IncidentService(IncidentRepository repository, PosteRepository posteRepository) {
        this.repository = repository;
        this.posteRepository = posteRepository;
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
        Incident incident = new Incident(null, incidentDto.description(), incidentDto.priorite(), Statut.OUVERT,
                incidentDto.posteId(),
                LocalDateTime.now(), incidentDto.technicienAssigne());
        return repository.save(incident);
    }

    /** Bogue 1 - Correction : Le poste de l'Incident est modifié avec un poste qui doit exister */ 
    public Incident modifier(Long id, IncidentDto incidentDto) {
        Incident incident = trouver(id);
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

    // NOTE (bogue connu, à corriger) : aucune vérification n'empêche de changer le
    // statut d'un
    // incident déjà FERME. Un incident fermé devrait rester immuable.
    // fait
    public Incident changerStatut(Long id, StatutDto statutDto) {
        Incident incident = trouver(id);
        incident.setStatut(statutDto.nouveauStatut());
        return repository.save(incident);
    }

    /**
     * Assigne un technicien à un incident et met à jour son statut.
     * Code smell volontaire (semaine 6) : Long Method — cette méthode mélange
     * validation,
     * mise en forme du nom, journalisation et transition de statut, au lieu de
     * déléguer
     * chacune de ces responsabilités à une méthode dédiée.
     */
    public Incident assignerTechnicien(Long id, TechnicienDto technicienDto) {
        Incident incident = trouver(id);

        String technicien = technicienDto.technicien();
        if (technicien == null || technicien.isBlank()) {
            throw new IllegalArgumentException("Le nom du technicien est obligatoire");
        }

        String nomNettoye = technicien.trim();
        StringBuilder nomMisEnForme = new StringBuilder();
        for (int i = 0; i < nomNettoye.length(); i++) {
            char caractere = nomNettoye.charAt(i);
            if (i == 0) {
                nomMisEnForme.append(Character.toUpperCase(caractere));
            } else {
                nomMisEnForme.append(Character.toLowerCase(caractere));
            }
        }

        incident.setTechnicienAssigne(nomMisEnForme.toString());

        if (incident.getStatut() == Statut.OUVERT) {
            incident.setStatut(Statut.ASSIGNE);
        } else if (incident.getStatut() == Statut.ASSIGNE) {
            incident.setStatut(Statut.ASSIGNE);
        } else if (incident.getStatut() == Statut.EN_COURS) {
            incident.setStatut(Statut.EN_COURS);
        } else {
            incident.setStatut(Statut.ASSIGNE);
        }

        System.out.println("Technicien " + incident.getTechnicienAssigne()
                + " assigné à l'incident #" + incident.getId());

        return repository.save(incident);
    }

    /**
     * Délai cible de résolution en heures.
     * Réusinage (smells « Magic Numbers » et chaîne de conditions sur une String) :
     * les facteurs et
     * plafonds sont maintenant nommés dans {@link Priorite}, et le calcul n'est
     * écrit qu'une fois.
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

    /** Correctif bogue 6 :  L'ajout du Dto à la place du mapping + la validation des champs avant le poste permet de gérer une erreur 500 et de la transformer en erreur 400)
     * Code smell : Duplicated code -> Extract Method
     */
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
