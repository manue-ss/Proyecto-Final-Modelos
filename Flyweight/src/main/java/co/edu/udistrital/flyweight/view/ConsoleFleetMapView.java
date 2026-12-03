package co.edu.udistrital.flyweight.view;

import co.edu.udistrital.flyweight.model.IMapStop;
import co.edu.udistrital.flyweight.model.IStopType;
import co.edu.udistrital.flyweight.model.MemoryStats;
import co.edu.udistrital.io.view.IOut;
import java.util.List;
import java.util.Locale;

/**
 * Implementación de consola de {@link IFleetMapView} que formatea los mensajes
 * de dominio en español y delega la escritura a {@link IOut}.
 */
public class ConsoleFleetMapView implements IFleetMapView {

    private final IOut out;

    /**
     * Construye la vista de consola con la abstracción de salida proporcionada.
     *
     * @param out abstracción de salida estándar y de errores
     *
     * @throws IllegalArgumentException si {@code out} es nula
     */
    public ConsoleFleetMapView(IOut out) {
        if (out == null) {
            throw new IllegalArgumentException(
                    "La salida (IOut) no puede ser nula.");
        }
        this.out = out;
    }

    @Override
    public void showStopRegistered(IMapStop stop, MemoryStats stats) {
        IStopType type = stop.getStopType();
        out.showLine(String.format(
                Locale.ROOT,
                "Unidad registrada: [%s] en (%.2f, %.2f) -> "
                + "Tipo: %s (%s, ícono=%s, línea=%s, cap=%d)",
                stop.getUnitCode(),
                stop.getX(),
                stop.getY(),
                type.getTypeKey(),
                type.getCategory(),
                type.getIconName(),
                type.getLineColor(),
                type.getStandardCapacity()));
        showMemoryStats(stats);
    }

    @Override
    public void showBatchRegistered(int createdCount, String typeKey,
            MemoryStats stats) {
        out.showLine(String.format(
                Locale.ROOT,
                "Lote registrado: %d unidades creadas compartiendo el tipo '%s'.",
                createdCount,
                typeKey));
        showMemoryStats(stats);
    }

    @Override
    public void showPositionUpdated(String unitCode, double newX,
            double newY) {
        out.showLine(String.format(
                Locale.ROOT,
                "Posición actualizada para [%s]: nuevas coordenadas (%.2f, %.2f).",
                unitCode,
                newX,
                newY));
    }

    @Override
    public void showStopsList(List<IMapStop> stops) {
        if (stops.isEmpty()) {
            out.showLine("No hay paradas ni vehículos registrados en el mapa.");
            return;
        }
        out.showLine("--- Paradas y vehículos en tiempo real ("
                + stops.size() + ") ---");
        for (IMapStop stop : stops) {
            IStopType type = stop.getStopType();
            out.showLine(String.format(
                    Locale.ROOT,
                    "  [%s] (%.2f, %.2f) | Tipo=%s | %s | "
                    + "Ícono=%s | Línea=%s | Cap=%d",
                    stop.getUnitCode(),
                    stop.getX(),
                    stop.getY(),
                    type.getTypeKey(),
                    type.getCategory(),
                    type.getIconName(),
                    type.getLineColor(),
                    type.getStandardCapacity()));
        }
    }

    @Override
    public void showUniqueTypes(List<IStopType> types) {
        if (types.isEmpty()) {
            out.showLine("No hay tipos StopType en el caché Flyweight.");
            return;
        }
        out.showLine(
                "--- Instancias únicas de StopType en caché ("
                + types.size() + ") ---");
        for (IStopType type : types) {
            out.showLine(String.format(
                    Locale.ROOT,
                    "  Clave=%s | Categoría=%s | Ícono=%s | "
                    + "Color=%s | Capacidad=%d",
                    type.getTypeKey(),
                    type.getCategory(),
                    type.getIconName(),
                    type.getLineColor(),
                    type.getStandardCapacity()));
        }
    }

    @Override
    public void showMemoryStats(MemoryStats stats) {
        out.showLine(String.format(
                Locale.ROOT,
                "Resumen Flyweight -> Paradas creadas: %d | "
                + "Instancias únicas StopType: %d | "
                + "Referencias reutilizadas: %d | Ahorro: %.1f%%",
                stats.totalStops(),
                stats.uniqueTypes(),
                stats.reusedReferences(),
                stats.reductionPercentage()));
    }

    @Override
    public void showError(String errorMessage) {
        out.showError(errorMessage);
    }
}
