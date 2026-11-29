// Archivo: IServiceCenterFleet.java | Paquete: co.edu.udistrital.visitor
package co.edu.udistrital.visitor;

import java.util.List;

/**
 * Interfaz ObjectStructure interna (package-private) que almacena los vehículos registrados.
 */
interface IServiceCenterFleet {

    void registerVehicle(IVehicle vehicle);

    IVehicle findVehicleByPlate(String licensePlate);

    boolean existsVehicle(String licensePlate);

    boolean isEmpty();

    List<IVehicle> getVehicles();

    String applyVisitorToVehicle(String licensePlate, IVehicleVisitor visitor);

    List<String> applyVisitorToAll(IVehicleVisitor visitor);
}
