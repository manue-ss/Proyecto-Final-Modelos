// Archivo: LineBreakFormatter.java | Paquete: co.edu.udistrital.interpreter.view
package co.edu.udistrital.io.view;

import java.util.regex.Pattern;

/**
 * Clase de utilidad externa que transforma cadenas crudas (toString y reportes
 * del modelo) en bloques multilínea utilizando el carácter de corte de línea
 * configurado, preservando el SRP.
 */
public final class LineBreakFormatter {

    private LineBreakFormatter() {
    }

    /**
     * Formatea una cadena cruda reemplazando el carácter de corte de línea por
     * saltos de línea reales.
     *
     * @param rawText       cadena cruda retornada por el modelo con
     *                      delimitadores
     * @param lineDelimiter carácter o secuencia de corte de línea
     *
     * @return cadena formateada en múltiples líneas para visualización
     */
    public static String format(String rawText, String lineDelimiter) {
        if (rawText == null || rawText.isEmpty()) {
            return "";
        }
        if (lineDelimiter == null || lineDelimiter.isEmpty()) {
            return rawText;
        }
        String[] segments = rawText.split(Pattern.quote(lineDelimiter));
        StringBuilder formatted = new StringBuilder();
        for (int i = 0; i < segments.length; i++) {
            if (i > 0) {
                formatted.append(System.lineSeparator());
            }
            formatted.append("  ").append(segments[i].trim());
        }
        return formatted.toString();
    }
}
