package co.edu.udistrital.iterator.view;

import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.iterator.model.Stop;

/**
 * Formateador de presentación en español que delega toda la escritura a {@link IOut}.
 */
public class ItineraryView implements IItineraryView {

    private final IOut out;

    /**
     * Construye la vista de salida conectada a una abstracción {@link IOut}.
     *
     * @param out canal de salida de texto
     * @throws IllegalArgumentException si {@code out} es nulo
     */
    public ItineraryView(IOut out) {
        if (out == null) {
            throw new IllegalArgumentException("La salida de consola no puede ser nula.");
        }
        this.out = out;
    }

    @Override
    public void showStopAdded(Stop stop, int totalStops) {
        out.showLine("Parada registrada: " + formatStop(stop) + " | Total en itinerario: " + totalStops);
    }

    @Override
    public void showTraversalStarted(TraversalMode mode, boolean hasNext) {
        String label = formatMode(mode);
        if (hasNext) {
            out.showLine("Recorrido iniciado [" + label + "]. Hay paradas disponibles para avanzar.");
        } else {
            out.showLine("Recorrido iniciado [" + label + "], pero no hay paradas disponibles para este modo.");
        }
    }

    @Override
    public void showNextStop(TraversalMode mode, Stop stop, boolean hasMore) {
        String label = formatMode(mode);
        String remaining = hasMore ? "Quedan paradas por recorrer." : "Fin del recorrido.";
        out.showLine("[" + label + "] Siguiente parada -> " + formatStop(stop) + " | " + remaining);
    }

    @Override
    public void showTraversalExhausted(TraversalMode mode) {
        out.showLine("El recorrido [" + formatMode(mode) + "] ha finalizado; no hay más paradas.");
    }

    @Override
    public void showTraversalNotStarted(TraversalMode mode) {
        out.showError("Primero debe iniciar el recorrido [" + formatMode(mode) + "].");
    }

    @Override
    public void showItineraryStatus(
            String corridorName,
            int totalStops,
            boolean allActive,
            boolean allHasNext,
            boolean accessibleActive,
            boolean accessibleHasNext) {
        out.showLine("=== Estado del Itinerario ===");
        out.showLine("Corredor: " + corridorName);
        out.showLine("Paradas registradas: " + totalStops);
        out.showLine("Cursor Pasajeros (Todas): " + formatCursorState(allActive, allHasNext));
        out.showLine("Cursor Asistencia (PMR): " + formatCursorState(accessibleActive, accessibleHasNext));
    }

    @Override
    public void showError(String errorMessage) {
        out.showError(errorMessage);
    }

    private String formatMode(TraversalMode mode) {
        return switch (mode) {
            case ALL_STOPS -> "Pasajeros - Todas las paradas";
            case ACCESSIBLE_PMR -> "Asistencia - Solo accesibles PMR";
        };
    }

    private String formatStop(Stop stop) {
        String pmrTag = stop.isAccessiblePmr() ? "PMR: Sí" : "PMR: No";
        return "[" + stop.getCode() + "] " + stop.getName() + " (Zona: " + stop.getZone() + ", " + pmrTag + ")";
    }

    private String formatCursorState(boolean active, boolean hasNext) {
        if (!active) {
            return "No iniciado";
        }
        return hasNext ? "Activo (con paradas pendientes)" : "Finalizado";
    }
}
