// Archivo: ClientVisitor.java | Paquete: co.edu.udistrital.visitor
package co.edu.udistrital.visitor;

import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.IOut;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Única clase pública del módulo Visitor que actúa como Fachada (ClientVisitor).
 * Oculta a nivel de paquete todas las clases del dominio (vehículos, visitantes y registro),
 * expone métodos de creación y ejecución que retornan cadenas crudas con delimitador para la GUI,
 * y utiliza la salida de consola únicamente para trazas de control y depuración.
 */
public class ClientVisitor {

    private final IServiceCenterFleet fleet;
    private IVehicleVisitor gasStationVisitor;
    private final IVehicleVisitor workshopVisitor;
    private final IOut debugOut;

    /**
     * Construye la fachada ClientVisitor inicializando sus componentes internos
     * y conectando la salida de consola para mensajes de control y depuración.
     */
    public ClientVisitor() {
        this(
                new ServiceCenterFleet(),
                new GasStationVisitor(),
                new MechanicWorkshopVisitor(),
                new IOFactory().consoleOut()
        );
    }

    /**
     * Construye la fachada ClientVisitor inyectando la salida de control por consola.
     *
     * @param debugOut abstracción de salida para mensajes de control/depuración
     */
    public ClientVisitor(IOut debugOut) {
        this(
                new ServiceCenterFleet(),
                new GasStationVisitor(),
                new MechanicWorkshopVisitor(),
                debugOut
        );
    }

    /**
     * Constructor de paquete (package-private) para inyección de dependencias en pruebas unitarias.
     */
    ClientVisitor(
            IServiceCenterFleet fleet,
            IVehicleVisitor gasStationVisitor,
            IVehicleVisitor workshopVisitor,
            IOut debugOut) {

        if (fleet == null || gasStationVisitor == null || workshopVisitor == null || debugOut == null) {
            throw new IllegalArgumentException("Las dependencias internas de ClientVisitor no pueden ser nulas.");
        }
        this.fleet = fleet;
        this.gasStationVisitor = gasStationVisitor;
        this.workshopVisitor = workshopVisitor;
        this.debugOut = debugOut;
        this.debugOut.showLine("[VISITOR-DEBUG] Fachada ClientVisitor inicializada.");
    }

    /**
     * Crea y registra un vehículo Bus usando la llanta predeterminada registrada en el sistema.
     *
     * @param licensePlate placa del bus
     * @param tankCapacity capacidad del tanque en galones
     * @param currentFuel  combustible actual en galones
     * @param wornWheels   cantidad de ruedas desgastadas
     * @return cadena cruda con delimitador que representa el estado del Bus creado
     */
    public String createBus(String licensePlate, double tankCapacity, double currentFuel, int wornWheels) {
        return createBus(licensePlate, tankCapacity, currentFuel, wornWheels, null);
    }

    /**
     * Crea y registra un vehículo Bus especificando el nombre de la llanta del registro.
     *
     * @param licensePlate placa del bus
     * @param tankCapacity capacidad del tanque en galones
     * @param currentFuel  combustible actual en galones
     * @param wornWheels   cantidad de ruedas desgastadas
     * @param wheelName    nombre de la llanta registrada (o null para predeterminada)
     * @return cadena cruda con delimitador que representa el estado del Bus creado
     */
    public String createBus(
            String licensePlate,
            double tankCapacity,
            double currentFuel,
            int wornWheels,
            String wheelName) {

        WheelSpec spec = WheelRegistry.findWheelForVehicleType(Bus.class.getSimpleName(), wheelName);
        IVehicle bus = new Bus(licensePlate, tankCapacity, currentFuel, wornWheels, spec);
        return registerInternalVehicle(bus);
    }

    /**
     * Crea y registra un vehículo Uber usando la llanta predeterminada registrada en el sistema.
     *
     * @param licensePlate placa del Uber
     * @param tankCapacity capacidad del tanque en galones
     * @param currentFuel  combustible actual en galones
     * @param wornWheels   cantidad de ruedas desgastadas
     * @return cadena cruda con delimitador que representa el estado del Uber creado
     */
    public String createUber(String licensePlate, double tankCapacity, double currentFuel, int wornWheels) {
        return createUber(licensePlate, tankCapacity, currentFuel, wornWheels, null);
    }

    /**
     * Crea y registra un vehículo Uber especificando el nombre de la llanta del registro.
     *
     * @param licensePlate placa del Uber
     * @param tankCapacity capacidad del tanque en galones
     * @param currentFuel  combustible actual en galones
     * @param wornWheels   cantidad de ruedas desgastadas
     * @param wheelName    nombre de la llanta registrada (o null para predeterminada)
     * @return cadena cruda con delimitador que representa el estado del Uber creado
     */
    public String createUber(
            String licensePlate,
            double tankCapacity,
            double currentFuel,
            int wornWheels,
            String wheelName) {

        WheelSpec spec = WheelRegistry.findWheelForVehicleType(Uber.class.getSimpleName(), wheelName);
        IVehicle uber = new Uber(licensePlate, tankCapacity, currentFuel, wornWheels, spec);
        return registerInternalVehicle(uber);
    }

