package co.edu.udistrital.visitor.model;

import java.util.List;

/**
 * Visitante concreto que implementa la venta e instalación de llantas del
 * catálogo junto con el servicio técnico complementario propio de cada tipo
 * de vehículo.
 */
public class MechanicWorkshopVisitor implements IVehicleVisitor {

    private final double busStandardCalibrationFee;
    private final double busArticulatedCalibrationFee;
    private final double uberUrbanAlignmentFee;
    private final double uberHybridAlignmentFee;
    private final double motorcycleChainAdjustmentFee;
    private final double motorcycleSportBalanceFee;
    private final int highDisplacementThresholdCc;

    /**
     * Construye el visitante del taller mecánico con las tarifas técnicas por
     * tipo de vehículo.
     *
     * @param busStandardCalibrationFee    tarifa de bus estándar
     * @param busArticulatedCalibrationFee tarifa de bus articulado
     * @param uberUrbanAlignmentFee        tarifa de Uber convencional
     * @param uberHybridAlignmentFee       tarifa de Uber híbrido
     * @param motorcycleChainAdjustmentFee tarifa de motocicleta urbana
     * @param motorcycleSportBalanceFee    tarifa de motocicleta deportiva
     * @param highDisplacementThresholdCc  umbral de cilindraje en cc
     */
    public MechanicWorkshopVisitor(
            double busStandardCalibrationFee,
            double busArticulatedCalibrationFee,
            double uberUrbanAlignmentFee,
            double uberHybridAlignmentFee,
            double motorcycleChainAdjustmentFee,
            double motorcycleSportBalanceFee,
            int highDisplacementThresholdCc) {

        requirePositiveFinite(
                busStandardCalibrationFee,
                "tarifa de calibración de bus estándar");
        requirePositiveFinite(
                busArticulatedCalibrationFee,
                "tarifa de calibración de bus articulado");
        requirePositiveFinite(
                uberUrbanAlignmentFee,
                "tarifa de alineación de Uber urbano");
        requirePositiveFinite(
                uberHybridAlignmentFee,
                "tarifa de alineación de Uber híbrido");
        requirePositiveFinite(
                motorcycleChainAdjustmentFee,
                "tarifa de ajuste de cadena de motocicleta");
        requirePositiveFinite(
                motorcycleSportBalanceFee,
                "tarifa de balanceo de motocicleta deportiva");
        if (highDisplacementThresholdCc <= 0) {
            throw new IllegalArgumentException(
                    "El umbral de cilindraje debe ser mayor que cero.");
        }
        this.busStandardCalibrationFee = busStandardCalibrationFee;
        this.busArticulatedCalibrationFee = busArticulatedCalibrationFee;
        this.uberUrbanAlignmentFee = uberUrbanAlignmentFee;
        this.uberHybridAlignmentFee = uberHybridAlignmentFee;
        this.motorcycleChainAdjustmentFee = motorcycleChainAdjustmentFee;
        this.motorcycleSportBalanceFee = motorcycleSportBalanceFee;
        this.highDisplacementThresholdCc = highDisplacementThresholdCc;
    }

    @Override
    public ServiceReceipt visit(Bus bus) {
        if (bus == null) {
            throw new IllegalArgumentException(
                    "El bus a atender en el taller no puede ser nulo.");
        }
        if (bus.isArticulated()) {
            return serviceWheels(
                    bus,
                    "BUS_ARTICULATED_CALIBRATION",
                    busArticulatedCalibrationFee);
        }
        return serviceWheels(
                bus,
                "BUS_STANDARD_CALIBRATION",
                busStandardCalibrationFee);
    }

    @Override
    public ServiceReceipt visit(Uber uber) {
        if (uber == null) {
            throw new IllegalArgumentException(
                    "El vehículo Uber a atender en el taller no puede ser "
                            + "nulo.");
        }
        if (uber.isHybrid()) {
            return serviceWheels(
                    uber, "UBER_HYBRID_ALIGNMENT", uberHybridAlignmentFee);
        }
        return serviceWheels(
                uber, "UBER_URBAN_ALIGNMENT", uberUrbanAlignmentFee);
    }

    @Override
    public ServiceReceipt visit(Motorcycle motorcycle) {
        if (motorcycle == null) {
            throw new IllegalArgumentException(
                    "La motocicleta a atender en el taller no puede ser nula.");
        }
        boolean highDisplacement = motorcycle.getEngineDisplacementCc()
                >= highDisplacementThresholdCc;
        if (highDisplacement) {
            return serviceWheels(
                    motorcycle,
                    "MOTORCYCLE_SPORT_BALANCE",
                    motorcycleSportBalanceFee);
        }
        return serviceWheels(
                motorcycle,
                "MOTORCYCLE_CHAIN_ADJUSTMENT",
                motorcycleChainAdjustmentFee);
    }

    private ServiceReceipt serviceWheels(
            Vehicle vehicle, String extraServiceCode, double extraFee) {
        int wornWheels = vehicle.getWornWheels();
        if (wornWheels <= 0) {
            return ServiceReceipt.skipped(
                    "MECHANIC_WORKSHOP",
                    "NO_WORN_WHEELS",
                    vehicle.getVehicleType(),
                    vehicle.getLicensePlate()
            );
        }
        WheelSpec wheelSpec = vehicle.getWheelSpec();
        double unitPrice = wheelSpec.unitPrice();
        double wheelsSubtotal = wornWheels * unitPrice;
        vehicle.replaceWornWheels(wornWheels);

        var wheelItem = new ServiceReceipt.ReceiptItem(
                "WHEEL",
                wheelSpec.name(),
                wornWheels,
                unitPrice,
                wheelsSubtotal);
        var extraItem = new ServiceReceipt.ReceiptItem(
                "EXTRA_SERVICE",
                extraServiceCode,
                1.0,
                extraFee,
                extraFee);

        return new ServiceReceipt(
                "MECHANIC_WORKSHOP",
                "SERVICED",
                vehicle.getVehicleType(),
                vehicle.getLicensePlate(),
                List.of(wheelItem, extraItem),
                wheelsSubtotal + extraFee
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
