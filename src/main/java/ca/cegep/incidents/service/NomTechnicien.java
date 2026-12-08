package ca.cegep.incidents.service;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

public class NomTechnicien {
    private NomTechnicien() {
    }

    public static String formater(String brut) {
        if (brut == null || brut.isBlank()) {
            throw new IllegalArgumentException("Le nom du technicien est obligatoire");
        }
        String nettoye = brut.trim();

        return Arrays.stream(nettoye.trim().split("\\s+"))
        .map(NomTechnicien::capitaliser)
        .collect(Collectors.joining(" "));
    }

    private static String capitaliser(String partie) {
        if (partie.isEmpty()) {
            return partie;
        }
        return partie.substring(0, 1).toUpperCase() + partie.substring(1).toLowerCase();
    }
    
}
