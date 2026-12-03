package co.edu.udistrital.observer;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.io.view.LineBreakFormatter;
import java.util.Locale;

/**
 * Fachada cliente con interfaz de consola basada en {@code CommonIO} para
 * cambiar el estado de una linea, suscribir o desuscribir canales en caliente
 * y visualizar el ultimo estado recibido por cada observador.
 */
public class ClientObserver {

    private final IIn input;
    private final IOut output;
    private final LineMonitor monitor;
    private final StationBoardObserver stationBoard;
    private final DispatchAlertObserver dispatchAlert;
    private final PassengerAppObserver passengerApp;

    /**
     * Construye el cliente con flujos de consola de {@link IOFactory}, un
     * monitor de linea {@code LINEA-1} y los tres canales observadores.
     */
    public ClientObserver() {
        this(
                new IOFactory(),
                new LineMonitor("LINEA-1"),
                new StationBoardObserver("Tablero de Estacion"),
                new DispatchAlertObserver("Alerta de Despacho"),
                new PassengerAppObserver("App de Pasajeros")
        );
    }

    /**
     * Construye el cliente inyectando explicitamente sus dependencias y
     * observadores.
     *
     * @param ioFactory     fabrica de componentes de consola
     * @param monitor       monitor de estado de la linea
     * @param stationBoard  observador de tablero de estacion
     * @param dispatchAlert observador de alerta de despacho
     * @param passengerApp  observador de app de pasajeros
     * @throws IllegalArgumentException si alguna dependencia es nula
     */
    public ClientObserver(
            IOFactory ioFactory,
            LineMonitor monitor,
            StationBoardObserver stationBoard,
            DispatchAlertObserver dispatchAlert,
            PassengerAppObserver passengerApp
    ) {
        if (ioFactory == null || monitor == null || stationBoard == null
                || dispatchAlert == null || passengerApp == null) {
            throw new IllegalArgumentException("Las dependencias de ClientObserver no pueden ser nulas.");
        }
        this.input = ioFactory.consoleIn();
        this.output = ioFactory.consoleOut();
        this.monitor = monitor;
        this.stationBoard = stationBoard;
        this.dispatchAlert = dispatchAlert;
        this.passengerApp = passengerApp;

        this.monitor.subscribe(this.stationBoard);
        this.monitor.subscribe(this.dispatchAlert);
        this.monitor.subscribe(this.passengerApp);
    }

    /**
     * Obtiene el monitor de linea asociado.
     *
     * @return instancia de {@link LineMonitor}
     */
    public LineMonitor getMonitor() {
        return monitor;
    }

    /**
     * Obtiene el observador de tablero de estacion.
     *
     * @return instancia de {@link StationBoardObserver}
     */
    public StationBoardObserver getStationBoard() {
        return stationBoard;
    }

    /**
     * Obtiene el observador de alerta de despacho.
     *
     * @return instancia de {@link DispatchAlertObserver}
     */
    public DispatchAlertObserver getDispatchAlert() {
        return dispatchAlert;
    }

    /**
     * Obtiene el observador de app de pasajeros.
     *
     * @return instancia de {@link PassengerAppObserver}
     */
    public PassengerAppObserver getPassengerApp() {
        return passengerApp;
    }

    /**
     * Ejecuta el flujo interactivo por consola para cambiar estados de linea,
     * suscribir o desuscribir canales y consultar notificaciones.
     */
    public void run() {
        output.showLine("=== Notificacion de Estado de Linea (Patron Observer) ===");
        boolean running = true;
        while (running) {
            output.showLine("Linea: " + monitor.getLineCode() + " | Estado actual: " + monitor.getCurrentStatus());
            output.showLine("1. Cambiar estado (NORMAL/DELAYED/SUSPENDED) | 2. Suscribir canal | 3. Desuscribir canal | 4. Ver canales | 5. Salir");
            output.show("Seleccione opcion: ");
            String option = input.nextLine().trim();

            try {
                if ("1".equals(option)) {
                    output.show("Ingrese nuevo estado (NORMAL, DELAYED, SUSPENDED): ");
                    String newStatus = input.nextLine().trim().toUpperCase(Locale.ROOT);
                    String rawSummary = monitor.changeStatus(newStatus);
                    output.showLine("=== NOTIFICACION ENVIADA ===");
                    output.showLine(LineBreakFormatter.format(rawSummary, LineObserver.FIELD_DELIMITER));
                } else if ("2".equals(option)) {
                    LineObserver target = selectChannelPrompt();
                    monitor.subscribe(target);
                    output.showLine("Canal suscrito: " + target.getObserverName());
                } else if ("3".equals(option)) {
                    LineObserver target = selectChannelPrompt();
                    boolean removed = monitor.unsubscribe(target);
                    output.showLine(removed ? "Canal desuscrito: " + target.getObserverName() : "El canal no estaba suscrito.");
                } else if ("4".equals(option)) {
                    output.showLine("=== ULTIMO ESTADO POR CANAL ===");
                    output.showLine(LineBreakFormatter.format(stationBoard.getLastNotificationRaw(), LineObserver.FIELD_DELIMITER));
                    output.showLine(LineBreakFormatter.format(dispatchAlert.getLastNotificationRaw(), LineObserver.FIELD_DELIMITER));
                    output.showLine(LineBreakFormatter.format(passengerApp.getLastNotificationRaw(), LineObserver.FIELD_DELIMITER));
                } else if ("5".equals(option)) {
                    running = false;
                } else {
                    output.showError("Opcion no valida: " + option);
                }
            } catch (IllegalArgumentException ex) {
                output.showError(ex.getMessage());
            }
        }
    }

    /**
     * Solicita al usuario seleccionar uno de los tres canales concretos.
     *
     * @return canal seleccionado
     */
    private LineObserver selectChannelPrompt() {
        output.showLine("1. Tablero de Estacion | 2. Alerta de Despacho | 3. App de Pasajeros");
        output.show("Seleccione canal: ");
        String ch = input.nextLine().trim();
        return switch (ch) {
            case "1" -> stationBoard;
            case "2" -> dispatchAlert;
            case "3" -> passengerApp;
            default -> throw new IllegalArgumentException("Canal no valido: " + ch);
        };
    }
}