    /**
     * Crea y registra una Motocicleta usando la llanta predeterminada registrada en el sistema.
     *
     * @param licensePlate placa de la motocicleta
     * @param tankCapacity capacidad del tanque en galones
     * @param currentFuel  combustible actual en galones
     * @param wornWheels   cantidad de ruedas desgastadas
     * @return cadena cruda con delimitador que representa el estado de la Motocicleta creada
     */
    public String createMotorcycle(String licensePlate, double tankCapacity, double currentFuel, int wornWheels) {
        return createMotorcycle(licensePlate, tankCapacity, currentFuel, wornWheels, null);
    }

    /**
     * Crea y registra una Motocicleta especificando el nombre de la llanta del registro.
     *
     * @param licensePlate placa de la motocicleta
     * @param tankCapacity capacidad del tanque en galones
     * @param currentFuel  combustible actual en galones
     * @param wornWheels   cantidad de ruedas desgastadas
     * @param wheelName    nombre de la llanta registrada (o null para predeterminada)
     * @return cadena cruda con delimitador que representa el estado de la Motocicleta creada
     */
    public String createMotorcycle(
            String licensePlate,
            double tankCapacity,
            double currentFuel,
            int wornWheels,
            String wheelName) {

        WheelSpec spec = WheelRegistry.findWheelForVehicleType(Motorcycle.class.getSimpleName(), wheelName);
        IVehicle moto = new Motorcycle(licensePlate, tankCapacity, currentFuel, wornWheels, spec);
        return registerInternalVehicle(moto);
    }

    /**
     * Método fábrica unificado para crear y registrar cualquier tipo de vehículo desde la GUI.
     *
     * @param vehicleType  tipo de vehículo ("Bus", "Uber", "Motorcycle")
     * @param licensePlate placa del vehículo
     * @param tankCapacity capacidad del tanque en galones
     * @param currentFuel  combustible actual en galones
     * @param wornWheels   cantidad de ruedas desgastadas
     * @param wheelName    nombre de la llanta seleccionada (o null para predeterminada)
     * @return cadena cruda con delimitador que representa el estado del vehículo creado
     */
    public String createVehicle(
            String vehicleType,
            String licensePlate,
            double tankCapacity,
            double currentFuel,
            int wornWheels,
            String wheelName) {

        if (vehicleType == null || vehicleType.trim().isEmpty()) {
            throw new IllegalArgumentException("El tipo de vehículo no puede ser nulo ni vacío.");
        }
        String normalizedType = vehicleType.trim();
        if (Bus.class.getSimpleName().equalsIgnoreCase(normalizedType)) {
            return createBus(licensePlate, tankCapacity, currentFuel, wornWheels, wheelName);
        }
        if (Uber.class.getSimpleName().equalsIgnoreCase(normalizedType)) {
            return createUber(licensePlate, tankCapacity, currentFuel, wornWheels, wheelName);
        }
        if (Motorcycle.class.getSimpleName().equalsIgnoreCase(normalizedType)
                || "Motocicleta".equalsIgnoreCase(normalizedType)) {
            return createMotorcycle(licensePlate, tankCapacity, currentFuel, wornWheels, wheelName);
        }
        throw new IllegalArgumentException("Tipo de vehículo no soportado: " + vehicleType);
    }

    /**
     * Registra un nuevo tipo de llanta en el catálogo dinámico del sistema.
     *
     * @param vehicleType tipo de vehículo compatible ("Bus", "Uber", "Motorcycle")
     * @param wheelName   nombre o especificación de la llanta
     * @param unitPrice   precio unitario (> 0)
     * @return cadena cruda con delimitador que describe la llanta registrada
     */
    public String registerWheelOption(String vehicleType, String wheelName, double unitPrice) {
        WheelSpec registered = WheelRegistry.registerWheel(vehicleType, wheelName, unitPrice);
        debugOut.showLine("[VISITOR-DEBUG] Método registerWheelOption ejecutado -> "
                + registered.getVehicleType() + ": " + registered.getName());
        return registered.toString();
    }

    /**
     * Reconfigura las tarifas por galón de la estación de servicio.
     *
     * @param dieselPrice         precio por galón de diésel para Bus
     * @param gasolinePrice       precio por galón de gasolina para Uber
     * @param motorcycleFuelPrice precio por galón de combustible para Motorcycle
     */
    public void configureGasStationPrices(double dieselPrice, double gasolinePrice, double motorcycleFuelPrice) {
        this.gasStationVisitor = new GasStationVisitor(dieselPrice, gasolinePrice, motorcycleFuelPrice);
        debugOut.showLine("[VISITOR-DEBUG] Método configureGasStationPrices ejecutado.");
    }

