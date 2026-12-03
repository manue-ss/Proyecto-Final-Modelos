package co.edu.udistrital.prototype;

import java.util.List;

/**
 * Prototipo concreto de programación horaria para operación de día valle, con
 * clonación profunda para ajustes operativos sin modificar el original.
 */
class OffPeakSchedule extends AbstractScheduleTemplate {

    /**
     * Clave predeterminada del prototipo de día valle.
     */
    static final String DEFAULT_KEY = "OFF_PEAK";

    /**
     * Nombre predeterminado del prototipo de día valle.
     */
    static final String DEFAULT_NAME = "Día Valle";

    /**
     * Crea una plantilla de día valle con el intervalo y tramos iniciales dados.
     *
     * @param dispatchIntervalMinutes intervalo de despacho en minutos (mayor que 0)
     * @param initialSegments       tramos horarios iniciales
     * @throws IllegalArgumentException si el intervalo es menor o igual a cero
     */
    OffPeakSchedule(int dispatchIntervalMinutes, List<TimeSegment> initialSegments) {
        super(DEFAULT_KEY, DEFAULT_NAME, dispatchIntervalMinutes, initialSegments);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ScheduleTemplate cloneTemplate() {
        return new OffPeakSchedule(getDispatchIntervalMinutes(), deepCopySegments());
    }
}