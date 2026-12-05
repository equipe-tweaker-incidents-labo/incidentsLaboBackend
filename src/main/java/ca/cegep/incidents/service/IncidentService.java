package ca.cegep.incidents.service;

import ca.cegep.incidents.dto.*;
import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.repository.IncidentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/** Logique métier des incidents. */
@Service
public class IncidentService {

    private final IncidentRepository repository;

    public IncidentService(IncidentRepository repository) {
        this.repository = repository;
    }

    public List<Incident> lister() {
        return repository.findAll();
    }

    public Incident trouver(Long id) {
        return repository.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Incident", id));
    }

    // NOTE (bogue connu, à corriger) : posteId n'est jamais validé ici contre PosteRepository.
    // Un incident peut donc être créé avec un posteId qui ne correspond à aucun poste existant.
    public Incident creer(IncidentDto incidentDto) {

        if (incidentDto.description() == null || incidentDto.description().isBlank()) {
            throw new IllegalArgumentException("La description est obligatoire");
        }
        if (incidentDto.priorite() == null) {
            throw new IllegalArgumentException("La priorité est obligatoire");
        }
        if (incidentDto.posteId() == null) {
            throw new IllegalArgumentException("Le posteId est obligatoire");
        }
        Incident incident = new Incident(null, incidentDto.description(), incidentDto.priorite(), Statut.OUVERT, incidentDto.posteId(),
                LocalDateTime.now(), incidentDto.technicienAssigne());
        return repository.save(incident);
    }

    //bogue corriger
    public Incident modifier(Long id, IncidentDto incidentDto) {
        Incident incident = trouver(id);
        if (incident.getStatut() == Statut.FERME) {
                    throw new IllegalStateException("Un incident fermé ne peut pas être modifié");
        }
        if (incidentDto.description() == null || incidentDto.description().isBlank()) {
            throw new IllegalArgumentException("La description est obligatoire");
        }
        if (incidentDto.priorite() == null) {
            throw new IllegalArgumentException("La priorité est obligatoire");
        }
        if (incidentDto.posteId() == null) {
            throw new IllegalArgumentException("Le posteId est obligatoire");
        }
        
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

    // NOTE (bogue connu, à corriger) : aucune vérification n'empêche de changer le statut d'un
    // incident déjà FERME. Un incident fermé devrait rester immuable.
    //bogue corriger
    public Incident changerStatut(Long id, StatutDto statutDto) {
        Incident incident = trouver(id);

        if (!incident.getStatut().peutPasserA(statutDto.nouveauStatut())) {
            throw new IllegalStateException("Un incident fermé ne peut pas avoir son statut modifié");
        }

        incident.setStatut(statutDto.nouveauStatut());
        return repository.save(incident);
    }

    /**
     * Assigne un technicien à un incident et met à jour son statut.
     * Code smell volontaire (semaine 6) : Long Method — cette méthode mélange validation,
     * mise en forme du nom, journalisation et transition de statut, au lieu de déléguer
     * chacune de ces responsabilités à une méthode dédiée.
     */
    //bogue corriger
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
        }

        System.out.println("Technicien " + incident.getTechnicienAssigne()
                + " assigné à l'incident #" + incident.getId());

        return repository.save(incident);
    }
    
    /**
     * Délai cible de résolution en heures.
     * Réusinage (smells « Magic Numbers » et chaîne de conditions sur une String) : les facteurs et
     * plafonds sont maintenant nommés dans {@link Priorite}, et le calcul n'est écrit qu'une fois.
     */
    public int calculerDelaiCibleHeures(Priorite priorite, int heuresEcoulees) {
        if (priorite == null) {
            throw new IllegalArgumentException("La priorité est obligatoire");
        }
        return priorite.delaiCibleHeures(heuresEcoulees);
    }
}
