package ca.cegep.incidents.model;

import java.time.LocalDateTime;

public class ChangementStatut implements Identifiable {
    private Long id;
    private Long incidentLongId;
    private Statut ancienStatut;
    private Statut nouveauStatut;
    private LocalDateTime dateChangement;

    public ChangementStatut() {

    }

    public ChangementStatut(Long id, Long incidentLongId, Statut ancienStatut, Statut nouveauStatut,LocalDateTime dateChangement){
        this.id = id;
        this.incidentLongId = incidentLongId;
        this.ancienStatut = ancienStatut;
        this.nouveauStatut = nouveauStatut;
        this.dateChangement = dateChangement;
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id){
        this.id = id;
    }

    public Long getIncidentId() {
        return incidentLongId;
    }

    public void setIncidentId(Long incidentId) {
        this.incidentLongId = incidentId;
    }

    public Statut getAncienStatut() {
        return ancienStatut;
    }

    public void setAncienStatut(Statut ancienStatut) {
        this.ancienStatut = ancienStatut;
    }

    public Statut getNouveauStatut() {
        return nouveauStatut;
    }

    public void setNouveauStatut(Statut nouveauStatut) {
        this.nouveauStatut = nouveauStatut;
    }

    public LocalDateTime getDateChangement() {
        return dateChangement;
    }

    public void setDateChangement(LocalDateTime dateChangement) {
        this.dateChangement = dateChangement;
    } 

    
}
