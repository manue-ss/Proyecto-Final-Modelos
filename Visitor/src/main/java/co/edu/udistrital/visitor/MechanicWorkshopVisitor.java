// Archivo: MechanicWorkshopVisitor.java | Paquete: co.edu.udistrital.visitor
package co.edu.udistrital.visitor;

import java.util.Locale;

/**
 * Visitante concreto interno (package-private) que representa el Taller Mecánico.
 */
class MechanicWorkshopVisitor implements IVehicleVisitor {

    @Override
    public String visit(Bus bus) {
        return processWheelSale(bus);
    }

    @Override
    public String visit(Uber uber) {
        return processWheelSale(uber);
    }

    @Override
    public String visit(Motorcycle motorcycle) {
        return processWheelSale(motorcycle);
    }

    private String processWheelSale(IVehicle vehicle) {
        if (vehicle == null) {
            throw new IllegalArgumentException("El vehículo a atender en el taller no puede ser nulo.");
        }
        int worn = vehicle.getWornWheels();
        if (worn <= 0) {
            throw new IllegalArgumentException(
                    "El vehículo " + vehicle.getLicensePlate() + " no requiere cambio de ruedas.");
        }
        WheelSpec wheelSpec = vehicle.getWheelSpec();
        double unitPrice = wheelSpec.getUnitPrice();

        vehicle.replaceWornWheels(worn);
        double total = worn * unitPrice;
        String delimiter = AppConfig.getLineDelimiter();

        return "Servicio: Taller Mecánico"
                + delimiter + "Vehículo: " + vehicle.getVehicleType() + " (" + vehicle.getLicensePlate() + ")"
                + delimiter + "Pieza vendida: " + wheelSpec.getName()
                + delimiter + "Cantidad instalada: " + worn + " unidad(es)"
                + delimiter + String.format(Locale.US, "Precio unitario: $%.2f", unitPrice)
                + delimiter + String.format(Locale.US, "Total facturado: $%.2f", total);
    }
}
