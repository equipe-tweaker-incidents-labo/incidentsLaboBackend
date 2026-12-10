package ca.cegep.incidents.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests de non-régression du réusinage de calculerDelaiCibleHeures : les valeurs attendues sont
 * celles que produisait le code d'origine (chaîne de if sur des String).
 */
class PrioriteTest {

    @ParameterizedTest(name = "{0} après {1} h → {2} h")
    @CsvSource({
            "HAUTE, 1, 2",
            "HAUTE, 2, 4",
            "HAUTE, 100, 4",
            "MOYENNE, 10, 10",
            "MOYENNE, 24, 24",
            "MOYENNE, 50, 24",
            "BASSE, 1, 0",
            "BASSE, 9, 4",
            "BASSE, 144, 72",
            "BASSE, 500, 72"
    })
    void delaiCibleHeures_reproduitLeComportementDOrigine(Priorite priorite, int heures, int attendu) {
        assertEquals(attendu, priorite.delaiCibleHeures(heures));
    }

    @Test
    void delaiCibleHeures_zeroOuNegatif_retourneZero() {
        assertEquals(0, Priorite.HAUTE.delaiCibleHeures(0));
        assertEquals(0, Priorite.MOYENNE.delaiCibleHeures(-5));
    }
}
