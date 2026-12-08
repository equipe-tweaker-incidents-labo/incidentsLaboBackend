package ca.cegep.incidents.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class NomTechnicienTest {
    @ParameterizedTest
    @CsvSource(delimiter = '/', value = {
            "AnGeL/Angel",
            "william/William",
            "ALEX/Alex",
            "   angel     /Angel",
            "je tweak rn/Je Tweak Rn",
            "Bientot-fini youpi/Bientot-fini Youpi",
    })

    void formateLeNom(String brut, String attendu) {
        String resultat = NomTechnicien.formater(brut);
        assertEquals(attendu, resultat);
    }
}
