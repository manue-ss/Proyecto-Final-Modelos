package co.edu.udistrital.decorator.view;

import co.edu.udistrital.decorator.controller.FareRates;
import co.edu.udistrital.decorator.controller.ITripOutput;
import co.edu.udistrital.decorator.controller.TripSummary;
import co.edu.udistrital.io.view.IOut;
import java.util.Objects;

/**
 * Implementación de presentación en consola que formatea los resultados del
 * cálculo tarifario y delega la escritura real en {@link IOut}.
 */
public class TripConsoleView implements ITripOutput {

    private final IOut out;

    /**
     * Crea la vista de salida delegando la escritura en la abstracción
     * indicada.
     *
     * @param out medio de salida genérico de {@code CommonIO}
     * @throws NullPointerException si {@code out} es nulo
     */
    public TripConsoleView(IOut out) {
        this.out = Objects.requireNonNull(out, "La salida IOut no puede ser nula.");
    }

    @Override
    public void showFareRates(FareRates rates) {
        if (rates == null) {
            showError("No hay configuración tarifaria disponible.");
            return;
        }
        out.showLine("=== Tarifas vigentes del sistema ===");
        out.showLine(String.format("Tarifa base por defecto : $%.2f", rates.defaultBaseFare()));
        for (FareRates.AddonRate surcharge : rates.surcharges()) {
            out.showLine(String.format("%-35s : +$%.2f", surcharge.label(), surcharge.amount()));
        }
    }

    @Override
    public void showTripSummary(TripSummary summary) {
        if (summary == null) {
            showError("No hay un viaje activo para mostrar.");
            return;
        }
        out.showLine("--- Desglose del viaje urbano ---");
        out.showLine("Ruta        : " + summary.routeName());
        out.showLine(String.format("Tarifa base : $%.2f", summary.baseFare()));
        if (summary.activeAddonNames().isEmpty()) {
            out.showLine("Adicionales : Ninguno");
        } else {
            out.showLine("Adicionales : " + String.join(", ", summary.activeAddonNames()));
        }
        out.showLine("Detalle     : " + summary.description());
        out.showLine(String.format("Total a pagar: $%.2f", summary.totalCost()));
    }

    @Override
    public void showError(String errorMessage) {
        out.showError(errorMessage);
    }
}
