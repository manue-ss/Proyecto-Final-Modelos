package co.edu.udistrital.mediator;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Mediador concreto que centraliza la coordinacion de prioridad de paso en la
 * interseccion multimodal, asegurando que solo el participante solicitante
 * quede en {@code VERDE} y los demas accesos queden bloqueados en {@code ROJO}.
 */
public class IntersectionCoordinator implements IntersectionMediator {

    private final Map<String, TrafficParticipant> participants = new LinkedHashMap<>();
    private String activeGreenParticipantId;

    /**
     * {@inheritDoc}
     */
    @Override
    public void registerParticipant(TrafficParticipant participant) {
        if (participant == null) {
            throw new IllegalArgumentException("El participante a registrar no puede ser nulo.");
        }
        String id = participant.getParticipantId();
        participant.setMediator(this);
        participant.setGreenLight(false);
        participants.put(id, participant);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Libera el cruce previo que estuviera en verde, asigna verde al
     * participante solicitado y bloquea en rojo los accesos conflictivos.
     * </p>
     */
    @Override
    public String requestGreenPass(String participantId) {
        if (participantId == null || participantId.isBlank()) {
            throw new IllegalArgumentException("El identificador del participante no puede ser nulo o vacio.");
        }
        String normalizedId = participantId.trim().toUpperCase(Locale.ROOT);
        TrafficParticipant target = participants.get(normalizedId);
        if (target == null) {
            throw new IllegalArgumentException("Participante no registrado en la interseccion: " + normalizedId);
        }

        for (TrafficParticipant current : participants.values()) {
            boolean isTarget = current.getParticipantId().equals(normalizedId);
            current.setGreenLight(isTarget);
        }
        this.activeGreenParticipantId = normalizedId;

        return buildRawStatusString(target);
    }

    /**
     * Obtiene una vista inmodificable de los participantes registrados.
     *
     * @return mapa inmodificable de id a participante
     */
    public Map<String, TrafficParticipant> getParticipants() {
        return Collections.unmodifiableMap(participants);
    }

    /**
     * Obtiene el identificador del participante que tiene actualmente paso en
     * verde.
     *
     * @return identificador en verde o {@code null} si ninguno tiene verde
     */
    public String getActiveGreenParticipantId() {
        return activeGreenParticipantId;
    }

    /**
     * Construye el resumen crudo del estado de la interseccion delimitado por
     * {@link #FIELD_DELIMITER}.
     *
     * @param granted participante que recibio verde
     * @return cadena cruda sin saltos de linea
     */
    private String buildRawStatusString(TrafficParticipant granted) {
        StringBuilder sb = new StringBuilder("Prioridad Concedida: ")
                .append(granted.getParticipantId())
                .append(" (").append(granted.getAccessName()).append(")");
        for (TrafficParticipant p : participants.values()) {
            sb.append(FIELD_DELIMITER)
                    .append(p.getParticipantId())
                    .append(" [").append(p.getAccessName()).append("]: ")
                    .append(p.getSignalState());
        }
        return sb.toString();
    }
}