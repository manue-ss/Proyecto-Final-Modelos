package co.edu.udistrital.mediator;

/**
 * Interfaz mediadora del patron Mediator para coordinar la prioridad de paso y
 * el bloqueo de accesos conflictivos en una interseccion multimodal.
 */
public interface IntersectionMediator {

    /**
     * Delimitador de campos utilizado en los reportes crudos del modulo.
     */
    String FIELD_DELIMITER = "|";

    /**
     * Registra un participante de trafico dentro de la interseccion coordinada.
     *
     * @param participant participante a registrar (no nulo)
     * @throws IllegalArgumentException si {@code participant} es nulo o no tiene
     *                                  identificador valido
     */
    void registerParticipant(TrafficParticipant participant);

    /**
     * Solicita el paso en verde para el participante indicado, bloqueando los
     * accesos incompatibles y liberando la prioridad previa si corresponde.
     *
     * @param participantId identificador del participante solicitante (no nulo ni
     *                      vacio)
     * @return resumen crudo del estado de los accesos delimitado por
     *         {@link #FIELD_DELIMITER}
     * @throws IllegalArgumentException si {@code participantId} es nulo o vacio
     *                                  o no esta registrado en la interseccion
     */
    String requestGreenPass(String participantId);
}