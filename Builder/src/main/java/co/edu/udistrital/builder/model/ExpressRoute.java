package co.edu.udistrital.builder.model;

import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

/**
 * Producto inmutable del patrón Builder que representa una ruta de despacho
 * expreso validada dentro del sistema de transporte público.
 */
public final class ExpressRoute {

    private final String serviceProfile;
    private final String origin;
    private final List<String> stops;
    private final String destination;
    private final LocalTime departureTime;
    private final int frequencyMinutes;
    private final TransferPolicy transferPolicy;

    /**
     * Construye una ruta expreso validando todos sus invariantes de dominio.
     *
     * @param serviceProfile   perfil operacional de la ruta
     * @param origin           estación de origen obligatoria
     * @param stops            lista ordenada de paradas intermedias
     * @param destination      estación de destino obligatoria
     * @param departureTime    hora programada de salida obligatoria
     * @param frequencyMinutes frecuencia de despacho en minutos
     * @param transferPolicy   política de transbordo obligatoria
     *
     * @throws IllegalArgumentException si algún parámetro obligatorio es nulo,
     *                                  vacío o inválido
     */
    public ExpressRoute(
            String serviceProfile,
            String origin,
            List<String> stops,
            String destination,
            LocalTime departureTime,
            int frequencyMinutes,
            TransferPolicy transferPolicy) {

        this.serviceProfile = requireNonBlank(serviceProfile,
                "El perfil de servicio es obligatorio y no puede estar vacío.");
        this.origin = requireNonBlank(origin,
                "La estación de origen es obligatoria y no puede estar vacía.");
        this.destination = requireNonBlank(destination,
                "La estación de destino es obligatoria y no puede estar vacía.");

        if (this.origin.equalsIgnoreCase(this.destination)) {
            throw new IllegalArgumentException(
                    "La estación de destino debe ser distinta a la estación de "
                    + "origen.");
        }
        if (departureTime == null) {
            throw new IllegalArgumentException(
                    "La hora de salida es obligatoria y no puede ser nula.");
        }
        if (frequencyMinutes <= 0) {
            throw new IllegalArgumentException(
                    "La frecuencia de despacho debe ser mayor a cero minutos.");
        }
        if (transferPolicy == null) {
            throw new IllegalArgumentException(
                    "La política de transbordo es obligatoria.");
        }

        this.stops = sanitizeStops(stops);
        this.departureTime = departureTime;
        this.frequencyMinutes = frequencyMinutes;
        this.transferPolicy = transferPolicy;
    }

    private static String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    private static List<String> sanitizeStops(List<String> rawStops) {
        if (rawStops == null || rawStops.isEmpty()) {
            return List.of();
        }
        return rawStops.stream()
                .map(stop -> requireNonBlank(stop,
                "Cada parada intermedia debe tener un nombre válido."))
                .toList();
    }

    public String getServiceProfile() {
        return serviceProfile;
    }

    public String getOrigin() {
        return origin;
    }

    /**
     * Retorna una lista inmutable con las paradas intermedias de la ruta.
     *
     * @return lista inmutable de paradas intermedias
     */
    public List<String> getStops() {
        return stops;
    }

    public String getDestination() {
        return destination;
    }

    public LocalTime getDepartureTime() {
        return departureTime;
    }

    public int getFrequencyMinutes() {
        return frequencyMinutes;
    }

    public TransferPolicy getTransferPolicy() {
        return transferPolicy;
    }

    /**
     * Indica si la ruta realiza paradas intermedias entre origen y destino.
     *
     * @return {@code true} si no tiene paradas intermedias
     */
    public boolean isDirect() {
        return stops.isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ExpressRoute that)) {
            return false;
        }
        return frequencyMinutes == that.frequencyMinutes
                && Objects.equals(serviceProfile, that.serviceProfile)
                && Objects.equals(origin, that.origin)
                && Objects.equals(stops, that.stops)
                && Objects.equals(destination, that.destination)
                && Objects.equals(departureTime, that.departureTime)
                && transferPolicy == that.transferPolicy;
    }

    @Override
    public int hashCode() {
        return Objects.hash(serviceProfile, origin, stops, destination,
                departureTime, frequencyMinutes, transferPolicy);
    }
}
