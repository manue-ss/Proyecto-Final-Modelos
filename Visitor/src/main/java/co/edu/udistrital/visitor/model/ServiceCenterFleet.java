package co.edu.udistrital.visitor.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Estructura de objetos (ObjectStructure) que gestiona la flota de vehículos
 * en {@code O(1)} por placa y coordina la aplicación individual o por lotes de
 * visitantes.
 */
public class ServiceCenterFleet {

    private final WheelRegistry wheelCatalog;
    private final double epsilon;
    private final int standardBusWheels;
    private final int articulatedBusWheels;
    private final int uberWheels;
    private final int motorcycleWheels;
    private final Map<String, Vehicle> vehiclesByPlate;

    /**
     * Construye la estructura de flota con el catálogo de llantas y los
     * parámetros físicos de los vehículos.
     *
     * @param wheelCatalog         catálogo de llantas disponibles
     * @param epsilon              tolerancia numérica de combustible
     * @param standardBusWheels    ruedas de un bus estándar
     * @param articulatedBusWheels ruedas de un bus articulado
     * @param uberWheels           ruedas de un automóvil Uber
     * @param motorcycleWheels     ruedas de una motocicleta
     */
    public ServiceCenterFleet(
            WheelRegistry wheelCatalog,
            double epsilon,
            int standardBusWheels,
            int articulatedBusWheels,
            int uberWheels,
            int motorcycleWheels) {

        if (wheelCatalog == null) {
            throw new IllegalArgumentException(
                    "El catálogo de llantas de la flota no puede ser nulo.");
        }
        if (!Double.isFinite(epsilon) || epsilon <= 0) {
            throw new IllegalArgumentException(
                    "La tolerancia epsilon debe ser finita y mayor que cero.");
        }
        requirePositiveInt(standardBusWheels, "ruedas de bus estándar");
        requirePositiveInt(articulatedBusWheels, "ruedas de bus articulado");
        requirePositiveInt(uberWheels, "ruedas de Uber");
        requirePositiveInt(motorcycleWheels, "ruedas de motocicleta");

        this.wheelCatalog = wheelCatalog;
        this.epsilon = epsilon;
        this.standardBusWheels = standardBusWheels;
        this.articulatedBusWheels = articulatedBusWheels;
        this.uberWheels = uberWheels;
        this.motorcycleWheels = motorcycleWheels;
        this.vehiclesByPlate = new LinkedHashMap<>();
    }

    public VehicleSnapshot registerBus(
            String plate,
            double tankCapacity,
            double currentFuel,
            int wornWheels,
            String wheelName,
            boolean articulated) {

        WheelSpec spec =
                wheelCatalog.findWheelForVehicleType("Bus", wheelName);
        int totalWheels = articulated
                ? articulatedBusWheels
                : standardBusWheels;
        Bus bus = new Bus(
                plate, tankCapacity, currentFuel, totalWheels,
                wornWheels, articulated, spec, epsilon);
        registerVehicle(bus);
        return bus.toSnapshot();
    }

    public VehicleSnapshot registerUber(
            String plate,
            double tankCapacity,
            double currentFuel,
            int wornWheels,
            String wheelName,
            boolean hybrid) {

        WheelSpec spec =
                wheelCatalog.findWheelForVehicleType("Uber", wheelName);
        Uber uber = new Uber(
                plate, tankCapacity, currentFuel, uberWheels,
                wornWheels, hybrid, spec, epsilon);
        registerVehicle(uber);
        return uber.toSnapshot();
    }

    public VehicleSnapshot registerMotorcycle(
            String plate,
            double tankCapacity,
            double currentFuel,
            int wornWheels,
            String wheelName,
            int engineDisplacementCc) {

        WheelSpec spec =
                wheelCatalog.findWheelForVehicleType("Motorcycle", wheelName);
        Motorcycle motorcycle = new Motorcycle(
                plate,
                tankCapacity,
                currentFuel,
                motorcycleWheels,
                wornWheels,
                engineDisplacementCc,
                spec,
                epsilon
        );
        registerVehicle(motorcycle);
        return motorcycle.toSnapshot();
    }

    public VehicleSnapshot findVehicleSnapshot(String licensePlate) {
        return findVehicleEntity(licensePlate).toSnapshot();
    }

    public List<VehicleSnapshot> getVehicleSnapshots() {
        List<VehicleSnapshot> snapshots =
                new ArrayList<>(vehiclesByPlate.size());
        for (Vehicle vehicle : vehiclesByPlate.values()) {
            snapshots.add(vehicle.toSnapshot());
        }
        return List.copyOf(snapshots);
    }

    public boolean existsVehicle(String licensePlate) {
        if (licensePlate == null || licensePlate.isBlank()) {
            return false;
        }
        String normalized = licensePlate.strip().toUpperCase(Locale.ROOT);
        return vehiclesByPlate.containsKey(normalized);
    }

    public boolean isEmpty() {
        return vehiclesByPlate.isEmpty();
    }

    public ServiceReceipt applyVisitorToVehicle(
            String licensePlate, IVehicleVisitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException(
                    "El visitante no puede ser nulo.");
        }
        return findVehicleEntity(licensePlate).accept(visitor);
    }

    public List<ServiceReceipt> applyVisitorToAll(IVehicleVisitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException(
                    "El visitante no puede ser nulo.");
        }
        if (vehiclesByPlate.isEmpty()) {
            throw new IllegalStateException(
                    "No hay vehículos registrados en la flota.");
        }
        List<ServiceReceipt> receipts = new ArrayList<>(vehiclesByPlate.size());
        for (Vehicle vehicle : vehiclesByPlate.values()) {
            receipts.add(vehicle.accept(visitor));
        }
        return List.copyOf(receipts);
    }

    private void registerVehicle(Vehicle vehicle) {
        String plateKey = vehicle.getLicensePlate();
        if (vehiclesByPlate.containsKey(plateKey)) {
            throw new IllegalArgumentException(
                    "Ya existe un vehículo registrado con la placa "
                            + plateKey + ".");
        }
        vehiclesByPlate.put(plateKey, vehicle);
    }

    private Vehicle findVehicleEntity(String licensePlate) {
        if (licensePlate == null || licensePlate.isBlank()) {
            throw new IllegalArgumentException(
                    "La placa de búsqueda no puede ser nula ni estar vacía.");
        }
        String normalized = licensePlate.strip().toUpperCase(Locale.ROOT);
        Vehicle vehicle = vehiclesByPlate.get(normalized);
        if (vehicle == null) {
            throw new IllegalArgumentException(
                    "No se encontró un vehículo con la placa "
                            + normalized + ".");
        }
        return vehicle;
    }

    private static void requirePositiveInt(int value, String label) {
        if (value <= 0) {
            throw new IllegalArgumentException(
                    "El parámetro '" + label + "' debe ser mayor que cero.");
        }
    }
}
