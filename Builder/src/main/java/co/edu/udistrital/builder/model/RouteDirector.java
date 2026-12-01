package co.edu.udistrital.builder.model;

/**
 * Director del patrón GoF Builder encargado de orquestar en orden estricto los
 * pasos de construcción de una ruta de despacho expreso.
 */
public class RouteDirector {

    /**
     * Orquesta la construcción paso a paso de una ruta sobre el constructor
     * indicado.
     *
     * @param builder constructor concreto que ensambla el producto
     * @param request datos de la solicitud de despacho
     *
     * @return ruta expreso construida y validada
     *
     * @throws IllegalArgumentException si el constructor o la solicitud son
     *                                  nulos o inválidos
     */
    public ExpressRoute constructRoute(RouteBuilder builder, DispatchRequest request) {
        if (builder == null) {
            throw new IllegalArgumentException("El constructor de ruta es obligatorio.");
        }
        if (request == null) {
            throw new IllegalArgumentException("La solicitud de despacho es obligatoria.");
        }
        
        builder.reset();
        builder.setOrigin(request.origin());
        for (String stop : request.stops()) {
            builder.addStop(stop);
        }
        
        builder.setDestination(request.destination());
        builder.setSchedule(request.departureTime(), request.frequencyMinutes());
        builder.setTransferPolicy(request.transferPolicy());
        return builder.build();
    }
}
