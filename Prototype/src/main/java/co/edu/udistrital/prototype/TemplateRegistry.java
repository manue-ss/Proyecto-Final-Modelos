package co.edu.udistrital.prototype;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Registro central de prototipos de programación horaria que almacena las
 * plantillas base y entrega clones independientes por clave.
 */
class TemplateRegistry {

    private final Map<String, ScheduleTemplate> prototypes = new LinkedHashMap<>();

    /**
     * Construye el registro e inicializa las plantillas base predeterminadas
     * ({@code PEAK} y {@code OFF_PEAK}).
     */
    TemplateRegistry() {
        registerDefaultTemplates();
    }

    /**
     * Registra las plantillas base iniciales del sistema.
     */
    private void registerDefaultTemplates() {
        register(new PeakSchedule(
                4,
                List.of(
                        new TimeSegment("06:00", "07:30", "Portal Norte - Calle 100"),
                        new TimeSegment("07:30", "09:00", "Calle 100 - Avenida Jiménez")
                )
        ));
        register(new OffPeakSchedule(
                10,
                List.of(
                        new TimeSegment("10:00", "13:00", "Portal Norte - Calle 100"),
                        new TimeSegment("13:00", "16:00", "Calle 100 - Avenida Jiménez")
                )
        ));
    }

    /**
     * Registra o reemplaza una plantilla prototipo bajo su clave normalizada.
     *
     * @param template plantilla a registrar
     * @throws IllegalArgumentException si {@code template} es nulo
     */
    void register(ScheduleTemplate template) {
        if (template == null) {
            throw new IllegalArgumentException("La plantilla no puede ser nula.");
        }
        prototypes.put(normalizeKey(template.getTemplateKey()), template);
    }

    /**
     * Busca la plantilla asociada a {@code key} y devuelve un clon profundo de
     * la misma.
     *
     * @param key clave de la plantilla registrada
     * @return clon independiente de la plantilla solicitada
     * @throws IllegalArgumentException si la clave es nula, está en blanco o no existe
     */
    ScheduleTemplate cloneFromRegistry(String key) {
        ScheduleTemplate prototype = getTemplateOrThrow(key);
        return prototype.cloneTemplate();
    }

    /**
     * Obtiene la referencia a la plantilla original registrada bajo {@code key}.
     *
     * @param key clave de la plantilla registrada
     * @return instancia original de {@link ScheduleTemplate}
     * @throws IllegalArgumentException si la clave es nula, está en blanco o no existe
     */
    ScheduleTemplate getOriginalTemplate(String key) {
        return getTemplateOrThrow(key);
    }

    /**
     * Indica si existe una plantilla registrada para la clave proporcionada.
     *
     * @param key clave a consultar
     * @return {@code true} si existe una plantilla asociada, {@code false} en caso contrario
     */
    boolean containsKey(String key) {
        if (key == null || key.isBlank()) {
            return false;
        }
        return prototypes.containsKey(normalizeKey(key));
    }

    /**
     * Recupera una plantilla registrada o lanza {@link IllegalArgumentException} si
     * la clave no es válida o no se encuentra.
     *
     * @param key clave a buscar
     * @return plantilla encontrada
     * @throws IllegalArgumentException si la clave es nula, vacía o inexistente
     */
    private ScheduleTemplate getTemplateOrThrow(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("La clave de plantilla no puede ser nula o vacía.");
        }
        ScheduleTemplate template = prototypes.get(normalizeKey(key));
        if (template == null) {
            throw new IllegalArgumentException("No existe plantilla registrada con clave: " + key.trim());
        }
        return template;
    }

    /**
     * Normaliza una clave eliminando espacios extremos y convirtiéndola a mayúsculas.
     *
     * @param key clave sin normalizar
     * @return clave normalizada
     */
    private static String normalizeKey(String key) {
        return key.trim().toUpperCase();
    }
}