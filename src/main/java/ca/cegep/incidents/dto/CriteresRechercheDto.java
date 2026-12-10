package ca.cegep.incidents.dto;

import java.time.LocalDate;

import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;

public record CriteresRechercheDto(
        Long localId,
        Statut statut,
        Priorite priorite,
        LocalDate dateDebut,
        LocalDate dateFin) {
}
