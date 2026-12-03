package co.edu.udistrital.interpreter.model;

import java.util.List;

/**
 * Contrato del validador de estación que administra la política booleana
 * activa, el registro de viajes y la evaluación de acceso.
 */
public interface IStationValidator {

    /**
     * Obtiene la instantánea actual de la política activa en el validador.
     *
     * @return instantánea de política activa
     */
    PolicySnapshot getActivePolicy();

    /**
     * Parsea y actualiza la política tarifaria activa del validador.
     *
     * @param policyName nombre descriptivo de la política
     * @param ruleText   expresión booleana en texto
     *
     * @return instantánea de la nueva política activa
     *
     * @throws IllegalArgumentException si el nombre o la regla son inválidos
     */
    PolicySnapshot updatePolicy(String policyName, String ruleText);

    /**
     * Crea y registra un contexto de viaje rechazando tarjetas duplicadas.
     *
     * @param cardCode    código de la tarjeta del pasajero
     * @param stationName nombre de la estación de validación
     * @param fareZone    token de zona tarifaria
     * @param timeSlot    token de franja horaria
     * @param dayType     token de tipo de día
     *
     * @return contexto de viaje registrado
     *
     * @throws IllegalArgumentException si algún dato es inválido o la tarjeta
     *                                  ya existe
     */
    TravelContext registerTrip(
            String cardCode,
            String stationName,
            String fareZone,
            String timeSlot,
            String dayType
    );

    /**
     * Devuelve una copia inmutable de los viajes registrados.
     *
     * @return lista inmutable de contextos registrados
     */
    List<TravelContext> getRegisteredTrips();

    /**
     * Evalúa un viaje registrado frente a la política activa del validador.
     *
     * @param cardCode código de la tarjeta registrada
     *
     * @return resultado tipado de la evaluación
     *
     * @throws IllegalArgumentException si el código es nulo, vacío o no
     *                                  existe en el registro
     */
    EvaluationResult evaluateRegisteredTrip(String cardCode);

    /**
     * Evalúa todos los viajes registrados frente a la política activa.
     *
     * @return lista inmutable de resultados de evaluación
     */
    List<EvaluationResult> evaluateAllRegisteredTrips();

    /**
     * Evalúa un viaje puntual frente a la política activa sin almacenarlo.
     *
     * @param cardCode    código de la tarjeta del pasajero
     * @param stationName nombre de la estación de validación
     * @param fareZone    token de zona tarifaria
     * @param timeSlot    token de franja horaria
     * @param dayType     token de tipo de día
     *
     * @return resultado tipado de la evaluación
     *
     * @throws IllegalArgumentException si algún dato del viaje es inválido
     */
    EvaluationResult evaluateAdHocTrip(
            String cardCode,
            String stationName,
            String fareZone,
            String timeSlot,
            String dayType
    );

    /**
     * Interpreta una regla booleana libre sobre los datos de un viaje sin
     * modificar la política activa del validador.
     *
     * @param ruleText    expresión booleana libre
     * @param cardCode    código de la tarjeta del pasajero
     * @param stationName nombre de la estación de validación
     * @param fareZone    token de zona tarifaria
     * @param timeSlot    token de franja horaria
     * @param dayType     token de tipo de día
     *
     * @return resultado tipado de la evaluación personalizada
     *
     * @throws IllegalArgumentException si la regla o algún dato es inválido
     */
    CustomEvaluation evaluateCustomRule(
            String ruleText,
            String cardCode,
            String stationName,
            String fareZone,
            String timeSlot,
            String dayType
    );
}
