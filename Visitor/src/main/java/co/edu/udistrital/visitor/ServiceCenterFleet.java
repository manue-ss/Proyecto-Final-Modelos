// Archivo: ServiceCenterFleet.java | Paquete: co.edu.udistrital.visitor
package co.edu.udistrital.visitor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementación concreta interna (package-private) del participante ObjectStructure.
 */
class ServiceCenterFleet implements IServiceCenterFleet {

    private final Map<String, IVehicle> vehiclesByPlate;

    ServiceCenterFleet() {
        this.vehiclesByPlate = new LinkedHashMap<>();
    }

    @Override
    public void registerVehicle(IVehicle vehicle) {
        if (vehicle == null) {
            throw new IllegalArgumentException("No se puede registrar un vehículo nulo.");
        }
        String plateKey = vehicle.getLicensePlate();
        if (vehiclesByPlate.containsKey(plateKey)) {
            throw new IllegalArgumentException("Ya existe un vehículo registrado con la placa " + plateKey + ".");
        }
        vehiclesByPlate.put(plateKey, vehicle);
    }

    @Override
    public IVehicle findVehicleByPlate(String licensePlate) {
        if (licensePlate == null || licensePlate.trim().isEmpty()) {
            throw new IllegalArgumentException("La placa de búsqueda no puede ser nula ni vacía.");
        }
        String normalized = licensePlate.trim().toUpperCase();
        IVehicle vehicle = vehiclesByPlate.get(normalized);
        if (vehicle == null) {
            throw new IllegalArgumentException("No se encontró un vehículo con la placa " + normalized + ".");
        }
        return vehicle;
    }

    @Override
    public boolean existsVehicle(String licensePlate) {
        if (licensePlate == null || licensePlate.trim().isEmpty()) {
            return false;
        }
        return vehiclesByPlate.containsKey(licensePlate.trim().toUpperCase());
    }

    @Override
    public boolean isEmpty() {
        return vehiclesByPlate.isEmpty();
    }

    @Override
    public List<IVehicle> getVehicles() {
        return Collections.unmodifiableList(new ArrayList<>(vehiclesByPlate.values()));
    }

    @Override
    public String applyVisitorToVehicle(String licensePlate, IVehicleVisitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("El visitante no puede ser nulo.");
        }
        return findVehicleByPlate(licensePlate).accept(visitor);
    }

    @Override
    public List<String> applyVisitorToAll(IVehicleVisitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("El visitante no puede ser nulo.");
        }
        if (vehiclesByPlate.isEmpty()) {
            throw new IllegalArgumentException("No hay vehículos registrados en la estructura.");
        }
        List<String> reports = new ArrayList<>(vehiclesByPlate.size());
        for (IVehicle vehicle : vehiclesByPlate.values()) {
            reports.add(vehicle.accept(visitor));
        }
        return reports;
    }
}
