package co.edu.udistrital.iterator.view;

import co.edu.udistrital.io.view.IOut;

/**
 * Formateador de presentación en español que delega toda la escritura a
 * {@link IOut}.
 */
public class ItineraryView implements IItineraryView {

    private final IOut out;

    /**
     * Construye la vista de salida conectada a una abstracción {@link IOut}.
     *
     * @param out canal de salida de texto
     *
     * @throws IllegalArgumentException si {@code out} es nulo
     */
    public ItineraryView(IOut out) {
        if (out == null) {
            throw new IllegalArgumentException(
                    "La salida de consola no puede ser nula.");
        }
        this.out = out;
    }

    @Override
    public void showStopAdded(StopViewData stop, int totalStops) {
        StopViewData validStop = requireStop(stop);
        out.showLine("Parada registrada: %s | Total en itinerario: %d"
                .formatted(formatStop(validStop), totalStops));
    }

    @Override
    public void showTraversalStarted(TraversalMode mode, boolean hasNext) {
        String label = formatMode(requireMode(mode));
        if (hasNext) {
            out.showLine(
                    "Recorrido iniciado [%s]. Hay paradas disponibles para "
                            .formatted(label)
                    + "avanzar.");
        } else {
            out.showLine(
                    "Recorrido iniciado [%s], pero no hay paradas "
                            .formatted(label)
                    + "disponibles para este modo.");
        }
    }

    @Override
    public void showNextStop(
            TraversalMode mode, StopViewData stop, boolean hasMore) {
        String label = formatMode(requireMode(mode));
        StopViewData validStop = requireStop(stop);
        String remaining = hasMore
                ? "Quedan paradas por recorrer."
                : "Fin del recorrido.";
        out.showLine("[%s] Siguiente parada -> %s | %s"
                .formatted(label, formatStop(validStop), remaining));
    }

    @Override
    public void showTraversalExhausted(TraversalMode mode) {
        out.showLine("El recorrido [%s] ha finalizado; no hay más paradas."
                .formatted(formatMode(requireMode(mode))));
    }

    @Override
    public void showTraversalNotStarted(TraversalMode mode) {
        out.showError("Primero debe iniciar el recorrido [%s]."
                .formatted(formatMode(requireMode(mode))));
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
        out.showLine("Cursor Pasajeros (Todas): "
                + formatCursorState(allActive, allHasNext));
        out.showLine("Cursor Asistencia (PMR): "
                + formatCursorState(accessibleActive, accessibleHasNext));
        if (totalStops > 0 && (allActive || accessibleActive)) {
            out.showLine(
                    "Nota: reinicie un recorrido si agregó paradas luego "
                    + "de iniciarlo.");
        }
    }

    @Override
    public void showError(String errorMessage) {
        out.showError(errorMessage);
    }

    private StopViewData requireStop(StopViewData stop) {
        if (stop == null) {
            throw new IllegalArgumentException(
                    "Los datos de la parada no pueden ser nulos.");
        }
        return stop;
    }

    private TraversalMode requireMode(TraversalMode mode) {
        if (mode == null) {
            throw new IllegalArgumentException(
                    "El modo de recorrido no puede ser nulo.");
        }
        return mode;
    }

    private String formatMode(TraversalMode mode) {
        return switch (mode) {
            case ALL_STOPS ->
                "Pasajeros - Todas las paradas";
            case ACCESSIBLE_PMR ->
                "Asistencia - Solo accesibles PMR";
        };
    }

    private String formatStop(StopViewData stop) {
        String pmrTag = stop.accessiblePmr() ? "PMR: Sí" : "PMR: No";
        return "[%s] %s (Zona: %s, %s)".formatted(
                stop.code(), stop.name(), stop.zone(), pmrTag);
    }

    private String formatCursorState(boolean active, boolean hasNext) {
        if (!active) {
            return "No iniciado";
        }
        return hasNext ? "Activo (con paradas pendientes)" : "Finalizado";
    }
}
