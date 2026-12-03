package co.edu.udistrital.visitor.view;

import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.visitor.model.ServiceReceipt;
import co.edu.udistrital.visitor.model.VehicleSnapshot;
import co.edu.udistrital.visitor.model.WheelSpec;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Implementación de {@link IVisitorView} que formatea los registros del
 * dominio en español y delega la escritura en consola a {@link IOut}.
 */
public class VisitorConsoleView implements IVisitorView {

    private static final String SEPARATOR =
            "-------------------------------------------------------";

    private static final Map<String, String> SERVICE_LABELS = Map.of(
            "GAS_STATION", "Estación de Servicio",
            "MECHANIC_WORKSHOP", "Taller Mecánico"
    );

    private static final Map<String, String> STATUS_LABELS = Map.of(
            "SERVICED", "Atendido",
            "ALREADY_FULL", "Omitido (tanque lleno)",
            "NO_WORN_WHEELS", "Omitido (sin ruedas desgastadas)"
    );

    private static final Map<String, String> ITEM_CODE_LABELS = Map.ofEntries(
            Map.entry("DIESEL_B10", "ACPM Diésel B10"),
            Map.entry(
                    "DIESEL_EURO_VI",
                    "ACPM Diésel Euro VI Ultra Bajo Azufre"),
            Map.entry("REGULAR_GASOLINE", "Gasolina Corriente 87 Octanos"),
            Map.entry("EXTRA_GASOLINE", "Gasolina Extra 95 Octanos"),
            Map.entry(
                    "BUS_STANDARD_CALIBRATION",
                    "Calibración de eje estándar"),
            Map.entry(
                    "BUS_ARTICULATED_CALIBRATION",
                    "Calibración neumática de articulación"),
            Map.entry("UBER_URBAN_ALIGNMENT", "Alineación urbana básica"),
            Map.entry(
                    "UBER_HYBRID_ALIGNMENT",
                    "Alineación y diagnóstico de freno regenerativo"),
            Map.entry(
                    "MOTORCYCLE_CHAIN_ADJUSTMENT",
                    "Ajuste de kit de arrastre y cadena"),
            Map.entry(
                    "MOTORCYCLE_SPORT_BALANCE",
                    "Balanceo dinámico deportivo")
    );

    private final IOut out;

    /**
     * Construye la vista de consola con la abstracción de salida inyectada.
     *
     * @param out abstracción de salida proveniente de {@code CommonIO}
     */
    public VisitorConsoleView(IOut out) {
        if (out == null) {
            throw new IllegalArgumentException(
                    "La abstracción de salida no puede ser nula.");
        }
        this.out = out;
    }

    @Override
    public void showVehicleRegistered(VehicleSnapshot snapshot) {
        out.showLine(SEPARATOR);
        out.showLine("Vehículo registrado:");
        printSnapshotLines(snapshot);
        out.showLine(SEPARATOR);
    }

    @Override
    public void showVehicleState(VehicleSnapshot snapshot) {
        out.showLine(SEPARATOR);
        out.showLine("Estado del vehículo:");
        printSnapshotLines(snapshot);
        out.showLine(SEPARATOR);
    }

    @Override
    public void showFleet(List<VehicleSnapshot> vehicles) {
        out.showLine(SEPARATOR);
        if (vehicles.isEmpty()) {
            out.showLine("No hay vehículos registrados en la flota.");
            out.showLine(SEPARATOR);
            return;
        }
        out.showLine(
                "Flota registrada (" + vehicles.size() + " vehículo(s)):");
        for (int i = 0; i < vehicles.size(); i++) {
            out.showLine("  [" + (i + 1) + "]");
            printSnapshotLines(vehicles.get(i));
            out.showLine(SEPARATOR);
        }
    }

    @Override
    public void showServiceReceipt(ServiceReceipt receipt) {
        out.showLine(SEPARATOR);
        printReceiptLines(receipt);
        out.showLine(SEPARATOR);
    }

    @Override
    public void showBatchReceipts(List<ServiceReceipt> receipts) {
        out.showLine(SEPARATOR);
        out.showLine(
                "Resultado por lotes (" + receipts.size() + " vehículo(s)):");
        double grandTotal = 0.0;
        for (ServiceReceipt receipt : receipts) {
            out.showLine(SEPARATOR);
            printReceiptLines(receipt);
            grandTotal += receipt.totalCost();
        }
        out.showLine(SEPARATOR);
        out.showLine(String.format(
                Locale.US, "  Total consolidado: $%,.2f", grandTotal));
        out.showLine(SEPARATOR);
    }

