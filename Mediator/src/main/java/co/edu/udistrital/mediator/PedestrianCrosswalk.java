package co.edu.udistrital.mediator;

/**
 * Participante concreto que representa el Paso Peatonal semaforizado dentro
 * de la interseccion multimodal.
 */
public class PedestrianCrosswalk extends TrafficParticipant {

    /**
     * Crea el participante del paso peatonal.
     *
     * @param participantId identificador del participante
     */
    public PedestrianCrosswalk(String participantId) {
        super(participantId, "Paso Peatonal");
    }
}