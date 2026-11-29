package co.edu.udistrital.abstractfactory;

import co.edu.udistrital.abstractfactory.controller.Client;
import co.edu.udistrital.abstractfactory.model.MechanismFactory;
import co.edu.udistrital.abstractfactory.model.nfc.NfcStationFactory;
import co.edu.udistrital.abstractfactory.model.qr.QrStationFactory;
import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.io.view.IOFactory;

import java.util.NoSuchElementException;

/**
 * Punto de entrada interactivo por consola para operar estaciones NFC o QR mediante {@code CommonIO}.
 */
public class AbstractFactoryInteractiveTest {

    private AbstractFactoryInteractiveTest() {
    }

    /**
     * Inicia la sesión interactiva permitiendo seleccionar tecnología y ejecutar operaciones de estación.
     *
     * @param args argumentos de línea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        IOFactory ioFactory = new IOFactory();
        IIn in = ioFactory.consoleIn();
        IOut out = ioFactory.consoleOut();

        try {
            MechanismFactory selectedFactory = selectTechnology(in, out);
            if (selectedFactory == null) {
                out.showLine("Sesión finalizada.");
                return;
            }
            Client client = new Client(selectedFactory, out);
            runMenu(client, in, out);
        } catch (NoSuchElementException ex) {
            out.showLine("\nFin de entrada detectado. Cerrando sesión interactiva.");
        }
    }

    private static MechanismFactory selectTechnology(IIn in, IOut out) {
        while (true) {
            out.showLine("\n=== SELECCIÓN DE ESTACIÓN MULTIMODAL ===");
            out.showLine("1. Estación NFC / Tarjeta Inteligente");
            out.showLine("2. Estación QR / Pase Móvil");
            out.showLine("0. Salir");
            out.show("Seleccione tecnología: ");

            int option;
            try {
                option = in.nextInt();
            } catch (IllegalArgumentException ex) {
                out.showError(ex.getMessage());
                continue;
            }

            switch (option) {
                case 1 -> {
                    return new NfcStationFactory();
                }
                case 2 -> {
                    return new QrStationFactory();
                }
                case 0 -> {
                    return null;
                }
                default -> out.showError("Opción inválida. Seleccione 1, 2 o 0.");
            }
        }
    }

    private static void runMenu(Client client, IIn in, IOut out) {
        boolean running = true;
        while (running) {
            out.showLine("\n--- Menú de Operación ---");
            out.showLine("1. Recargar credencial");
            out.showLine("2. Validar ingreso por torniquete");
            out.showLine("3. Consultar saldo");
            out.showLine("0. Salir");
            out.show("Seleccione una opción: ");

            int option;
            try {
                option = in.nextInt();
            } catch (IllegalArgumentException ex) {
                out.showError(ex.getMessage());
                continue;
            }

            switch (option) {
                case 1 -> {
                    out.show("Ingrese credencial: ");
                    String credential = in.nextLine().trim();
                    out.show("Ingrese monto a recargar: ");
                    try {
                        double amount = in.nextDouble();
                        client.topUpCredential(credential, amount);
                    } catch (IllegalArgumentException ex) {
                        out.showError(ex.getMessage());
                    }
                }
                case 2 -> {
                    out.show("Ingrese credencial: ");
                    String credential = in.nextLine().trim();
                    try {
                        client.processPassengerEntry(credential);
                    } catch (IllegalArgumentException ex) {
                        out.showError(ex.getMessage());
                    }
                }
                case 3 -> {
                    out.show("Ingrese credencial: ");
                    String credential = in.nextLine().trim();
                    try {
                        client.consultBalance(credential);
                    } catch (IllegalArgumentException ex) {
                        out.showError(ex.getMessage());
                    }
                }
                case 0 -> running = false;
                default -> out.showError("Opción no reconocida.");
            }
        }
    }
}
