package co.edu.udistrital.builder.view;

import co.edu.udistrital.builder.model.ExpressRoute;
import co.edu.udistrital.io.view.IOut;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

/**
 * Formateador ligero de presentación en consola para rutas de despacho expreso.
 * Construye los textos en español y delega la escritura a {@link IOut}.
 */
public class RouteFormatter {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private final IOut out;

    /**
     * Crea el formateador asociado a una salida abstracta.
     *
     * @param out abstracción de salida
     */
    public RouteFormatter(IOut out) {
        this.out = Objects.requireNonNull(out, "La salida es obligatoria.");
    }

    /**
     * Muestra el menú principal de opciones del módulo.
     */
    public void showMainMenu() {
        out.showLine("");
        out.showLine("===============================================");
        out.showLine("  SISTEMA DE DESPACHO EXPRESO (PATRÓN BUILDER) ");
        out.showLine("===============================================");
        out.showLine("1. Armar ruta de despacho paso a paso");
        out.showLine("2. Consultar rutas construidas en la sesión");
        out.showLine("0. Salir");
        out.show("Seleccione una opción: ");
    }

    /**
     * Muestra el itinerario completo de una ruta construida.
     *
     * @param route ruta a visualizar
     */
    public void showItinerary(ExpressRoute route) {
        out.showLine("");
        out.showLine("----------- ITINERARIO DE DESPACHO ------------");
        out.showLine("Perfil de servicio : " + route.getServiceProfile());
        out.showLine("Estación origen    : " + route.getOrigin());
        if (route.isDirect()) {
            out.showLine("Paradas intermedias: Ninguna (servicio directo)");
        } else {
            out.showLine("Paradas intermedias: " + String.join(" -> ", route.getStops()));
        }
        out.showLine("Estación destino   : " + route.getDestination());
        out.showLine("Hora de salida     : " + route.getDepartureTime().format(TIME_FORMATTER));
        out.showLine("Frecuencia         : Cada " + route.getFrequencyMinutes() + " minutos");
        out.showLine("Política transbordo: " + route.getTransferPolicy().getDescription());
        out.showLine("-----------------------------------------------");
    }

    /**
     * Muestra el listado de rutas construidas en la sesión.
     *
     * @param routes lista de rutas construidas
     */
    public void showRouteHistory(List<ExpressRoute> routes) {
        if (routes.isEmpty()) {
            out.showLine("Aún no se han construido rutas en esta sesión.");
            return;
        }
        out.showLine("");
        out.showLine("Rutas registradas (" + routes.size() + "):");
        for (int i = 0; i < routes.size(); i++) {
            out.showLine("[" + (i + 1) + "]");
            showItinerary(routes.get(i));
        }
    }
}
