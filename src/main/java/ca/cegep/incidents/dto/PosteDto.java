package ca.cegep.incidents.dto;
import ca.cegep.incidents.model.EtatPoste;

public record PosteDto(
    EtatPoste etat,
    Long localId,
    String numero
) {
    
}
