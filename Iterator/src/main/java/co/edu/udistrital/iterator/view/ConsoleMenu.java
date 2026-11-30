package co.edu.udistrital.iterator.view;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.iterator.controller.Client;

/**
 * Menú interactivo de consola que captura las entradas del usuario mediante {@link IIn}
 * y delega cada caso de uso al controlador {@link Client}.
 */
public class ConsoleMenu {

    private final Client client;
    private final IIn in;
    private final IOut out;

    /**
     * Construye el menú de consola con el controlador y las abstracciones de I/O.
     *
     * @param client controlador de casos de uso
     * @param in abstracción de entrada
     * @param out abstracción de salida
     * @throws IllegalArgumentException si alguna dependencia es nula
     */
    public ConsoleMenu(Client client, IIn in, IOut out) {
        if (client == null || in == null || out == null) {
            throw new IllegalArgumentException("El controlador y los canales de entrada/salida son obligatorios.");
        }
        this.client = client;
        this.in = in;
        this.out = out;
    }

    /**
     * Ejecuta el ciclo principal del menú hasta que el usuario elija salir.
     */
    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            Integer option = readOption();
            if (option == null) {
                continue;
            }
            running = dispatchOption(option);
        }
        in.close();
    }

    private void printMenu() {
        out.showLine("");
        out.showLine("=== Sistema de Transporte Público - Itinerario de Paradas (Iterator) ===");
        out.showLine("1. Registrar parada en el corredor");
        out.showLine("2. Iniciar/Reiniciar recorrido general (Todas las paradas)");
        out.showLine("3. Siguiente parada (Recorrido general)");
        out.showLine("4. Iniciar/Reiniciar recorrido asistencia (Solo accesibles PMR)");
        out.showLine("5. Siguiente parada (Recorrido accesible PMR)");
        out.showLine("6. Consultar estado del itinerario y cursores");
        out.showLine("0. Salir");
        out.show("Seleccione una opción: ");
    }

    private Integer readOption() {
        try {
            return in.nextInt();
        } catch (IllegalArgumentException e) {
            out.showError(e.getMessage());
            return null;
        }
    }

    private boolean dispatchOption(int option) {
        switch (option) {
            case 1 -> handleAddStop();
            case 2 -> client.startAllStopsTraversal();
            case 3 -> client.nextAllStop();
            case 4 -> client.startAccessibleStopsTraversal();
            case 5 -> client.nextAccessibleStop();
            case 6 -> client.showItineraryStatus();
            case 0 -> {
                out.showLine("Saliendo del sistema de itinerarios.");
                return false;
            }
            default -> out.showError("Opción no válida. Intente nuevamente.");
        }
        return true;
    }

    private void handleAddStop() {
        out.show("Código de la parada: ");
        String code = in.nextLine();
        out.show("Nombre de la parada: ");
        String name = in.nextLine();
        out.show("Zona o sector: ");
        String zone = in.nextLine();
        Boolean accessible = readYesNo("¿Es accesible para PMR? (s/n): ");
        if (accessible == null) {
            return;
        }
        client.addStop(code, name, zone, accessible);
    }

    private Boolean readYesNo(String prompt) {
        out.show(prompt);
        String answer = in.nextLine().trim().toLowerCase();
        if ("s".equals(answer) || "si".equals(answer) || "sí".equals(answer)) {
            return true;
        }
        if ("n".equals(answer) || "no".equals(answer)) {
            return false;
        }
        out.showError("Respuesta inválida. Ingrese 's' para sí o 'n' para no.");
        return null;
    }
}
