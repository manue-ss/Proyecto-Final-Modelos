package co.edu.udistrital.builder.model;

import java.time.LocalTime;
import java.util.List;

/**
 * Solicitud estructurada de despacho con los parámetros capturados para construir una ruta.
 *
 * @param origin estación de origen
 * @param stops paradas intermedias solicitadas
 * @param destination estación de destino
 * @param departureTime hora de salida
 * @param frequencyMinutes frecuencia de despacho en minutos
 * @param transferPolicy política de transbordo solicitada
 */
public record DispatchRequest(
        String origin,
        List<String> stops,
        String destination,
        LocalTime departureTime,
        int frequencyMinutes,
        TransferPolicy transferPolicy) {

    /**
     * Normaliza la lista de paradas para evitar referencias nulas o mutables.
     */
    public DispatchRequest {
        stops = stops == null ? List.of() : List.copyOf(stops);
    }
}
