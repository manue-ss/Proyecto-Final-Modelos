package co.edu.udistrital.chainofres.view;

import co.edu.udistrital.chainofres.model.IncidentResolution;
import java.util.List;

/**
 * Abstracción de salida de la vista para mostrar resultados y errores de
 * incidencias.
 */
public interface IIncidentOutput {

    /**
     * Presenta el resultado del procesamiento de una incidencia y su traza de
     * escalamiento.
     *
     * @param resolution resultado obtenido de la cadena de responsabilidad
     */
    void showResolution(IncidentResolution resolution);

    /**
     * Presenta el historial de incidencias procesadas en la sesión.
     *
     * @param history lista inmutable de resoluciones registradas
     */
    void showHistory(List<IncidentResolution> history);

    /**
     * Presenta un mensaje de error controlado al usuario.
     *
     * @param errorMessage descripción del error ocurrido
     */
    void showError(String errorMessage);
}
