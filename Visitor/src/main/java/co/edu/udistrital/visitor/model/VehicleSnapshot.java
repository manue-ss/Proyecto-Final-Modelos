package co.edu.udistrital.visitor.model;

/**
 * Instantánea inmutable del estado de un vehículo para transferencia hacia la
 * capa de vista.
 *
 * @param vehicleType    nombre de clase del vehículo
 * @param licensePlate   placa normalizada del vehículo
 * @param currentFuel    combustible actual en galones
 * @param tankCapacity   capacidad máxima del tanque en galones
 * @param wornWheels     cantidad de ruedas desgastadas pendientes de cambio
 * @param totalWheels    número total de ruedas del vehículo
 * @param wheelSpec      especificación de llanta equipada
 * @param specialVariant indicador específico de variante (articulado en Bus,
 *                       híbrido en Uber)
 * @param displacementCc cilindraje en cc (aplica a Motorcycle; 0 en otros)
 */
public record VehicleSnapshot(
        String vehicleType,
        String licensePlate,
        double currentFuel,
        double tankCapacity,
        int wornWheels,
        int totalWheels,
        WheelSpec wheelSpec,
        boolean specialVariant,
        int displacementCc) {

    public VehicleSnapshot {
        if (vehicleType == null || vehicleType.isBlank()) {
            throw new IllegalArgumentException(
                    "El tipo de vehículo de la instantánea no puede ser nulo "
                            + "ni vacío.");
        }
        if (licensePlate == null || licensePlate.isBlank()) {
            throw new IllegalArgumentException(
                    "La placa de la instantánea no puede ser nula ni vacía.");
        }
        if (!Double.isFinite(tankCapacity) || tankCapacity <= 0) {
            throw new IllegalArgumentException(
                    "La capacidad del tanque debe ser finita y mayor que "
                            + "cero.");
        }
        if (!Double.isFinite(currentFuel)
                || currentFuel < 0
                || currentFuel > tankCapacity) {
            throw new IllegalArgumentException(
                    "El combustible actual debe ser finito y estar dentro de "
                            + "la capacidad.");
        }
        if (totalWheels <= 0) {
            throw new IllegalArgumentException(
                    "El total de ruedas debe ser mayor que cero.");
        }
        if (wornWheels < 0 || wornWheels > totalWheels) {
            throw new IllegalArgumentException(
                    "Las ruedas desgastadas deben estar entre 0 y "
                            + totalWheels + ".");
        }
        if (wheelSpec == null) {
            throw new IllegalArgumentException(
                    "La especificación de llanta de la instantánea no puede "
                            + "ser nula.");
        }
        if (displacementCc < 0) {
            throw new IllegalArgumentException(
                    "El cilindraje de la instantánea no puede ser negativo.");
        }
        vehicleType = vehicleType.strip();
    }
}
