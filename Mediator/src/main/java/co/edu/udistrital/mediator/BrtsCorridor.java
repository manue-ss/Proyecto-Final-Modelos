package co.edu.udistrital.mediator;

/**
 * Participante concreto que representa el Corredor Troncal (BRT) dentro de la
 * interseccion multimodal.
 */
public class BrtsCorridor extends TrafficParticipant {

    /**
     * Crea el participante del corredor troncal BRT.
     *
     * @param participantId identificador del participante
     */
    public BrtsCorridor(String participantId) {
        super(participantId, "Corredor Troncal BRT");
    }
}