package ca.cegep.incidents.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HorlogeConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}