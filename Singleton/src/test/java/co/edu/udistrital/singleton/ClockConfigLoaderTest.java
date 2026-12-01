package co.edu.udistrital.singleton;

import co.edu.udistrital.singleton.model.ClockConfig;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClockConfigLoaderTest {

    @Test
    void loadsExternalConfigurationFromSubpackageProperties() {
        ClockConfig config = new ConfigLoader().load();

        assertEquals(LocalTime.of(5, 0), config.initialTime());
        assertEquals(LocalTime.of(5, 0), config.openTime());
        assertEquals(LocalTime.of(23, 0), config.closeTime());
        assertEquals(60_000L, config.tickIntervalMillis());
        assertEquals(1, config.minutesPerTick());
    }

    @Test
    void throwsWhenConfigResourceDoesNotExist() {
        ConfigLoader loader = new ConfigLoader("/co/edu/udistrital/singleton/no-existe.properties");
        assertThrows(IllegalStateException.class, loader::load);
    }
}
