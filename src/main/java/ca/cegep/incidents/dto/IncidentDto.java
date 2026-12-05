package ca.cegep.incidents.dto;

import ca.cegep.incidents.model.Priorite;

public record IncidentDto(
    String description,
    Priorite priorite,
    Long posteId,
    String technicienAssigne
) {}