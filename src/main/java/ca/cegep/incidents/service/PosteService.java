package ca.cegep.incidents.service;

import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.repository.LocalRepository;
import ca.cegep.incidents.repository.PosteRepository;
import org.springframework.stereotype.Service;
import ca.cegep.incidents.dto.*;

import java.util.List;
import java.util.stream.Collectors;

/** Logique métier des postes informatiques. */
@Service
public class PosteService {

    private final PosteRepository repository;
    private final LocalRepository localRepository;
    private final IncidentRepository incidentRepository;

    public PosteService(PosteRepository repository, LocalRepository localRepository, IncidentRepository incidentRepository) {
        this.repository = repository;
        this.localRepository = localRepository;
        this.incidentRepository = incidentRepository;
    }

    public List<Poste> lister() {
        return repository.findAll();
    }

    public List<Poste> listerParLocal(PosteDto posteDto) {
        localRepository.findById(posteDto.localId()).orElseThrow(() -> new RessourceIntrouvableException("Local", posteDto.localId()));
        return repository.findByLocalId(posteDto.localId());
    }

    public Poste trouver(Long id) {
        return repository.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Poste", id));
    }
    

    public Poste creer(PosteDto posteDto) {
        if (posteDto.numero() == null || posteDto.numero().isBlank()) {
            throw new IllegalArgumentException("Le numéro du poste est obligatoire");
        }
        if (posteDto.localId() == null) {
            throw new IllegalArgumentException("Le localId est obligatoire");
        }
        verifierEtat(posteDto);
        localRepository.findById(posteDto.localId()).orElseThrow(() -> new RessourceIntrouvableException("Local", posteDto.localId()));
        Poste poste = new Poste(null, posteDto.numero(), posteDto.etat(), posteDto.localId());
        return repository.save(poste);
    }

    public Poste changerEtat(Long id, PosteDto posteDto) {
        Poste poste = trouver(id);
        verifierEtat(posteDto);
        poste.setEtat(posteDto.etat());
        return repository.save(poste);
    }

    private void verifierEtat(PosteDto posteDto) {
        if (posteDto.etat() == null) {
            throw new IllegalArgumentException("L'état du poste est obligatoire");
        }
    }

    public void supprimer(Long id) {
        trouver(id);
        if (!incidentRepository.findByPosteId(id).isEmpty()) {
            throw new IllegalArgumentException("Impossible de supprimer le poste car il contient des incidents");
        }
        repository.deleteById(id);
    }
}
