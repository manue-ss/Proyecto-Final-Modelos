package co.edu.udistrital.chainofres.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Manejador base (Handler) del patrón GoF Chain of Responsibility para el escalamiento
 * de incidencias operativas en ruta según su severidad.
 */
public abstract class IncidentHandler {

    private IncidentHandler next;

    /**
     * Enlaza el siguiente eslabón de la cadena de escalamiento.
     *
     * @param next manejador sucesor, o {@code null} para finalizar la cadena
     * @return el manejador sucesor recibido para permitir encadenamiento fluido
     * @throws IllegalArgumentException si se intenta enlazar un manejador consigo mismo
     */
    public IncidentHandler setNext(IncidentHandler next) {
        if (next == this) {
            throw new IllegalArgumentException("Un manejador no puede enlazarse consigo mismo.");
        }
        this.next = next;
        return next;
    }

    /**
     * Obtiene el siguiente manejador configurado en la cadena.
     *
     * @return siguiente eslabón o {@code null} si es el último
     */
    public IncidentHandler getNext() {
        return next;
    }

    /**
     * Procesa la incidencia si corresponde a este nivel o la escala al siguiente eslabón.
     *
     * @param incident incidencia operativa a evaluar
     * @return resultado del procesamiento con la traza de escalamiento
     * @throws IllegalArgumentException si la incidencia es {@code null}
     */
    public final IncidentResolution handle(Incident incident) {
        if (incident == null) {
            throw new IllegalArgumentException("La incidencia a procesar no puede ser nula.");
        }
        return handleRecursive(incident, new ArrayList<>());
    }

    private IncidentResolution handleRecursive(Incident incident, List<String> trace) {
        if (canHandle(incident)) {
            String action = process(incident);
            trace.add(getHandlerName() + ": atendida");
            return new IncidentResolution(incident, true, getHandlerName(), action, trace);
        }
        if (next != null) {
            trace.add(getHandlerName() + ": escalada");
            return next.handleRecursive(incident, trace);
        }
        trace.add(getHandlerName() + ": sin siguiente eslabón");
        return new IncidentResolution(
                incident,
                false,
                null,
                "Incidencia no atendida: se alcanzó el final de la cadena sin un eslabón competente.",
                trace);
    }

    /**
     * Indica si este eslabón es competente para resolver la incidencia.
     *
     * @param incident incidencia evaluada
     * @return {@code true} si este nivel debe atenderla
     */
    protected abstract boolean canHandle(Incident incident);

    /**
     * Retorna el nombre legible del nivel operativo que representa este eslabón.
     *
     * @return nombre del nivel operativo
     */
    protected abstract String getHandlerName();

    /**
     * Ejecuta la acción operativa correspondiente a la resolución en este nivel.
     *
     * @param incident incidencia atendida
     * @return descripción de la acción ejecutada
     */
    protected abstract String process(Incident incident);
}
