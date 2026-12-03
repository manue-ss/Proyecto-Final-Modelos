package co.edu.udistrital.composite;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.io.view.LineBreakFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Fachada cliente del patron Composite que administra la jerarquia de zonas,
 * estaciones y andenes, registra pasajeros en andenes y consulta metricas de
 * aforo y saturacion formateadas con {@code CommonIO}.
 */
public class ClientComposite {

    private final IIn input;
    private final IOut output;
    private final Zone rootZone;
    private final List<Platform> platforms;

    /**
     * Construye el cliente con flujos de consola creados mediante
     * {@link IOFactory} y una estructura inicial de red de ejemplo.
     */
    public ClientComposite() {
        this(new IOFactory());
    }

    /**
     * Construye el cliente obteniendo {@link IIn} e {@link IOut} desde la
     * fabrica indicada.
     *
     * @param ioFactory fabrica de E/S de consola
     * @throws IllegalArgumentException si {@code ioFactory} es nulo
     */
    public ClientComposite(IOFactory ioFactory) {
        if (ioFactory == null) {
            throw new IllegalArgumentException("La fabrica de E/S no puede ser nula.");
        }
        this.input = ioFactory.consoleIn();
        this.output = ioFactory.consoleOut();
        this.platforms = new ArrayList<>();
        this.rootZone = buildSampleNetwork();
    }

    /**
     * Construye el cliente inyectando explicitamente la zona raiz y los flujos
     * de entrada y salida.
     *
     * @param rootZone zona raiz de la jerarquia
     * @param input    medio de entrada de datos
     * @param output   medio de salida de datos
     * @throws IllegalArgumentException si alguna dependencia es nula
     */
    public ClientComposite(Zone rootZone, IIn input, IOut output) {
        if (rootZone == null || input == null || output == null) {
            throw new IllegalArgumentException("Las dependencias de ClientComposite no pueden ser nulas.");
        }
        this.rootZone = rootZone;
        this.input = input;
        this.output = output;
        this.platforms = new ArrayList<>();
        collectPlatformsRecursively(rootZone, this.platforms);
    }

    /**
     * Registra pasajeros en el anden indicado y devuelve el reporte crudo
     * delimitado del elemento consultado (anden, estacion o zona).
     *
     * @param targetPlatform anden donde ingresan los pasajeros
     * @param passengers     cantidad de pasajeros a registrar (mayor que cero)
     * @param reportElement  elemento a consultar para el reporte
     * @return cadena cruda delimitada por {@link NetworkElement#FIELD_DELIMITER}
     * @throws IllegalArgumentException si {@code targetPlatform} o {@code reportElement}
     *                                  es nulo, o si el ingreso es invalido
     */
    public String registerAndReport(Platform targetPlatform, int passengers, NetworkElement reportElement) {
        if (targetPlatform == null || reportElement == null) {
            throw new IllegalArgumentException("El anden y el elemento a reportar no pueden ser nulos.");
        }
        targetPlatform.registerPassengers(passengers);
        return reportElement.toRawString();
    }

    /**
     * Obtiene la zona tarifaria raiz configurada en el cliente.
     *
     * @return zona raiz {@link Zone}
     */
    public Zone getRootZone() {
        return rootZone;
    }

    /**
     * Obtiene la lista de andenes registrados en la estructura.
     *
     * @return lista de {@link Platform}
     */
    public List<Platform> getPlatforms() {
        return platforms;
    }

    /**
     * Ejecuta el flujo interactivo por consola para registrar pasajeros en un
     * anden y visualizar los totales agregados de la zona tarifaria.
     */
    public void run() {
        try {
            output.showLine("=== Control de Aforo y Ocupacion de Red (Patron Composite) ===");
            output.showLine(LineBreakFormatter.format(rootZone.toRawString(), NetworkElement.FIELD_DELIMITER));

            for (int i = 0; i < platforms.size(); i++) {
                Platform p = platforms.get(i);
                output.showLine((i + 1) + ". " + p.getName() + " (" + p.getCurrentOccupancy() + "/" + p.getMaxCapacity() + ")");
            }

            output.show("Seleccione numero de anden: ");
            int idx = input.nextInt() - 1;
            if (idx < 0 || idx >= platforms.size()) {
                throw new IllegalArgumentException("Numero de anden fuera de rango.");
            }

            output.show("Ingrese cantidad de pasajeros a registrar: ");
            int passengers = input.nextInt();

            String rawSummary = registerAndReport(platforms.get(idx), passengers, rootZone);
            output.showLine("=== RESUMEN AGREGADO DE ZONA ===");
            output.showLine(LineBreakFormatter.format(rawSummary, NetworkElement.FIELD_DELIMITER));
        } catch (IllegalArgumentException ex) {
            output.showError(ex.getMessage());
        }
    }

    /**
     * Construye una jerarquia inicial de ejemplo con zona, estaciones y
     * andenes.
     *
     * @return zona raiz construida
     */
    private Zone buildSampleNetwork() {
        Zone zone = new Zone("Zona Troncal Norte");

        Station stationA = new Station("Calle 100");
        Platform p1 = new Platform("Anden A1", 120, 60);
        Platform p2 = new Platform("Anden A2", 100, 40);
        stationA.addChild(p1);
        stationA.addChild(p2);

        Station stationB = new Station("Calle 85");
        Platform p3 = new Platform("Anden B1", 150, 75);
        stationB.addChild(p3);

        zone.addChild(stationA);
        zone.addChild(stationB);

        platforms.add(p1);
        platforms.add(p2);
        platforms.add(p3);
        return zone;
    }

    /**
     * Recorre recursivamente el arbol para recolectar los andenes existentes.
     *
     * @param element elemento actual del recorrido
     * @param target  lista destino de andenes
     */
    private static void collectPlatformsRecursively(NetworkElement element, List<Platform> target) {
        if (element instanceof Platform platform) {
            target.add(platform);
        } else if (element instanceof Station station) {
            for (NetworkElement child : station.getChildren()) {
                collectPlatformsRecursively(child, target);
            }
        } else if (element instanceof Zone zone) {
            for (NetworkElement child : zone.getChildren()) {
                collectPlatformsRecursively(child, target);
            }
        }
    }
}