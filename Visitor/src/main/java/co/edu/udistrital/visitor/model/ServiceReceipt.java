package co.edu.udistrital.visitor.model;

import java.util.List;

/**
 * Comprobante único e inmutable producido al ejecutar una operación visitante
 * sobre un vehículo, compuesto por encabezado y líneas de detalle.
 *
 * @param serviceCode  código del servicio aplicado
 * @param statusCode   código de resultado de la atención
 * @param vehicleType  nombre de clase del vehículo visitado
 * @param licensePlate placa del vehículo visitado
 * @param items        líneas de detalle facturadas
 * @param totalCost    costo total facturado
 */
public record ServiceReceipt(
        String serviceCode,
        String statusCode,
        String vehicleType,
        String licensePlate,
        List<ReceiptItem> items,
        double totalCost) {

    /**
     * Línea individual de producto o servicio técnico dentro del comprobante.
     *
     * @param itemType  categoría del ítem
     * @param itemCode  código o referencia del producto o servicio
     * @param quantity  cantidad aplicada
     * @param unitPrice tarifa unitaria
     * @param subtotal  valor total de la línea
     */
    public record ReceiptItem(
            String itemType,
            String itemCode,
            double quantity,
            double unitPrice,
            double subtotal) {

        public ReceiptItem {
            requireNonBlank(itemType, "tipo de ítem");
            requireNonBlank(itemCode, "código de ítem");
            if (!Double.isFinite(quantity) || quantity <= 0) {
                throw new IllegalArgumentException(
                        "La cantidad del ítem debe ser finita y mayor que "
                                + "cero.");
            }
            requireNonNegativeFinite(unitPrice, "precio unitario");
            requireNonNegativeFinite(subtotal, "subtotal");
        }
    }

    public ServiceReceipt {
        requireNonBlank(serviceCode, "código de servicio");
        requireNonBlank(statusCode, "código de estado");
        requireNonBlank(vehicleType, "tipo de vehículo");
        requireNonBlank(licensePlate, "placa");
        if (items == null) {
            throw new IllegalArgumentException(
                    "La lista de ítems del comprobante no puede ser nula.");
        }
        items = List.copyOf(items);
        requireNonNegativeFinite(totalCost, "costo total");
    }

    /**
     * Construye un comprobante sin cobro cuando el vehículo no requiere
     * atención en el servicio solicitado.
     *
     * @param serviceCode  código del servicio solicitado
     * @param statusCode   código del motivo de omisión
     * @param vehicleType  nombre de clase del vehículo
     * @param licensePlate placa del vehículo
     * @return comprobante con lista vacía y costo en cero
     */
    public static ServiceReceipt skipped(
            String serviceCode,
            String statusCode,
            String vehicleType,
            String licensePlate) {

        return new ServiceReceipt(
                serviceCode,
                statusCode,
                vehicleType,
                licensePlate,
                List.of(),
                0.0
        );
    }

    private static void requireNonBlank(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "El campo '" + label + "' del comprobante no puede ser "
                            + "nulo ni vacío.");
        }
    }

    private static void requireNonNegativeFinite(double value, String label) {
        if (!Double.isFinite(value) || value < 0) {
            throw new IllegalArgumentException(
                    "El campo '" + label
                            + "' debe ser finito y no negativo.");
        }
    }
}
