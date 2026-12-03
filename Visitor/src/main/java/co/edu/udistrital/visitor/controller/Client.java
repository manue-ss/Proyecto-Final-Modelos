package co.edu.udistrital.visitor.controller;

import co.edu.udistrital.visitor.model.IVehicleVisitor;
import co.edu.udistrital.visitor.model.ServiceCenterFleet;
import co.edu.udistrital.visitor.model.ServiceReceipt;
import co.edu.udistrital.visitor.model.WheelRegistry;
import co.edu.udistrital.visitor.model.WheelSpec;
import co.edu.udistrital.visitor.view.IVisitorView;

import java.util.ArrayList;
import java.util.List;

/**
 * Controlador de caja negra que coordina los casos de uso entre la vista y el
 * modelo, recibiendo todas sus dependencias por constructor.
 */
public class Client {

    private final ServiceCenterFleet fleet;
    private final WheelRegistry wheelCatalog;
    private final IVehicleVisitor gasStationVisitor;
    private final IVehicleVisitor workshopVisitor;
    private final IVisitorView view;

    /**
     * Construye el controlador inyectando las dependencias del modelo y de la
     * vista.
     *
     * @param fleet             estructura que gestiona la flota de vehículos
     * @param wheelCatalog      catálogo de especificaciones de llantas
     * @param gasStationVisitor visitante de estación de servicio
     * @param workshopVisitor   visitante de taller mecánico
     * @param view              vista encargada de la presentación y errores
     */
    public Client(
            ServiceCenterFleet fleet,
            WheelRegistry wheelCatalog,
            IVehicleVisitor gasStationVisitor,
            IVehicleVisitor workshopVisitor,
            IVisitorView view) {

        if (fleet == null
                || wheelCatalog == null
                || gasStationVisitor == null
                || workshopVisitor == null
                || view == null) {
            throw new IllegalArgumentException(
                    "Las dependencias inyectadas en Client no pueden ser "
                            + "nulas.");
        }
        this.fleet = fleet;
        this.wheelCatalog = wheelCatalog;
        this.gasStationVisitor = gasStationVisitor;
        this.workshopVisitor = workshopVisitor;
        this.view = view;
    }

    public boolean registerBus(
            String plate,
            double tankCapacity,
            double currentFuel,
            int wornWheels,
            String wheelName,
            boolean articulated) {

        return execute(() -> view.showVehicleRegistered(
                fleet.registerBus(
                        plate, tankCapacity, currentFuel,
                        wornWheels, wheelName, articulated)));
    }

    public boolean registerUber(
            String plate,
            double tankCapacity,
            double currentFuel,
            int wornWheels,
            String wheelName,
            boolean hybrid) {

        return execute(() -> view.showVehicleRegistered(
                fleet.registerUber(
                        plate, tankCapacity, currentFuel,
                        wornWheels, wheelName, hybrid)));
    }

    public boolean registerMotorcycle(
            String plate,
            double tankCapacity,
            double currentFuel,
            int wornWheels,
            String wheelName,
            int engineDisplacementCc) {

        return execute(() -> view.showVehicleRegistered(
                fleet.registerMotorcycle(
                        plate, tankCapacity, currentFuel,
                        wornWheels, wheelName, engineDisplacementCc)));
    }

    public boolean serviceVehicleAtGasStation(String licensePlate) {
        return serviceSingleVehicle(licensePlate, gasStationVisitor);
    }

    public boolean serviceVehicleAtWorkshop(String licensePlate) {
        return serviceSingleVehicle(licensePlate, workshopVisitor);
    }

    public boolean serviceFleetAtGasStation() {
        return serviceEntireFleet(gasStationVisitor);
    }

    public boolean serviceFleetAtWorkshop() {
        return serviceEntireFleet(workshopVisitor);
    }

    public boolean displayFleet() {
        return execute(() -> view.showFleet(fleet.getVehicleSnapshots()));
    }

    public boolean displayWheelOptions(String vehicleTypeCode) {
        return execute(() -> view.showWheelCatalog(
                vehicleTypeCode,
                wheelCatalog.getWheelsForVehicleType(vehicleTypeCode)));
    }

    public boolean registerWheelOption(
            String vehicleTypeCode, String wheelName, double unitPrice) {
        return execute(() -> view.showWheelRegistered(
                wheelCatalog.registerWheel(
                        vehicleTypeCode, wheelName, unitPrice)));
    }

    public List<String> listWheelNames(String vehicleTypeCode) {
        try {
            List<WheelSpec> specs =
                    wheelCatalog.getWheelsForVehicleType(vehicleTypeCode);
            List<String> names = new ArrayList<>(specs.size());
            for (WheelSpec spec : specs) {
                names.add(spec.name());
            }
            return List.copyOf(names);
        } catch (IllegalArgumentException | IllegalStateException e) {
            view.showError(e.getMessage());
            return List.of();
        }
    }

    public boolean hasRegisteredVehicles() {
        return !fleet.isEmpty();
    }

    public boolean existsVehicle(String licensePlate) {
        return fleet.existsVehicle(licensePlate);
    }

    private boolean serviceSingleVehicle(
            String licensePlate, IVehicleVisitor visitor) {
        return execute(() -> {
            view.showVehicleState(fleet.findVehicleSnapshot(licensePlate));
            ServiceReceipt receipt =
                    fleet.applyVisitorToVehicle(licensePlate, visitor);
            view.showServiceReceipt(receipt);
            view.showVehicleState(fleet.findVehicleSnapshot(licensePlate));
        });
    }

    private boolean serviceEntireFleet(IVehicleVisitor visitor) {
        return execute(
                () -> view.showBatchReceipts(fleet.applyVisitorToAll(visitor)));
    }

    private boolean execute(Runnable action) {
        try {
            action.run();
            return true;
        } catch (IllegalArgumentException | IllegalStateException e) {
            view.showError(e.getMessage());
            return false;
        }
    }
}
