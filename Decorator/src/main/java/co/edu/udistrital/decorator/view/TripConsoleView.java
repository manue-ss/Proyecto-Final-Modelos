package co.edu.udistrital.decorator.view;

import co.edu.udistrital.decorator.model.FareConfig;
import co.edu.udistrital.decorator.model.TripAddon;
import co.edu.udistrital.decorator.model.TripBreakdown;
import co.edu.udistrital.io.view.IOut;
import java.util.Objects;

/**
 * Implementación de presentación en consola que formatea los resultados del
 * cálculo tarifario y delega la escritura real en {@link IOut}.
 */
public class TripConsoleView implements ITripOutput {

    private final IOut out;

    /**
     * Crea la vista de salida delegando la escritura en la abstracción indicada.
     *
     * @param out medio de salida genérico de {@code CommonIO}
     */
    public TripConsoleView(IOut out) {
        this.out = Objects.requireNonNull(out, "La salida IOut no puede ser nula.");
    }

    @Override
    public void showFareConfig(FareConfig config) {
        if (config == null) {
            showError("No hay configuración tarifaria disponible.");
            return;
        }
        out.showLine("=== Tarifas vigentes del sistema ===");
        out.showLine(String.format("Tarifa base por defecto : $%.2f", config.defaultBaseFare()));
        out.showLine(String.format("Transbordo integrado    : +$%.2f", config.transferSurcharge()));
        out.showLine(String.format("Equipaje troncal/aerop. : +$%.2f", config.luggageSurcharge()));
        out.showLine(String.format("Servicio nocturno       : +$%.2f", config.nightServiceSurcharge()));
    }

    @Override
    public void showTripBreakdown(TripBreakdown breakdown) {
        if (breakdown == null) {
            showError("No hay un viaje activo para mostrar.");
            return;
        }
        out.showLine("--- Desglose del viaje urbano ---");
        out.showLine("Ruta        : " + breakdown.routeName());
        out.showLine(String.format("Tarifa base : $%.2f", breakdown.baseFare()));
        if (breakdown.activeAddons().isEmpty()) {
            out.showLine("Adicionales : Ninguno");
        } else {
            StringBuilder addonsText = new StringBuilder();
            for (TripAddon addon : breakdown.activeAddons()) {
                if (addonsText.length() > 0) {
                    addonsText.append(", ");
                }
                addonsText.append(addon.getDisplayName());
            }
            out.showLine("Adicionales : " + addonsText);
        }
        out.showLine("Detalle     : " + breakdown.description());
        out.showLine(String.format("Total a pagar: $%.2f", breakdown.totalCost()));
    }

    @Override
    public void showMessage(String message) {
        out.showLine(message);
    }

    @Override
    public void showError(String errorMessage) {
        out.showError(errorMessage);
    }
}
