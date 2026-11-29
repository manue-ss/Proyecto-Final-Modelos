// Archivo: GasStationVisitor.java | Paquete: co.edu.udistrital.visitor
package co.edu.udistrital.visitor;

import java.util.Locale;

/**
 * Visitante concreto interno (package-private) que representa la Estación de Servicio.
 */
class GasStationVisitor implements IVehicleVisitor {

    private final double dieselPricePerGallon;
    private final double gasolinePricePerGallon;
    private final double motorcycleFuelPricePerGallon;

    GasStationVisitor() {
        this(
                AppConfig.getDouble("station.price.diesel"),
                AppConfig.getDouble("station.price.gasoline"),
                AppConfig.getDouble("station.price.motorcycle")
        );
    }

    GasStationVisitor(
            double dieselPricePerGallon,
            double gasolinePricePerGallon,
            double motorcycleFuelPricePerGallon) {

        if (dieselPricePerGallon <= 0 || gasolinePricePerGallon <= 0 || motorcycleFuelPricePerGallon <= 0) {
            throw new IllegalArgumentException("Los precios por galón en la estación deben ser mayores que cero.");
        }
        this.dieselPricePerGallon = dieselPricePerGallon;
        this.gasolinePricePerGallon = gasolinePricePerGallon;
        this.motorcycleFuelPricePerGallon = motorcycleFuelPricePerGallon;
    }

    @Override
    public String visit(Bus bus) {
        return processRefuel(bus, dieselPricePerGallon);
    }

    @Override
    public String visit(Uber uber) {
        return processRefuel(uber, gasolinePricePerGallon);
    }

    @Override
    public String visit(Motorcycle motorcycle) {
        return processRefuel(motorcycle, motorcycleFuelPricePerGallon);
    }

    private String processRefuel(IVehicle vehicle, double unitPrice) {
        if (vehicle == null) {
            throw new IllegalArgumentException("El vehículo a tanquear no puede ser nulo.");
        }
        double missing = vehicle.getMissingFuel();
        if (missing <= 0) {
            throw new IllegalArgumentException(
                    "El tanque del vehículo " + vehicle.getLicensePlate() + " ya está lleno.");
        }
        vehicle.loadFuel(missing);
        double total = missing * unitPrice;
        String delimiter = AppConfig.getLineDelimiter();

        return "Servicio: Estación de Servicio"
                + delimiter + "Vehículo: " + vehicle.getVehicleType() + " (" + vehicle.getLicensePlate() + ")"
                + delimiter + "Combustible: " + vehicle.getFuelSpecification()
                + delimiter + String.format(Locale.US, "Galones suministrados: %.2f gal", missing)
                + delimiter + String.format(Locale.US, "Precio por galón: $%.2f", unitPrice)
                + delimiter + String.format(Locale.US, "Total facturado: $%.2f", total);
    }
}
