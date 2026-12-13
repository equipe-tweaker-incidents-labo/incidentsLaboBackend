package ca.cegep.incidents.dto;

public record StatistiquesLocalDto(
        Long localId,
        String nomLocal,
        long incidentsOuverts,
        double tempsMoyenResolutionHeures,
        Long postePlusSignaleId) {

}
