package ca.cegep.incidents.model;

import java.time.LocalDateTime;
import java.util.Set;

/** MODÈLE : un incident signalé par un étudiant sur un {@link Poste} d'un local. */
public class Incident implements Identifiable {

    private Long id;
    private String description;
    private Priorite priorite;
    private Statut statut;
    private Long posteId;
    private LocalDateTime dateSignalement;
    private String technicienAssigne;

    public Incident() {
    }

    public Incident(Long id, String description, Priorite priorite, Statut statut, Long posteId,
            LocalDateTime dateSignalement, String technicienAssigne) {
        this.id = id;
        this.description = description;
        this.priorite = priorite;
        this.statut = statut;
        this.posteId = posteId;
        this.dateSignalement = dateSignalement;
        this.technicienAssigne = technicienAssigne;
    }

    /**
     * Transitions permises à partir du statut actuel. Sérialisé en JSON
     * ({@code "transitionsPossibles": [...]}) pour que le frontend n'affiche que les boutons valides.
     */
    public Set<Statut> getTransitionsPossibles() {
        return statut == null ? Set.of() : statut.transitionsPossibles();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Priorite getPriorite() {
        return priorite;
    }

    public void setPriorite(Priorite priorite) {
        this.priorite = priorite;
    }

    public Statut getStatut() {
        return statut;
    }

    public void setStatut(Statut statut) {
        this.statut = statut;
    }

    public Long getPosteId() {
        return posteId;
    }

    public void setPosteId(Long posteId) {
        this.posteId = posteId;
    }

    public LocalDateTime getDateSignalement() {
        return dateSignalement;
    }

    public void setDateSignalement(LocalDateTime dateSignalement) {
        this.dateSignalement = dateSignalement;
    }

    public String getTechnicienAssigne() {
        return technicienAssigne;
    }

    public void setTechnicienAssigne(String technicienAssigne) {
        this.technicienAssigne = technicienAssigne;
    }
}
