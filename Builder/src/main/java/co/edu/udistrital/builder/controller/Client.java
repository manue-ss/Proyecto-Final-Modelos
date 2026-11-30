package co.edu.udistrital.builder.controller;

import co.edu.udistrital.builder.model.DispatchRequest;
import co.edu.udistrital.builder.model.ExpressRoute;
import co.edu.udistrital.builder.model.RouteBuilder;
import co.edu.udistrital.builder.model.RouteDirector;
import co.edu.udistrital.builder.model.TransferPolicy;
import co.edu.udistrital.io.view.IOut;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Controlador de casos de uso que actúa como puente único entre la vista y el modelo
 * de construcción de rutas expreso.
 */
public class Client {

    private final RouteDirector director;
    private final IOut out;
    private final Map<String, RouteBuilder> builders;
    private final List<ExpressRoute> builtRoutes;

    /**
     * Crea el controlador con sus colaboradores inyectados por abstracción.
     *
     * @param director director encargado de orquestar la construcción
     * @param out canal de salida para reportar errores de validación
     * @param builders constructores de ruta disponibles
     */
    public Client(RouteDirector director, IOut out, List<RouteBuilder> builders) {
        this.director = Objects.requireNonNull(director, "El director de rutas es obligatorio.");
        this.out = Objects.requireNonNull(out, "La salida de vista es obligatoria.");
        if (builders == null || builders.isEmpty()) {
            throw new IllegalArgumentException("Debe registrarse al menos un constructor de rutas.");
        }
        Map<String, RouteBuilder> registry = new LinkedHashMap<>();
        for (RouteBuilder builder : builders) {
            if (builder != null) {
                registry.put(builder.getProfileName(), builder);
            }
        }
        if (registry.isEmpty()) {
            throw new IllegalArgumentException("Debe registrarse al menos un constructor válido.");
        }
        this.builders = Map.copyOf(registry);
        this.builtRoutes = new ArrayList<>();
    }

    /**
     * Retorna los nombres de los perfiles de construcción disponibles.
     *
     * @return lista inmutable de perfiles disponibles
     */
    public List<String> getAvailableProfiles() {
        return List.copyOf(builders.keySet());
    }

    /**
     * Retorna las políticas de transbordo disponibles en el dominio.
     *
     * @return lista inmutable de políticas de transbordo
     */
    public List<TransferPolicy> getAvailableTransferPolicies() {
        return List.of(TransferPolicy.values());
    }

    /**
     * Construye una ruta expreso paso a paso delegando en el director y el constructor
     * correspondiente al perfil seleccionado.
     *
     * @param profileName nombre del perfil de constructor
     * @param origin estación de origen
     * @param stops paradas intermedias
     * @param destination estación de destino
     * @param departureTime hora de salida
     * @param frequencyMinutes frecuencia en minutos
     * @param transferPolicy política de transbordo
     * @return ruta construida si es válida, o vacío si ocurrió un error de validación
     */
    public Optional<ExpressRoute> buildExpressRoute(
            String profileName,
            String origin,
            List<String> stops,
            String destination,
            LocalTime departureTime,
            int frequencyMinutes,
            TransferPolicy transferPolicy) {
        try {
            RouteBuilder builder = builders.get(profileName);
            if (builder == null) {
                throw new IllegalArgumentException("Perfil de ruta no disponible: " + profileName);
            }
            DispatchRequest request = new DispatchRequest(
                    origin,
                    stops,
                    destination,
                    departureTime,
                    frequencyMinutes,
                    transferPolicy);
            ExpressRoute route = director.constructRoute(builder, request);
            builtRoutes.add(route);
            return Optional.of(route);
        } catch (IllegalArgumentException | IllegalStateException e) {
            out.showError(e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Retorna el historial de rutas construidas exitosamente en la sesión actual.
     *
     * @return lista inmutable de rutas construidas
     */
    public List<ExpressRoute> getBuiltRoutes() {
        return List.copyOf(builtRoutes);
    }
}
