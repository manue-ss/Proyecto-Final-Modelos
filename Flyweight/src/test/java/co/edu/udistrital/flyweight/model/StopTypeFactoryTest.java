package co.edu.udistrital.flyweight.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StopTypeFactoryTest {

    private StopTypeFactory factory;

    @BeforeEach
    void setUp() {
        factory = new StopTypeFactory();
    }

    @Test
    void returnsSameInstanceForRepeatedTypeKey() {
        IStopType first = factory.getStopType(
                "troncal",
                "Estación Troncal",
                "icon_troncal",
                "Rojo",
                250);
        IStopType second = factory.getStopType(
                "  TRONCAL ",
                "Otra categoría ignorada",
                "otro_icono",
                "Azul",
                999);

        assertSame(first, second);
        assertEquals(1, factory.getUniqueTypeCount());
        assertEquals("Estación Troncal", second.getCategory());
        assertEquals(250, second.getStandardCapacity());
    }

    @Test
    void stopTypeIntrinsicStateIsImmutable() {
        assertTrue(Modifier.isFinal(StopType.class.getModifiers()));
        for (Field field : StopType.class.getDeclaredFields()) {
            assertTrue(Modifier.isPrivate(field.getModifiers()));
            assertTrue(Modifier.isFinal(field.getModifiers()));
        }
        for (Method method : StopType.class.getDeclaredMethods()) {
            assertFalse(method.getName().startsWith("set"));
        }
    }

    @Test
    void throwsOnNullOrBlankKeyOrAttributes() {
        assertThrows(IllegalArgumentException.class, () ->
                factory.getStopType(null, "Bus", "icon", "Verde", 50));
        assertThrows(IllegalArgumentException.class, () ->
                factory.getStopType("   ", "Bus", "icon", "Verde", 50));
        assertThrows(IllegalArgumentException.class, () ->
                factory.getStopType("ALIM", "", "icon", "Verde", 50));
        assertThrows(IllegalArgumentException.class, () ->
                factory.getStopType("ALIM", "Bus", null, "Verde", 50));
        assertThrows(IllegalArgumentException.class, () ->
                factory.getStopType("ALIM", "Bus", "icon", " ", 50));
        assertThrows(IllegalArgumentException.class, () ->
                factory.getStopType("ALIM", "Bus", "icon", "Verde", 0));
    }

    @Test
    void getRegisteredTypeReturnsCachedOrThrowsWhenMissing() {
        IStopType created = factory.getStopType("ZONAL", "Bus Zonal", "icon_zonal", "Azul", 40);
        assertSame(created, factory.getRegisteredType("zonal"));
        assertTrue(factory.containsType("ZONAL"));
        assertFalse(factory.containsType("INEXISTENTE"));

        assertThrows(IllegalArgumentException.class, () -> factory.getRegisteredType("INEXISTENTE"));
        assertThrows(IllegalArgumentException.class, () -> factory.getRegisteredType(null));
    }
}