    /**
     * Activa el patrón Visitor aplicando la operación de Estación de Servicio sobre un vehículo.
     *
     * @param licensePlate placa del vehículo a atender
     * @return cadena cruda con delimitador para ser formateada o descompuesta por la GUI
     */
    public String executeGasStation(String licensePlate) {
        debugOut.showLine("[VISITOR-DEBUG] Patrón Visitor activado: GasStationVisitor -> Placa: " + licensePlate);
        return fleet.applyVisitorToVehicle(licensePlate, gasStationVisitor);
    }

    /**
     * Activa el patrón Visitor aplicando la operación de Taller Mecánico sobre un vehículo.
     *
     * @param licensePlate placa del vehículo a atender
     * @return cadena cruda con delimitador para ser formateada o descompuesta por la GUI
     */
    public String executeWorkshop(String licensePlate) {
        debugOut.showLine("[VISITOR-DEBUG] Patrón Visitor activado: MechanicWorkshopVisitor -> Placa: " + licensePlate);
        return fleet.applyVisitorToVehicle(licensePlate, workshopVisitor);
    }

    /**
     * Activa el patrón Visitor aplicando la Estación de Servicio sobre toda la flota registrada.
     *
     * @return lista de cadenas crudas con delimitador para la GUI
     */
    public List<String> executeGasStationOnAll() {
        debugOut.showLine("[VISITOR-DEBUG] Patrón Visitor activado masivamente: GasStationVisitor -> Toda la flota.");
        return fleet.applyVisitorToAll(gasStationVisitor);
    }

    /**
     * Activa el patrón Visitor aplicando el Taller Mecánico sobre toda la flota registrada.
     *
     * @return lista de cadenas crudas con delimitador para la GUI
     */
    public List<String> executeWorkshopOnAll() {
        debugOut.showLine("[VISITOR-DEBUG] Patrón Visitor activado masivamente: MechanicWorkshopVisitor -> Toda la flota.");
        return fleet.applyVisitorToAll(workshopVisitor);
    }

    /**
     * Obtiene la cadena cruda de estado (toString con delimitador) de un vehículo registrado.
     *
     * @param licensePlate placa del vehículo
     * @return cadena cruda de estado para la GUI
     */
    public String getVehicleState(String licensePlate) {
        debugOut.showLine("[VISITOR-DEBUG] Consulta getVehicleState -> Placa: " + licensePlate);
        return fleet.findVehicleByPlate(licensePlate).toString();
    }

    /**
     * Obtiene las cadenas crudas de estado de todos los vehículos registrados en la estructura.
     *
     * @return lista inmutable de cadenas crudas con delimitador para la GUI
     */
    public List<String> getAllVehiclesState() {
        debugOut.showLine("[VISITOR-DEBUG] Consulta getAllVehiclesState ejecutada.");
        List<IVehicle> vehicles = fleet.getVehicles();
        List<String> states = new ArrayList<>(vehicles.size());
        for (IVehicle vehicle : vehicles) {
            states.add(vehicle.toString());
        }
        return Collections.unmodifiableList(states);
    }

    /**
     * Obtiene las especificaciones de llantas registradas para un tipo de vehículo como cadenas crudas.
     *
     * @param vehicleType tipo de vehículo ("Bus", "Uber", "Motorcycle")
     * @return lista inmutable de cadenas crudas de llantas disponibles para poblar menús en la GUI
     */
    public List<String> getRegisteredWheelsForType(String vehicleType) {
        debugOut.showLine("[VISITOR-DEBUG] Consulta getRegisteredWheelsForType -> Tipo: " + vehicleType);
        List<WheelSpec> specs = WheelRegistry.getWheelsForVehicleType(vehicleType);
        List<String> rawSpecs = new ArrayList<>(specs.size());
        for (WheelSpec spec : specs) {
            rawSpecs.add(spec.toString());
        }
        return Collections.unmodifiableList(rawSpecs);
    }

    /**
     * Obtiene el carácter o secuencia de corte de línea configurada en el módulo.
     *
     * @return delimitador de corte de línea
     */
    public String getLineDelimiter() {
        return AppConfig.getLineDelimiter();
    }

    /**
     * Verifica en O(1) si existen vehículos registrados en la estructura.
     *
     * @return true si hay al menos un vehículo registrado
     */
    public boolean hasRegisteredVehicles() {
        return !fleet.isEmpty();
    }

    /**
     * Verifica en O(1) si existe un vehículo registrado con la placa indicada.
     *
     * @param licensePlate placa a verificar
     * @return true si la placa ya está registrada
     */
    public boolean existsVehicleWithPlate(String licensePlate) {
        return fleet.existsVehicle(licensePlate);
    }

    private String registerInternalVehicle(IVehicle vehicle) {
        fleet.registerVehicle(vehicle);
        debugOut.showLine("[VISITOR-DEBUG] Objeto creado y registrado -> "
                + vehicle.getVehicleType() + " [" + vehicle.getLicensePlate() + "]");
        return vehicle.toString();
    }
}
