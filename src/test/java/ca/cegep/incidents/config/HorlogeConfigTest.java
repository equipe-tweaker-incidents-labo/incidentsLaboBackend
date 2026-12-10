package ca.cegep.incidents.config;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.Clock;
import org.junit.jupiter.api.Test;

class HorlogeConfigTest {

    @Test
    void clock_beanParDefaut_retourneUneHorlogeValide() {
        // Arrange : on instancie la classe de configuration
        HorlogeConfig config = new HorlogeConfig();

        // Act : on récupère le bean Clock
        Clock horloge = config.clock();

        // Assert : l'horloge est bien créée et peut fournir un instant
        assertNotNull(horloge);
        assertNotNull(horloge.instant());
    }
}