// Archivo: WheelRegistry.java | Paquete: co.edu.udistrital.visitor
package co.edu.udistrital.visitor;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Registro dinámico interno (package-private) de tipos de llantas cargado desde /wheels.json
 * y extensible en tiempo de ejecución.
 */
final class WheelRegistry {

    private static final String DEFAULT_JSON_RESOURCE = "/wheels.json";
    private static final Pattern JSON_OBJECT_PATTERN = Pattern.compile("\\{([^}]*)\\}");
    private static final Pattern STRING_FIELD_PATTERN = Pattern.compile("\"(\\w+)\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern NUMBER_FIELD_PATTERN = Pattern.compile("\"price\"\\s*:\\s*([0-9]+(?:\\.[0-9]+)?)");

    private static final Map<String, List<WheelSpec>> WHEELS_BY_VEHICLE = new LinkedHashMap<>();

    static {
        loadDefaultRegistry();
    }

    private WheelRegistry() {
    }

    static void loadDefaultRegistry() {
        try (InputStream input = WheelRegistry.class.getResourceAsStream(DEFAULT_JSON_RESOURCE)) {
            if (input == null) {
                throw new IllegalStateException("No se encontró el archivo JSON de llantas: " + DEFAULT_JSON_RESOURCE);
            }
            String jsonContent = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            parseAndLoadJson(jsonContent);
        } catch (IOException e) {
            throw new IllegalStateException("Error al leer wheels.json: " + e.getMessage(), e);
        }
    }

    static void loadFromExternalJson(Path jsonFilePath) {
        if (jsonFilePath == null || !Files.exists(jsonFilePath)) {
            throw new IllegalArgumentException("El archivo JSON especificado no existe.");
        }
        try {
            String jsonContent = Files.readString(jsonFilePath, StandardCharsets.UTF_8);
            parseAndLoadJson(jsonContent);
        } catch (IOException e) {
            throw new IllegalArgumentException("No se pudo leer el archivo JSON de llantas: " + e.getMessage(), e);
        }
    }

    static WheelSpec registerWheel(String vehicleType, String wheelName, double unitPrice) {
        WheelSpec newSpec = new WheelSpec(vehicleType, wheelName, unitPrice);
        String key = newSpec.getVehicleType().toUpperCase(Locale.ROOT);
        List<WheelSpec> list = WHEELS_BY_VEHICLE.computeIfAbsent(key, k -> new ArrayList<>());

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getName().equalsIgnoreCase(newSpec.getName())) {
                list.set(i, newSpec);
                return newSpec;
            }
        }
        list.add(newSpec);
        return newSpec;
    }

    static List<WheelSpec> getWheelsForVehicleType(String vehicleType) {
        if (vehicleType == null || vehicleType.trim().isEmpty()) {
            throw new IllegalArgumentException("El tipo de vehículo no puede ser nulo ni vacío.");
        }
        List<WheelSpec> specs = WHEELS_BY_VEHICLE.get(vehicleType.trim().toUpperCase(Locale.ROOT));
        if (specs == null || specs.isEmpty()) {
            throw new IllegalArgumentException(
                    "No hay llantas registradas en el sistema para el tipo de vehículo: " + vehicleType);
        }
        return Collections.unmodifiableList(specs);
    }

    static WheelSpec getDefaultWheelForVehicleType(String vehicleType) {
        return getWheelsForVehicleType(vehicleType).get(0);
    }

    static WheelSpec findWheelForVehicleType(String vehicleType, String wheelName) {
        if (wheelName == null || wheelName.trim().isEmpty()) {
            return getDefaultWheelForVehicleType(vehicleType);
        }
        String targetName = wheelName.trim();
        for (WheelSpec spec : getWheelsForVehicleType(vehicleType)) {
            if (spec.getName().equalsIgnoreCase(targetName)) {
                return spec;
            }
        }
        throw new IllegalArgumentException(
                "La llanta '" + targetName + "' no está registrada para el tipo de vehículo " + vehicleType + ".");
    }

    private static void parseAndLoadJson(String jsonContent) {
        WHEELS_BY_VEHICLE.clear();
        Matcher objectMatcher = JSON_OBJECT_PATTERN.matcher(jsonContent);
        while (objectMatcher.find()) {
            String body = objectMatcher.group(1);
            String vehicleType = null;
            String name = null;

            Matcher stringMatcher = STRING_FIELD_PATTERN.matcher(body);
            while (stringMatcher.find()) {
                String field = stringMatcher.group(1);
                String val = stringMatcher.group(2);
                if ("vehicleType".equals(field)) {
                    vehicleType = val;
                } else if ("name".equals(field)) {
                    name = val;
                }
            }

            Matcher priceMatcher = NUMBER_FIELD_PATTERN.matcher(body);
            if (vehicleType != null && name != null && priceMatcher.find()) {
                double price = Double.parseDouble(priceMatcher.group(1));
                registerWheel(vehicleType, name, price);
            }
        }
    }
}
