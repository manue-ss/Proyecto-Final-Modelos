package co.edu.udistrital.visitor;

import co.edu.udistrital.visitor.model.GasStationVisitor;
import co.edu.udistrital.visitor.model.MechanicWorkshopVisitor;
import co.edu.udistrital.visitor.model.ServiceCenterFleet;
import co.edu.udistrital.visitor.model.WheelRegistry;
import co.edu.udistrital.visitor.model.WheelSpec;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.function.Supplier;

/**
 * Cargador externo de configuración y catálogo inicial de llantas desde
 * recursos del subpaquete.
 */
final class ConfigLoader {

    private static final String CONFIG_RESOURCE =
            "/co/edu/udistrital/visitor/config.properties";
    private static final String WHEELS_RESOURCE =
            "/co/edu/udistrital/visitor/wheels.csv";

    private final Supplier<InputStream> configStreamSupplier;
    private final Supplier<InputStream> wheelsStreamSupplier;

    ConfigLoader() {
        this(
                () -> ConfigLoader.class.getResourceAsStream(CONFIG_RESOURCE),
                () -> ConfigLoader.class.getResourceAsStream(WHEELS_RESOURCE)
        );
    }

    ConfigLoader(
            Supplier<InputStream> configStreamSupplier,
            Supplier<InputStream> wheelsStreamSupplier) {
        if (configStreamSupplier == null || wheelsStreamSupplier == null) {
            throw new IllegalArgumentException(
                    "Los proveedores de flujo de ConfigLoader no pueden ser "
                            + "nulos.");
        }
        this.configStreamSupplier = configStreamSupplier;
        this.wheelsStreamSupplier = wheelsStreamSupplier;
    }

    Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream input = configStreamSupplier.get()) {
            if (input == null) {
                throw new IllegalStateException(
                        "No se encontró el archivo de configuración: "
                                + CONFIG_RESOURCE);
            }
            properties.load(
                    new InputStreamReader(input, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Error al leer " + CONFIG_RESOURCE + ": "
                            + e.getMessage(), e);
        }
        return properties;
    }

    ServiceCenterFleet createFleet(
            Properties properties, WheelRegistry wheelCatalog) {
        return new ServiceCenterFleet(
                wheelCatalog,
                readDouble(properties, "vehicle.epsilon"),
                readInt(properties, "vehicle.bus.standard.wheels"),
                readInt(properties, "vehicle.bus.articulated.wheels"),
                readInt(properties, "vehicle.uber.wheels"),
                readInt(properties, "vehicle.motorcycle.wheels")
        );
    }

    GasStationVisitor createGasStationVisitor(Properties properties) {
        return new GasStationVisitor(
                readDouble(properties, "station.price.diesel"),
                readDouble(properties, "station.price.euro.diesel"),
                readDouble(properties, "station.price.regular.gasoline"),
                readDouble(properties, "station.price.extra.gasoline"),
                readInt(properties, "vehicle.motorcycle.high.displacement.cc")
        );
    }

    MechanicWorkshopVisitor createMechanicWorkshopVisitor(
            Properties properties) {
        return new MechanicWorkshopVisitor(
                readDouble(properties, "workshop.fee.bus.standard.calibration"),
                readDouble(
                        properties,
                        "workshop.fee.bus.articulated.calibration"),
                readDouble(properties, "workshop.fee.uber.urban.alignment"),
                readDouble(properties, "workshop.fee.uber.hybrid.alignment"),
                readDouble(
                        properties,
                        "workshop.fee.motorcycle.chain.adjustment"),
                readDouble(
                        properties,
                        "workshop.fee.motorcycle.sport.balance"),
                readInt(properties, "vehicle.motorcycle.high.displacement.cc")
        );
    }

    List<WheelSpec> loadWheelSpecs() {
        List<WheelSpec> specs = new ArrayList<>();
        try (InputStream input = wheelsStreamSupplier.get()) {
            if (input == null) {
                throw new IllegalStateException(
                        "No se encontró el catálogo de llantas: "
                                + WHEELS_RESOURCE);
            }
            var reader = new BufferedReader(
                    new InputStreamReader(input, StandardCharsets.UTF_8));
            try (reader) {
                String line;
                int lineNumber = 0;
                while ((line = reader.readLine()) != null) {
                    lineNumber++;
                    String stripped = line.strip();
                    if (stripped.isEmpty() || stripped.startsWith("#")) {
                        continue;
                    }
                    specs.add(parseWheelLine(stripped, lineNumber));
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Error al leer " + WHEELS_RESOURCE + ": "
                            + e.getMessage(), e);
        }

        if (specs.isEmpty()) {
            throw new IllegalStateException(
                    "El catálogo de llantas " + WHEELS_RESOURCE
                            + " está vacío.");
        }
        return List.copyOf(specs);
    }

    private WheelSpec parseWheelLine(String line, int lineNumber) {
        String[] parts = line.split(";", -1);
        if (parts.length != 3) {
            throw new IllegalStateException(
                    "Línea inválida en " + WHEELS_RESOURCE + " ("
                            + lineNumber + "): " + line);
        }
        try {
            double price = Double.parseDouble(parts[2].strip());
            return new WheelSpec(parts[0], parts[1], price);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                    "Datos inválidos en " + WHEELS_RESOURCE + " ("
                            + lineNumber + "): " + e.getMessage(), e);
        }
    }

    private String readRequired(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Falta la propiedad '" + key + "' en " + CONFIG_RESOURCE);
        }
        return value.strip();
    }

    private int readInt(Properties properties, String key) {
        String raw = readRequired(properties, key);
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new IllegalStateException(
                    "La propiedad '" + key + "' no es un entero válido: "
                            + raw, e);
        }
    }

    private double readDouble(Properties properties, String key) {
        String raw = readRequired(properties, key);
        try {
            return Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            throw new IllegalStateException(
                    "La propiedad '" + key + "' no es un decimal válido: "
                            + raw, e);
        }
    }
}
