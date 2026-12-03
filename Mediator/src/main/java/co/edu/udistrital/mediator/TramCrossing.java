package co.edu.udistrital.mediator;

/**
 * Participante concreto que representa el Cruce Tranviario o Ferroviario
 * dentro de la interseccion multimodal.
 */
public class TramCrossing extends TrafficParticipant {

    /**
     * Crea el participante del cruce tranviario/ferroviario.
     *
     * @param participantId identificador del participante
     */
    public TramCrossing(String participantId) {
        super(participantId, "Cruce Tranviario/Ferroviario");
    }
}