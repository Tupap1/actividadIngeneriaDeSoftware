package com.btwone.lavadero.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Expone un Clock para que las clases no llamen a LocalDateTime.now() directamente.
 * Así las pruebas pueden fijar la hora (principio de inversión de dependencias).
 */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock() {
        return Clock.system(ZoneId.of("America/Bogota"));
    }
}
