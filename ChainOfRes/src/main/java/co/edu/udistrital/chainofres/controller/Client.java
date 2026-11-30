package co.edu.udistrital.chainofres.controller;

import co.edu.udistrital.chainofres.model.Incident;
import co.edu.udistrital.chainofres.model.IncidentHandler;
import co.edu.udistrital.chainofres.model.IncidentResolution;
import co.edu.udistrital.chainofres.view.IIncidentOutput;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Controlador de casos de uso y cliente (Client) de la cadena de responsabilidad.
 * Orquesta el envío de incidencias hacia el modelo y delega la presentación a la vista.
 */
public class Client {

    private final IncidentHandler handlerChain;
    private final IIncidentOutput output;
    private final List<IncidentResolution> history;

    /**
     * Construye el controlador inyectando la cabeza de la cadena y la salida de la vista.
     *
     * @param handlerChain primer eslabón de la cadena de manejo de incidencias
     * @param output       abstracción de salida para mostrar resultados y errores
     * @throws IllegalArgumentException si alguna dependencia es nula
     */
    public Client(IncidentHandler handlerChain, IIncidentOutput output) {
        if (handlerChain == null || output == null) {
            throw new IllegalArgumentException("Las dependencias de Client no pueden ser nulas.");
        }
        this.handlerChain = handlerChain;
        this.output = output;
        this.history = new ArrayList<>();
    }

    /**
     * Registra y procesa una nueva incidencia operativa a través de la cadena de responsabilidad.
     *
     * @param code          código de la incidencia
     * @param location      estación, troncal o ruta afectada
     * @param description   descripción de la novedad
     * @param severityLevel nivel numérico de severidad (1 = Menor, 2 = Media, 3 = Crítica)
     * @return resultado del procesamiento envuelto en {@link Optional}, o vacío si ocurrió un error de validación
     */
    public Optional<IncidentResolution> reportIncident(
            String code,
            String location,
            String description,
            int severityLevel) {
        try {
            Incident incident = new Incident(code, location, description, severityLevel);
            IncidentResolution resolution = handlerChain.handle(incident);
            history.add(resolution);
            output.showResolution(resolution);
            return Optional.of(resolution);
        } catch (IllegalArgumentException | IllegalStateException e) {
            output.showError(e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Muestra el historial de incidencias procesadas durante la sesión actual.
     *
     * @return copia inmutable del historial de resoluciones
     */
    public List<IncidentResolution> showIncidentHistory() {
        List<IncidentResolution> snapshot = List.copyOf(history);
        output.showHistory(snapshot);
        return snapshot;
    }
}