    @Override
    public void showWheelCatalog(String vehicleType, List<WheelSpec> wheels) {
        out.showLine(
                "Opciones de llanta registradas para "
                        + formatVehicleType(vehicleType) + ":");
        for (int i = 0; i < wheels.size(); i++) {
            WheelSpec spec = wheels.get(i);
            out.showLine(String.format(
                    Locale.US, "  %d. %s ($%,.2f c/u)",
                    i + 1, spec.name(), spec.unitPrice()));
        }
    }

    @Override
    public void showWheelRegistered(WheelSpec wheel) {
        out.showLine(SEPARATOR);
        out.showLine("Especificación de llanta registrada:");
        out.showLine(
                "  Tipo compatible : "
                        + formatVehicleType(wheel.vehicleType()));
        out.showLine("  Referencia      : " + wheel.name());
        out.showLine(String.format(
                Locale.US, "  Precio unitario : $%,.2f", wheel.unitPrice()));
        out.showLine(SEPARATOR);
    }

    @Override
    public void showError(String message) {
        out.showError(message);
    }

    private void printSnapshotLines(VehicleSnapshot snapshot) {
        out.showLine(
                "  Tipo               : "
                        + formatVehicleType(snapshot.vehicleType()));
        out.showLine("  Placa              : " + snapshot.licensePlate());
        out.showLine(
                "  Detalle técnico    : " + formatVariantDetail(snapshot));
        out.showLine(String.format(
                Locale.US, "  Combustible        : %.2f / %.2f gal",
                snapshot.currentFuel(), snapshot.tankCapacity()));
        out.showLine(
                "  Ruedas desgastadas : "
                        + snapshot.wornWheels() + " / "
                        + snapshot.totalWheels());
        out.showLine(String.format(
                Locale.US, "  Llanta equipada    : %s ($%,.2f)",
                snapshot.wheelSpec().name(),
                snapshot.wheelSpec().unitPrice()));
    }

    private void printReceiptLines(ServiceReceipt receipt) {
        String serviceLabel = SERVICE_LABELS.getOrDefault(
                receipt.serviceCode(), receipt.serviceCode());
        String statusLabel = STATUS_LABELS.getOrDefault(
                receipt.statusCode(), receipt.statusCode());
        out.showLine("  Servicio           : " + serviceLabel);
        out.showLine(
                "  Vehículo           : "
                        + formatVehicleType(receipt.vehicleType())
                        + " (" + receipt.licensePlate() + ")");
        out.showLine("  Estado             : " + statusLabel);

        if (receipt.items().isEmpty()) {
            return;
        }
        for (ServiceReceipt.ReceiptItem item : receipt.items()) {
            printReceiptItem(item);
        }
        out.showLine(String.format(
                Locale.US, "  Total facturado    : $%,.2f",
                receipt.totalCost()));
    }

    private void printReceiptItem(ServiceReceipt.ReceiptItem item) {
        String detail = ITEM_CODE_LABELS.getOrDefault(
                item.itemCode(), item.itemCode());
        switch (item.itemType()) {
            case "FUEL" -> {
                out.showLine("  Combustible        : " + detail);
                out.showLine(String.format(
                        Locale.US, "  Galones cargados   : %.2f gal",
                        item.quantity()));
                out.showLine(String.format(
                        Locale.US, "  Precio por galón   : $%,.2f",
                        item.unitPrice()));
            }
            case "WHEEL" -> {
                out.showLine("  Pieza vendida      : " + detail);
                out.showLine(
                        "  Ruedas instaladas  : "
                                + (int) item.quantity() + " unidad(es)");
                out.showLine(String.format(
                        Locale.US, "  Precio unitario    : $%,.2f",
                        item.unitPrice()));
            }
            case "EXTRA_SERVICE" -> {
                out.showLine("  Servicio técnico   : " + detail);
                out.showLine(String.format(
                        Locale.US, "  Tarifa técnica     : $%,.2f",
                        item.subtotal()));
            }
            default -> out.showLine(String.format(
                    Locale.US, "  %-18s : %s ($%,.2f)",
                    item.itemType(), detail, item.subtotal()));
        }
    }

    private String formatVehicleType(String vehicleType) {
        return switch (vehicleType.toUpperCase(Locale.ROOT)) {
            case "BUS" -> "Bus";
            case "UBER" -> "Uber";
            case "MOTORCYCLE" -> "Motocicleta";
            default -> vehicleType;
        };
    }

    private String formatVariantDetail(VehicleSnapshot snapshot) {
        return switch (snapshot.vehicleType().toUpperCase(Locale.ROOT)) {
            case "BUS" -> snapshot.specialVariant()
                    ? "Bus articulado" : "Bus estándar";
            case "UBER" -> snapshot.specialVariant()
                    ? "Motorización híbrida" : "Combustión convencional";
            case "MOTORCYCLE" -> snapshot.displacementCc() + " cc";
            default -> "Estándar";
        };
    }
}
