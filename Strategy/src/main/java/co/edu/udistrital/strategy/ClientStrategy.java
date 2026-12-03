package co.edu.udistrital.strategy;

import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.IOut;
import co.edu.udistrital.io.view.LineBreakFormatter;

/**
 * Fachada cliente con interfaz de consola basada en {@code CommonIO} para
 * ingresar distancia y zonas, alternar estrategias en caliente y comparar
 * tarifas.
 */
public class ClientStrategy {

    private final IIn input;
    private final IOut output;
    private final FareCalculator calculator;

    /**
     * Construye el cliente con flujos de consola de {@link IOFactory} y una
     * calculadora con {@link DistanceFareStrategy}.
     */
    public ClientStrategy() {
        this(new IOFactory(), new FareCalculator(new DistanceFareStrategy()));
    }

    /**
     * Construye el cliente inyectando la fabrica de E/S y la calculadora de
     * tarifas.
     *
     * @param ioFactory  fabrica de componentes de consola
     * @param calculator calculadora de tarifas
     * @throws IllegalArgumentException si {@code ioFactory} o {@code calculator}
     *                                  es nulo
     */
    public ClientStrategy(IOFactory ioFactory, FareCalculator calculator) {
        if (ioFactory == null || calculator == null) {
            throw new IllegalArgumentException("Las dependencias de ClientStrategy no pueden ser nulas.");
        }
        this.input = ioFactory.consoleIn();
        this.output = ioFactory.consoleOut();
        this.calculator = calculator;
    }

    /**
     * Obtiene la calculadora de tarifas asociada.
     *
     * @return instancia de {@link FareCalculator}
     */
    public FareCalculator getCalculator() {
        return calculator;
    }

    /**
     * Ejecuta el flujo interactivo por consola para liquidar viajes, cambiar
     * de estrategia y comparar valores entre estrategias.
     */
    public void run() {
        output.showLine("=== Calculo Intercambiable de Tarifa Urbana (Patron Strategy) ===");
        boolean running = true;
        while (running) {
            output.showLine("Estrategia activa: " + calculator.getStrategy().getStrategyName());
            output.showLine("1. Calcular tarifa | 2. Cambiar estrategia | 3. Comparar 3 estrategias | 4. Salir");
            output.show("Seleccione opcion: ");
            String option = input.nextLine().trim();

            try {
                if ("1".equals(option)) {
                    output.show("Ingrese distancia en km: ");
                    double distanceKm = input.nextDouble();
                    output.show("Ingrese numero de zonas: ");
                    int zones = input.nextInt();
                    String raw = calculator.calculateRawSummary(distanceKm, zones);
                    output.showLine("=== LIQUIDACION DE VIAJE ===");
                    output.showLine(LineBreakFormatter.format(raw, FareStrategy.FIELD_DELIMITER));
                } else if ("2".equals(option)) {
                    output.showLine("1. Distancia | 2. Zonas | 3. Tarifa Plana Promocional");
                    output.show("Seleccione estrategia: ");
                    String sOpt = input.nextLine().trim();
                    FareStrategy chosen = switch (sOpt) {
                        case "1" -> new DistanceFareStrategy();
                        case "2" -> new ZoneFareStrategy();
                        case "3" -> new FlatFareStrategy();
                        default -> throw new IllegalArgumentException("Estrategia no valida: " + sOpt);
                    };
                    calculator.setStrategy(chosen);
                    output.showLine("Estrategia actualizada a: " + chosen.getStrategyName());
                } else if ("3".equals(option)) {
                    output.show("Ingrese distancia en km: ");
                    double distanceKm = input.nextDouble();
                    output.show("Ingrese numero de zonas: ");
                    int zones = input.nextInt();

                    FareStrategy previous = calculator.getStrategy();
                    calculator.setStrategy(new DistanceFareStrategy());
                    output.showLine(LineBreakFormatter.format(calculator.calculateRawSummary(distanceKm, zones), FareStrategy.FIELD_DELIMITER));

                    calculator.setStrategy(new ZoneFareStrategy());
                    output.showLine(LineBreakFormatter.format(calculator.calculateRawSummary(distanceKm, zones), FareStrategy.FIELD_DELIMITER));

                    calculator.setStrategy(new FlatFareStrategy());
                    output.showLine(LineBreakFormatter.format(calculator.calculateRawSummary(distanceKm, zones), FareStrategy.FIELD_DELIMITER));

                    calculator.setStrategy(previous);
                } else if ("4".equals(option)) {
                    running = false;
                } else {
                    output.showError("Opcion no valida: " + option);
                }
            } catch (IllegalArgumentException ex) {
                output.showError(ex.getMessage());
            }
        }
    }
}