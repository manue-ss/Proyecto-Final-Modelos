package co.edu.udistrital.visitor.model;

import java.util.List;

/**
 * Visitante concreto que implementa el suministro diferenciado de combustible
 * según la categoría y variante técnica de cada vehículo.
 */
public class GasStationVisitor implements IVehicleVisitor {

    private final double dieselPrice;
    private final double euroDieselPrice;
    private final double regularGasolinePrice;
    private final double extraGasolinePrice;
    private final int highDisplacementThresholdCc;

    /**
     * Construye el visitante de estación de servicio con sus tarifas por
     * combustible y umbral de cilindraje.
     *
     * @param dieselPrice                 precio por galón de diésel B10
     * @param euroDieselPrice             precio por galón de diésel Euro VI
     * @param regularGasolinePrice        tarifa de gasolina corriente
     * @param extraGasolinePrice          precio por galón de gasolina extra
     * @param highDisplacementThresholdCc umbral de cilindraje en cc
     */
    public GasStationVisitor(
            double dieselPrice,
            double euroDieselPrice,
            double regularGasolinePrice,
            double extraGasolinePrice,
            int highDisplacementThresholdCc) {

        requirePositiveFinite(dieselPrice, "precio de diésel B10");
        requirePositiveFinite(euroDieselPrice, "precio de diésel Euro VI");
        requirePositiveFinite(
                regularGasolinePrice, "precio de gasolina corriente");
        requirePositiveFinite(extraGasolinePrice, "precio de gasolina extra");
        if (highDisplacementThresholdCc <= 0) {
            throw new IllegalArgumentException(
                    "El umbral de cilindraje debe ser mayor que cero.");
        }
        this.dieselPrice = dieselPrice;
        this.euroDieselPrice = euroDieselPrice;
        this.regularGasolinePrice = regularGasolinePrice;
        this.extraGasolinePrice = extraGasolinePrice;
        this.highDisplacementThresholdCc = highDisplacementThresholdCc;
    }

    @Override
    public ServiceReceipt visit(Bus bus) {
        if (bus == null) {
            throw new IllegalArgumentException(
                    "El bus a tanquear no puede ser nulo.");
        }
        if (bus.isArticulated()) {
            return refuel(bus, "DIESEL_EURO_VI", euroDieselPrice);
        }
        return refuel(bus, "DIESEL_B10", dieselPrice);
    }

    @Override
    public ServiceReceipt visit(Uber uber) {
        if (uber == null) {
            throw new IllegalArgumentException(
                    "El vehículo Uber a tanquear no puede ser nulo.");
        }
        if (uber.isHybrid()) {
            return refuel(uber, "EXTRA_GASOLINE", extraGasolinePrice);
        }
        return refuel(uber, "REGULAR_GASOLINE", regularGasolinePrice);
    }

    @Override
    public ServiceReceipt visit(Motorcycle motorcycle) {
        if (motorcycle == null) {
            throw new IllegalArgumentException(
                    "La motocicleta a tanquear no puede ser nula.");
        }
        boolean highDisplacement = motorcycle.getEngineDisplacementCc()
                >= highDisplacementThresholdCc;
        if (highDisplacement) {
            return refuel(motorcycle, "EXTRA_GASOLINE", extraGasolinePrice);
        }
        return refuel(motorcycle, "REGULAR_GASOLINE", regularGasolinePrice);
    }

    private ServiceReceipt refuel(
            Vehicle vehicle, String fuelCode, double unitPrice) {
        double missing = vehicle.getMissingFuel();
        if (missing <= 0) {
            return ServiceReceipt.skipped(
                    "GAS_STATION",
                    "ALREADY_FULL",
                    vehicle.getVehicleType(),
                    vehicle.getLicensePlate()
            );
        }
        vehicle.loadFuel(missing);
        double subtotal = missing * unitPrice;
        var item = new ServiceReceipt.ReceiptItem(
                "FUEL", fuelCode, missing, unitPrice, subtotal);
        return new ServiceReceipt(
                "GAS_STATION",
                "SERVICED",
                vehicle.getVehicleType(),
                vehicle.getLicensePlate(),
                List.of(item),
                subtotal
        );
    }

    private static void requirePositiveFinite(double value, String label) {
        if (!Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException(
                    "El parámetro '" + label
                            + "' debe ser finito y mayor que cero.");
        }
    }
}
