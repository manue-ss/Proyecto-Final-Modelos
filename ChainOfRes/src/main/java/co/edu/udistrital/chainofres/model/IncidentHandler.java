package co.edu.udistrital.chainofres.model;

/**
 * Manejador base (Handler) del patrón GoF Chain of Responsibility para el
 * escalamiento de incidencias operativas en ruta según su severidad.
 */
public abstract class IncidentHandler {

    private IncidentHandler next;

    /**
     * Enlaza el siguiente eslabón de la cadena de escalamiento.
     *
     * @param next manejador sucesor, o {@code null} para finalizar la cadena
     *
     * @return el manejador sucesor recibido para encadenamiento fluido
     *
     * @throws IllegalArgumentException si se enlaza un manejador consigo mismo
     */
    public IncidentHandler setNext(IncidentHandler next) {
        if (next == this) {
            throw new IllegalArgumentException(
                    "Un manejador no puede enlazarse consigo mismo.");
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
     * Evalúa y procesa la incidencia o la delega al siguiente eslabón.
     *
     * @param incident incidencia operativa a evaluar
     *
     * @return resultado del procesamiento con la traza de escalamiento
     *
     * @throws IllegalArgumentException si la incidencia es {@code null}
     */
    public abstract IncidentResolution handle(Incident incident);
}
