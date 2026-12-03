package co.edu.udistrital.proxy;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.io.view.LineBreakFormatter;
import java.util.Locale;

/**
 * Fachada cliente del patron Proxy que permite iniciar sesion con rol
 * {@code PASSENGER} o {@code SUPERVISOR}, consultar rutas observando hits de
 * cache e intentar actualizar tarifas mediante {@link RouteCatalog}.
 */
public class ClientProxy {

    private final IIn input;
    private final IOut output;
    private final RouteCatalog catalog;

    /**
     * Construye el cliente con flujos de consola creados por {@link IOFactory} y
     * un {@link RouteCatalogProxy} sobre {@link RealRouteCatalog}.
     */
    public ClientProxy() {
        this(new IOFactory(), new RouteCatalogProxy(new RealRouteCatalog()));
    }

    /**
     * Construye el cliente inyectando la fabrica de E/S y la implementacion de
     * {@link RouteCatalog}.
     *
     * @param ioFactory fabrica de componentes de consola
     * @param catalog   catalogo o proxy de rutas
     * @throws IllegalArgumentException si {@code ioFactory} o {@code catalog} es nulo
     */
    public ClientProxy(IOFactory ioFactory, RouteCatalog catalog) {
        if (ioFactory == null || catalog == null) {
            throw new IllegalArgumentException("Las dependencias de ClientProxy no pueden ser nulas.");
        }
        this.input = ioFactory.consoleIn();
        this.output = ioFactory.consoleOut();
        this.catalog = catalog;
    }

    /**
     * Obtiene el catalogo o proxy asociado al cliente.
     *
     * @return instancia de {@link RouteCatalog}
     */
    public RouteCatalog getCatalog() {
        return catalog;
    }

    /**
     * Ejecuta el flujo interactivo de consola para iniciar sesion por rol,
     * consultar rutas e intentar actualizar tarifas.
     */
    public void run() {
        output.showLine("=== Catalogo Maestro de Rutas y Tarifas (Patron Proxy) ===");
        output.show("Ingrese rol (PASSENGER o SUPERVISOR): ");
        String role = input.nextLine().trim().toUpperCase(Locale.ROOT);

        boolean running = true;
        while (running) {
            output.showLine("1. Consultar ruta | 2. Actualizar tarifa | 3. Cambiar rol | 4. Salir");
            output.show("Seleccione opcion: ");
            String option = input.nextLine().trim();

            try {
                if ("1".equals(option)) {
                    output.show("Ingrese codigo de ruta (ej. T12, A60, ALIM-01): ");
                    String code = input.nextLine().trim();
                    String rawInfo = catalog.getRouteInfo(code);
                    output.showLine("=== INFORMACION DE RUTA ===");
                    output.showLine(LineBreakFormatter.format(rawInfo, RouteCatalog.FIELD_DELIMITER));
                } else if ("2".equals(option)) {
                    output.show("Ingrese codigo de ruta: ");
                    String code = input.nextLine().trim();
                    output.show("Ingrese nueva tarifa: ");
                    double newFare = input.nextDouble();
                    String rawUpdate = catalog.updateFare(code, newFare, role);
                    output.showLine("=== ACTUALIZACION DE TARIFA ===");
                    output.showLine(LineBreakFormatter.format(rawUpdate, RouteCatalog.FIELD_DELIMITER));
                } else if ("3".equals(option)) {
                    output.show("Nuevo rol (PASSENGER o SUPERVISOR): ");
                    role = input.nextLine().trim().toUpperCase(Locale.ROOT);
                } else if ("4".equals(option)) {
                    running = false;
                } else {
                    output.showError("Opcion no valida: " + option);
                }
            } catch (IllegalArgumentException | SecurityException ex) {
                output.showError(ex.getMessage());
            }
        }
    }
}