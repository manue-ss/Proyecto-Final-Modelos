package co.edu.udistrital.singleton.view;

import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.singleton.model.ClockSnapshot;
import co.edu.udistrital.singleton.model.DispatchEvent;
import co.edu.udistrital.singleton.model.ShiftState;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

/**
 * Implementación de vista por consola basada en {@link IOut} para presentar la
 * hora oficial compartida entre los subsistemas consumidores del centro de
 * control.
 */
public class ConsoleClockView implements IClockView {

    private static final DateTimeFormatter TIME_FORMAT
            = DateTimeFormatter.ofPattern("HH:mm");

    private final IOut out;

    /**
     * Construye la vista de consola delegando la escritura en {@link IOut}.
     *
     * @param out abstracción de salida de consola
     */
    public ConsoleClockView(IOut out) {
        this.out = Objects.requireNonNull(out,
                "La salida de consola no puede ser nula.");
    }

    @Override
    public void showStatus(ClockSnapshot snapshot, String activeConsumer) {
        String formattedTime = snapshot.officialTime().format(TIME_FORMAT);
        String shiftLabel = formatShiftState(snapshot.shiftState());
        out.showLine("");
        out.showLine("=== CENTRO DE CONTROL DE TRANSPORTE ===");
        out.showLine("Consulta iniciada por: " + activeConsumer);
        out.showLine("  [Panel 1 - " + ConsoleMenu.CONSUMER_YARD + "]   Hora oficial: "
                + formattedTime + " | Jornada: " + shiftLabel);
        out.showLine("  [Panel 2 - " + ConsoleMenu.CONSUMER_BOARD + "] Hora oficial: "
                + formattedTime + " | Jornada: " + shiftLabel);
        out.showLine("Eventos registrados en la sesión: "
                + snapshot.events().size());
    }

    @Override
    public void showMinutesAdvanced(String consumerName, int minutes, 
            ClockSnapshot snapshot) {
        showOperationResult("Reloj avanzado +" + minutes + " minutos", 
                consumerName, snapshot);
    }

    @Override
    public void showShiftOpened(String consumerName, ClockSnapshot snapshot) {
        showOperationResult("Jornada operativa abierta", consumerName, snapshot);
    }

    @Override
    public void showShiftClosed(String consumerName, ClockSnapshot snapshot) {
        showOperationResult("Jornada operativa cerrada", consumerName, snapshot);
    }

    @Override
    public void showEventRecorded(String consumerName, String description, 
            ClockSnapshot snapshot) {
        showOperationResult("Evento registrado: " + description.trim(), 
                consumerName, snapshot);
    }

    @Override
    public void showEventHistory(ClockSnapshot snapshot) {
        out.showLine("");
        out.showLine("--- HISTORIAL DE EVENTOS DEL RELOJ OPERATIVO ---");
        List<DispatchEvent> events = snapshot.events();
        if (events.isEmpty()) {
            out.showLine("No hay eventos registrados todavía.");
            return;
        }
        for (int i = 0; i < events.size(); i++) {
            DispatchEvent event = events.get(i);
            out.showLine((i + 1) + ". [" 
                    + event.timestamp().format(TIME_FORMAT) + "] ("
                    + event.subsystem() + ") " + event.description());
        }
    }

    @Override
    public void showError(String errorMessage) {
        out.showError(errorMessage);
    }

    private void showOperationResult(String actionSummary, String consumerName, 
            ClockSnapshot snapshot) {
        out.showLine("");
        out.showLine("[OK] [" + consumerName + "] " + actionSummary);
        showStatus(snapshot, consumerName);
    }

    private static String formatShiftState(ShiftState state) {
        return state == ShiftState.OPEN ? "ABIERTA" : "CERRADA";
    }
}
