package ca.cegep.incidents.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

public class NomTechnicienTest {
    @ParameterizedTest
    @CsvSource(delimiter = '/', value = {
            "AnGeL/Angel",
            "william/William",
            "ALEX/Alex",
            "   angel     /Angel",
            "alexandre  TANGUAY/Alexandre Tanguay",
            "JEAN-LUC TROT/Jean-luc Trot",
    })

    void formateLeNom(String brut, String attendu) {
        String resultat = NomTechnicien.formater(brut);
        assertEquals(attendu, resultat);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void refuseUnNomAbsentOuVide(String brut) {
        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> NomTechnicien.formater(brut));
        assertEquals("Le nom du technicien est obligatoire", e.getMessage());
    }
}
