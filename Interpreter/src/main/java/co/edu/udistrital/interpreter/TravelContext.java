// Archivo: TravelContext.java | Paquete: co.edu.udistrital.interpreter
package co.edu.udistrital.interpreter;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Contexto interno del módulo (package-private) para el patrón Interpreter que encapsula
 * las condiciones de un viaje al momento de validarse en una estación.
 */
class TravelContext {

    static final String LINE_DELIMITER = "|";

    private final String cardCode;
    private final String stationName;
    private final String fareZone;
    private final String timeSlot;
    private final String dayType;
    private final Set<String> activeTokens;

    TravelContext(String cardCode, String stationName, String fareZone, String timeSlot, String dayType) {
        if (cardCode == null || cardCode.trim().isEmpty()) {
            throw new IllegalArgumentException("El código de la tarjeta no puede ser nulo ni vacío.");
        }
        if (stationName == null || stationName.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la estación no puede ser nulo ni vacío.");
        }
        this.cardCode = cardCode.trim().toUpperCase(Locale.ROOT);
        this.stationName = stationName.trim();
        this.fareZone = normalizeToken(fareZone, "zona tarifaria");
        this.timeSlot = normalizeToken(timeSlot, "franja horaria");
        this.dayType = normalizeToken(dayType, "tipo de día");

        Set<String> tokens = new LinkedHashSet<>(4);
        tokens.add(this.fareZone);
        tokens.add(this.timeSlot);
        tokens.add(this.dayType);
        this.activeTokens = Collections.unmodifiableSet(tokens);
    }

    boolean hasToken(String token) {
        String normalized = normalizeToken(token, "token de consulta");
        return activeTokens.contains(normalized);
    }

    private String normalizeToken(String rawToken, String fieldName) {
        if (rawToken == null || rawToken.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo '" + fieldName + "' no puede ser nulo ni vacío.");
        }
        return rawToken.trim().toUpperCase(Locale.ROOT).replace(' ', '_');
    }

    String getCardCode() {
        return cardCode;
    }

    String getStationName() {
        return stationName;
    }

    String getFareZone() {
        return fareZone;
    }

    String getTimeSlot() {
        return timeSlot;
    }

    String getDayType() {
        return dayType;
    }

    Set<String> getActiveTokens() {
        return activeTokens;
    }

    @Override
    public String toString() {
        return "Tarjeta: " + cardCode
                + LINE_DELIMITER + "Estación: " + stationName
                + LINE_DELIMITER + "Zona Tarifaria: " + fareZone
                + LINE_DELIMITER + "Franja Horaria: " + timeSlot
                + LINE_DELIMITER + "Tipo de Día: " + dayType
                + LINE_DELIMITER + "Tokens Activos: " + activeTokens;
    }
}
