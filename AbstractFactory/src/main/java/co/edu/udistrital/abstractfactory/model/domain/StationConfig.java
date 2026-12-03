package co.edu.udistrital.abstractfactory.model.domain;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Instantánea inmutable y validada de las tarifas configuradas en
 * {@code config.properties}.
 *
 * @param globalFare tarifa base global del sistema
 * @param nfcFare    tarifa aplicada en estaciones NFC
 * @param qrFare     tarifa aplicada en estaciones QR
 */
public record StationConfig(double globalFare, double nfcFare, double qrFare) {

    private static final String DEFAULT_PROPERTIES_RESOURCE = "/config.properties";

    /**
     * Valida que todas las tarifas de la configuración sean finitas y mayores
     * que cero.
     *
     * @throws IllegalArgumentException si alguna tarifa no es finita o es menor
     *                                  o igual a cero
     */
    public StationConfig {
        validatePositiveFinite(globalFare, "fare.global");
        validatePositiveFinite(nfcFare, "fare.nfc");
        validatePositiveFinite(qrFare, "fare.qr");
    }

    /**
     * Carga la configuración por defecto desde {@code /config.properties} en el
     * classpath.
     *
     * @return instancia validada de {@link StationConfig}
     *
     * @throws IllegalStateException si el recurso no existe o no puede leerse
     */
    public static StationConfig loadDefault() {
        try (InputStream input
                = StationConfig.class.getResourceAsStream(DEFAULT_PROPERTIES_RESOURCE)) {
            if (input == null) {
                throw new IllegalStateException(
                        "No se encontró el archivo de configuración "
                        + DEFAULT_PROPERTIES_RESOURCE + " en el classpath.");
            }
            return fromInputStream(input);
        }
        catch (IOException e) {
            throw new IllegalStateException(
                    "Error al leer el archivo config.properties: "
                    + e.getMessage(), e);
        }
    }

    /**
     * Carga la configuración desde un archivo {@code .properties} externo
     * validado.
     *
     * @param externalFilePath ruta del archivo de propiedades externo
     *
     * @return instancia validada de {@link StationConfig}
     *
     * @throws IllegalArgumentException si la ruta es inválida, no termina en
     *                                  {@code .properties} o no es un archivo
     *                                  regular
     */
    public static StationConfig loadFromExternalFile(Path externalFilePath) {
        if (externalFilePath == null) {
            throw new IllegalArgumentException(
                    "La ruta del archivo properties no puede ser nula.");
        }

        Path normalized = externalFilePath.toAbsolutePath().normalize();

        if (!normalized.getFileName().toString().endsWith(".properties")) {
            throw new IllegalArgumentException(
                    "El archivo de configuración debe tener extensión .properties.");
        }

        if (!Files.isRegularFile(normalized)) {
            throw new IllegalArgumentException(
                    "No se encontró un archivo regular en: " + normalized);
        }

        try (InputStream input = Files.newInputStream(normalized)) {
            return fromInputStream(input);
        }
        catch (IOException e) {
            throw new IllegalArgumentException(
                    "No se pudo leer el archivo properties externo: "
                    + normalized, e);
        }
    }

    private static StationConfig fromInputStream(InputStream input)
            throws IOException {
        Properties props = new Properties();
        props.load(input);

        double global = parsePositiveFinite(props, "fare.global", null);
        double nfc = parsePositiveFinite(props, "fare.nfc", global);
        double qr = parsePositiveFinite(props, "fare.qr", global);
        return new StationConfig(global, nfc, qr);
    }

    private static double parsePositiveFinite(Properties props, String key,
            Double fallback) {
        String raw = props.getProperty(key);

        if (raw == null || raw.trim().isEmpty()) {
            if (fallback != null) {
                return fallback;
            }
            throw new IllegalArgumentException(
                    "Propiedad requerida no encontrada o vacía: " + key);
        }

        try {
            double parsed = Double.parseDouble(raw.trim());
            validatePositiveFinite(parsed, key);
            return parsed;
        }
        catch (NumberFormatException e) {
            throw new IllegalArgumentException("La propiedad '"
                    + key + "' no contiene un decimal válido: " + raw);
        }
    }

    private static void validatePositiveFinite(double value, String key) {
        if (!Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException(
                    "La tarifa '" + key
                    + "' debe ser un número finito mayor que cero: "
                    + value);
        }
    }
}
