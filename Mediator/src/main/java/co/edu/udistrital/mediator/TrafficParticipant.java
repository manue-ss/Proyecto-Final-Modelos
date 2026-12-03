package co.edu.udistrital.mediator;

/**
 * Participante abstracto del patron Mediator que representa un acceso o flujo
 * en la interseccion multimodal sin mantener referencias directas hacia otros
 * participantes.
 */
public abstract class TrafficParticipant {

    private final String participantId;
    private final String accessName;
    private IntersectionMediator mediator;
    private boolean greenLight;

    /**
     * Crea un participante de trafico con su identificador y nombre de acceso.
     *
     * @param participantId identificador unico del participante (no nulo ni vacio)
     * @param accessName    nombre descriptivo del acceso (no nulo ni vacio)
     * @throws IllegalArgumentException si algun parametro es nulo o esta en blanco
     */
    protected TrafficParticipant(String participantId, String accessName) {
        if (participantId == null || participantId.isBlank()) {
            throw new IllegalArgumentException("El identificador del participante no puede ser nulo o vacio.");
        }
        if (accessName == null || accessName.isBlank()) {
            throw new IllegalArgumentException("El nombre del acceso no puede ser nulo o vacio.");
        }
        this.participantId = participantId.trim().toUpperCase();
        this.accessName = accessName.trim();
        this.greenLight = false;
    }

    /**
     * Asocia el mediador encargado de coordinar este participante.
     *
     * @param mediator mediador de la interseccion (no nulo)
     * @throws IllegalArgumentException si {@code mediator} es nulo
     */
    public void setMediator(IntersectionMediator mediator) {
        if (mediator == null) {
            throw new IllegalArgumentException("El mediador no puede ser nulo.");
        }
        this.mediator = mediator;
    }

    /**
     * Obtiene el mediador asociado al participante.
     *
     * @return mediador configurado o {@code null} si aun no fue asignado
     */
    public IntersectionMediator getMediator() {
        return mediator;
    }

    /**
     * Solicita luz verde a traves del mediador registrado.
     *
     * @return estado crudo resultante delimitado por
     *         {@link IntersectionMediator#FIELD_DELIMITER}
     * @throws IllegalStateException si el participante no tiene mediador asignado
     */
    public String requestPass() {
        if (mediator == null) {
            throw new IllegalStateException("El participante '" + participantId + "' no tiene mediador asignado.");
        }
        return mediator.requestGreenPass(participantId);
    }

    /**
     * Establece el estado de senalizacion de este participante (verde o rojo).
     *
     * @param greenLight {@code true} para habilitar paso en verde, {@code false}
     *                   para bloquear en rojo
     */
    public void setGreenLight(boolean greenLight) {
        this.greenLight = greenLight;
    }

    /**
     * Indica si el participante tiene actualmente paso en verde.
     *
     * @return {@code true} si esta en verde, {@code false} si esta en rojo
     */
    public boolean hasGreenLight() {
        return greenLight;
    }

    /**
     * Obtiene el identificador normalizado del participante.
     *
     * @return identificador del participante
     */
    public String getParticipantId() {
        return participantId;
    }

    /**
     * Obtiene el nombre del acceso.
     *
     * @return nombre del acceso
     */
    public String getAccessName() {
        return accessName;
    }

    /**
     * Obtiene el estado actual de la senal como {@code "VERDE"} o {@code "ROJO"}.
     *
     * @return estado textual de la senal
     */
    public String getSignalState() {
        return greenLight ? "VERDE" : "ROJO";
    }
}