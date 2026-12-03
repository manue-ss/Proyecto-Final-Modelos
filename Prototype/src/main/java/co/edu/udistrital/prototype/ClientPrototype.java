package co.edu.udistrital.prototype;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.io.view.LineBreakFormatter;

/**
 * Fachada cliente del patrón Prototype encargada de clonar, personalizar y
 * comparar plantillas de programación horaria de corredores sin mutar los
 * prototipos base registrados.
 */
public class ClientPrototype {

    private final TemplateRegistry registry;
    private final IIn input;
    private final IOut output;

    /**
     * Construye la fachada cliente con un registro de plantillas por defecto y
     * flujos de entrada y salida de consola creados mediante {@link IOFactory}.
     */
    public ClientPrototype() {
        this(new TemplateRegistry(), new IOFactory());
    }

    /**
     * Construye la fachada cliente inyectando el registro de plantillas y una
     * fábrica de E/S para obtener la entrada y salida estándar.
     *
     * @param registry  registro que almacena y clona las plantillas base
     * @param ioFactory fábrica encargada de proveer {@link IIn} e {@link IOut}
     * @throws IllegalArgumentException si {@code registry} o {@code ioFactory} es nulo
     */
    ClientPrototype(TemplateRegistry registry, IOFactory ioFactory) {
        if (registry == null || ioFactory == null) {
            throw new IllegalArgumentException("Las dependencias de ClientPrototype no pueden ser nulas.");
        }
        this.registry = registry;
        this.input = ioFactory.consoleIn();
        this.output = ioFactory.consoleOut();
    }

    /**
     * Construye la fachada cliente inyectando explícitamente el registro y las
     * abstracciones de entrada y salida.
     *
     * @param registry registro que almacena y clona las plantillas base
     * @param input    medio de captura de entrada
     * @param output   medio de visualización de salida
     * @throws IllegalArgumentException si alguna dependencia es nula
     */
    ClientPrototype(TemplateRegistry registry, IIn input, IOut output) {
        if (registry == null || input == null || output == null) {
            throw new IllegalArgumentException("Las dependencias de ClientPrototype no pueden ser nulas.");
        }
        this.registry = registry;
        this.input = input;
        this.output = output;
    }

    /**
     * Clona la plantilla identificada por {@code templateKey}, actualiza su
     * intervalo de despacho y, si se proveen datos completos, agrega un tramo
     * adicional por festivo o desvío.
     *
     * @param templateKey        clave de la plantilla base registrada
     * @param newIntervalMinutes nuevo intervalo de despacho en minutos (mayor que 0)
     * @param extraStart         hora de inicio del tramo adicional, o {@code null}/vacío si no aplica
     * @param extraEnd           hora de fin del tramo adicional, o {@code null}/vacío si no aplica
     * @param extraSection       descripción del tramo adicional, o {@code null}/vacío si no aplica
     * @return representación cruda delimitada de la plantilla clonada y personalizada
     * @throws IllegalArgumentException si la clave no existe o el intervalo es menor o igual a 0
     */
    String cloneAndCustomize(
            String templateKey,
            int newIntervalMinutes,
            String extraStart,
            String extraEnd,
            String extraSection
    ) {
        ScheduleTemplate cloned = registry.cloneFromRegistry(templateKey);
        cloned.setDispatchIntervalMinutes(newIntervalMinutes);
        if (extraStart != null && !extraStart.isBlank()
                && extraEnd != null && !extraEnd.isBlank()
                && extraSection != null && !extraSection.isBlank()) {
            cloned.addSegment(extraStart, extraEnd, extraSection);
        }
        return cloned.toRawString();
    }

    /**
     * Obtiene la plantilla original asociada a {@code templateKey} y construye una
     * cadena comparativa frente a la copia clonada proporcionada.
     *
     * @param templateKey clave de la plantilla original registrada
     * @param clone       plantilla clonada y modificada para comparar
     * @return cadena cruda delimitada que contrasta la plantilla original y el clon
     * @throws IllegalArgumentException si {@code clone} es nulo o la clave no está registrada
     */
    String compareOriginalVsClone(String templateKey, ScheduleTemplate clone) {
        if (clone == null) {
            throw new IllegalArgumentException("La plantilla clonada no puede ser nula.");
        }
        ScheduleTemplate original = registry.getOriginalTemplate(templateKey);
        return "ORIGINAL" + ScheduleTemplate.FIELD_DELIMITER + original.toRawString()
                + ScheduleTemplate.FIELD_DELIMITER
                + "CLON" + ScheduleTemplate.FIELD_DELIMITER + clone.toRawString();
    }

    /**
     * Ejecuta el flujo interactivo por consola para seleccionar una plantilla
     * base, clonar y ajustar su intervalo, agregar opcionalmente un tramo por
     * desvío o festivo y mostrar el resultado formateado.
     *
     * @throws IllegalArgumentException si la clave ingresada no existe, el intervalo
     *                                  no es válido o los datos del tramo son inválidos
     */
    void runConsoleFlow() {
        output.showLine("=== Clonación de Plantillas de Programación Horaria ===");
        output.showLine("Claves disponibles: PEAK (Día Hábil Hora Pico), OFF_PEAK (Día Valle)");

        output.show("Ingrese clave de plantilla a clonar: ");
        String key = input.nextLine();

        output.show("Ingrese nuevo intervalo de despacho (minutos > 0): ");
        int newInterval = input.nextInt();

        output.show("¿Desea agregar tramo por desvío/festivo? (s/n): ");
        String addExtra = input.nextLine();

        ScheduleTemplate cloned = registry.cloneFromRegistry(key);
        cloned.setDispatchIntervalMinutes(newInterval);

        if ("s".equalsIgnoreCase(addExtra != null ? addExtra.trim() : "")) {
            output.show("Hora inicio (ej. 09:00): ");
            String start = input.nextLine();

            output.show("Hora fin (ej. 10:30): ");
            String end = input.nextLine();

            output.show("Tramo del corredor: ");
            String section = input.nextLine();

            cloned.addSegment(start, end, section);
        }

        String comparisonRaw = compareOriginalVsClone(key, cloned);
        output.showLine(LineBreakFormatter.format(comparisonRaw, ScheduleTemplate.FIELD_DELIMITER));
    }
}