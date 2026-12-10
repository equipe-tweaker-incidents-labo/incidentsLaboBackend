package ca.cegep.incidents.model;

import java.time.LocalDateTime;

public class Commentaire implements Identifiable {

    private Long id;
    private final Long incidentId;
    private final String auteur;
    private final String contenu;
    private final LocalDateTime date;

    public Commentaire(Long id, Long incidentId, String auteur, String contenu, LocalDateTime date) {
        this.id = id;
        this.incidentId = incidentId;
        this.auteur = auteur;
        this.contenu = contenu;
        this.date = date;
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    public Long getIncidentId() {
        return incidentId;
    }

    public String getAuteur() {
        return auteur;
    }

    public String getContenu() {
        return contenu;
    }

    public LocalDateTime getDate() {
        return date;
    }
}