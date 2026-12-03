package co.edu.udistrital.interpreter.model;

import java.util.Locale;

/**
 * Contexto del patrón Interpreter con los atributos normalizados de un viaje
 * en el sistema de transporte público.
 *
 * @param cardCode    código de la tarjeta del pasajero
 * @param stationName nombre de la estación de validación
 * @param fareZone    token de zona tarifaria
 * @param timeSlot    token de franja horaria
 * @param dayType     token de tipo de día
 */
public record TravelContext(
        String cardCode,
        String stationName,
        String fareZone,
        String timeSlot,
        String dayType) {

    /**
     * Valida los invariantes del viaje y normaliza cada token.
     *
     * @throws IllegalArgumentException si algún campo es nulo, vacío o
     *                                  contiene un token inválido
     */
    public TravelContext {
        if (cardCode == null || cardCode.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El código de la tarjeta no puede ser nulo ni vacío."
            );
        }
        if (stationName == null || stationName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre de la estación no puede ser nulo ni vacío."
            );
        }

        cardCode = cardCode.trim().toUpperCase(Locale.ROOT);
        stationName = stationName.trim();
        fareZone = new RuleToken(normalize(fareZone, "zona tarifaria")).value();
        timeSlot = new RuleToken(normalize(timeSlot, "franja horaria")).value();
        dayType = new RuleToken(normalize(dayType, "tipo de día")).value();
    }

    /**
     * Comprueba si un token terminal está presente en el viaje.
     *
     * @param token identificador terminal a consultar
     *
     * @return {@code true} si el token coincide con zona, franja o día
     *
     * @throws IllegalArgumentException si el token es nulo, vacío o inválido
     */
    public boolean hasToken(String token) {
        return hasToken(new RuleToken(normalize(token, "token de consulta")));
    }

    boolean hasToken(RuleToken token) {
        String value = token.value();
        return value.equals(fareZone)
                || value.equals(timeSlot)
                || value.equals(dayType);
    }

    private String normalize(String raw, String fieldName) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El campo '" + fieldName + "' no puede ser nulo ni vacío."
            );
        }
        return raw.trim().replaceAll("\\s+", "_");
    }
}
