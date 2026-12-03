package co.edu.udistrital.prototype;

import java.util.List;

/**
 * Prototipo concreto de programación horaria para operación de día hábil en
 * hora pico, con intervalos de despacho reducidos y clonación profunda.
 */
class PeakSchedule extends AbstractScheduleTemplate {

    /**
     * Clave predeterminada del prototipo de hora pico.
     */
    static final String DEFAULT_KEY = "PEAK";

    /**
     * Nombre predeterminado del prototipo de hora pico.
     */
    static final String DEFAULT_NAME = "Día Hábil Hora Pico";

    /**
     * Crea una plantilla de hora pico con el intervalo y tramos iniciales dados.
     *
     * @param dispatchIntervalMinutes intervalo de despacho en minutos (mayor que 0)
     * @param initialSegments       tramos horarios iniciales
     * @throws IllegalArgumentException si el intervalo es menor o igual a cero
     */
    PeakSchedule(int dispatchIntervalMinutes, List<TimeSegment> initialSegments) {
        super(DEFAULT_KEY, DEFAULT_NAME, dispatchIntervalMinutes, initialSegments);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ScheduleTemplate cloneTemplate() {
        return new PeakSchedule(getDispatchIntervalMinutes(), deepCopySegments());
    }
}