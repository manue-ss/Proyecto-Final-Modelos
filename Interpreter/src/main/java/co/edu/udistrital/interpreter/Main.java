package co.edu.udistrital.interpreter;

import co.edu.udistrital.interpreter.controller.Client;
import co.edu.udistrital.interpreter.model.BooleanRuleParser;
import co.edu.udistrital.interpreter.model.IRuleParser;
import co.edu.udistrital.interpreter.model.IStationValidator;
import co.edu.udistrital.interpreter.model.StationValidator;
import co.edu.udistrital.interpreter.view.ConsoleInterpreterView;
import co.edu.udistrital.interpreter.view.ConsoleMenu;
import co.edu.udistrital.interpreter.view.IInterpreterView;
import co.edu.udistrital.io.view.IIn;
import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.IOut;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Punto de entrada y raíz de composición que carga la configuración inicial,
 * ensambla las capas del patrón Interpreter y lanza el menú de consola.
 */
public class Main {

    private static final String CONFIG_RESOURCE
            = "/co/edu/udistrital/interpreter/config.properties";

    private Main() {
    }

    /**
     * Inicia la aplicación de consola del módulo Interpreter.
     *
     * @param args argumentos de línea de comandos
     */
    public static void main(String[] args) {
        new Main().launch();
    }

    private void launch() {
        Properties config = loadConfig();
        String validatorId = requireProperty(config, "validator.id");
        String policyName = requireProperty(config, "validator.policy.name");
        String policyRule = requireProperty(config, "validator.policy.rule");

        IOFactory ioFactory = new IOFactory();
        IIn in = ioFactory.consoleIn();
        IOut out = ioFactory.consoleOut();

        IRuleParser parser = new BooleanRuleParser();
        IStationValidator validator = new StationValidator(
                validatorId,
                policyName,
                policyRule,
                parser
        );
        IInterpreterView view = new ConsoleInterpreterView(out);

        Client client = new Client(validator, view);
        ConsoleMenu menu = new ConsoleMenu(client, in, out);
        menu.start();
    }

    private Properties loadConfig() {
        Properties properties = new Properties();
        try (InputStream stream = Main.class.getResourceAsStream(
                CONFIG_RESOURCE)) {
            if (stream == null) {
                throw new IllegalStateException(
                        "No se encontró el archivo de configuración: "
                        + CONFIG_RESOURCE
                );
            }
            try (InputStreamReader reader = new InputStreamReader(
                    stream,
                    StandardCharsets.UTF_8)) {
                properties.load(reader);
            }
        }
        catch (IOException e) {
            throw new IllegalStateException(
                    "No fue posible leer la configuración inicial.",
                    e
            );
        }
        return properties;
    }

    private String requireProperty(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException(
                    "Falta la propiedad obligatoria '" + key
                    + "' en la configuración."
            );
        }
        return value.trim();
    }
}
