package co.edu.udistrital.state;

/**
 * Contexto del patron State que representa una maquina expendedora de tarjetas
 * en estacion y delega las operaciones a su {@link MachineState} actual.
 */
public class CardVendingMachine {

    private final MachineState operationalState;
    private final MachineState outOfCardsState;
    private final MachineState maintenanceState;

    private MachineState currentState;
    private int stock;

    /**
     * Crea una maquina expendedora con el stock inicial indicado.
     *
     * @param initialStock cantidad inicial de tarjetas (no negativa)
     * @throws IllegalArgumentException si {@code initialStock < 0}
     */
    public CardVendingMachine(int initialStock) {
        if (initialStock < 0) {
            throw new IllegalArgumentException("El stock inicial no puede ser negativo.");
        }
        this.operationalState = new OperationalState();
        this.outOfCardsState = new OutOfCardsState();
        this.maintenanceState = new MaintenanceState();
        this.stock = initialStock;
        this.currentState = (initialStock > 0) ? operationalState : outOfCardsState;
    }

    /**
     * Delega la compra de tarjeta al estado actual.
     *
     * @return resultado crudo delimitado por {@link MachineState#FIELD_DELIMITER}
     */
    public String buyCard() {
        return currentState.buyCard(this);
    }

    /**
     * Delega la reposicion de tarjetas al estado actual.
     *
     * @param amount cantidad a reponer (mayor que cero)
     * @return resultado crudo delimitado por {@link MachineState#FIELD_DELIMITER}
     */
    public String refillCards(int amount) {
        return currentState.refillCards(this, amount);
    }

    /**
     * Alterna el estado de mantenimiento a traves del estado actual.
     *
     * @return resultado crudo delimitado por {@link MachineState#FIELD_DELIMITER}
     */
    public String toggleMaintenance() {
        return currentState.toggleMaintenance(this);
    }

    /**
     * Descuenta una tarjeta del stock disponible.
     *
     * @return stock restante despues de descontar
     * @throws IllegalStateException si no hay tarjetas disponibles
     */
    int decrementStock() {
        if (stock <= 0) {
            throw new IllegalStateException("No hay tarjetas disponibles para descontar.");
        }
        stock--;
        return stock;
    }

    /**
     * Suma tarjetas al stock disponible.
     *
     * @param amount cantidad positiva a sumar
     * @return stock actualizado
     */
    int addStock(int amount) {
        stock += amount;
        return stock;
    }

    /**
     * Actualiza el estado operativo actual de la maquina.
     *
     * @param nextState nuevo estado (no nulo)
     * @throws IllegalArgumentException si {@code nextState} es nulo
     */
    void setState(MachineState nextState) {
        if (nextState == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo.");
        }
        this.currentState = nextState;
    }

    /**
     * Obtiene el estado operativo actual.
     *
     * @return instancia de {@link MachineState}
     */
    public MachineState getCurrentState() {
        return currentState;
    }

    /**
     * Obtiene el nombre del estado operativo actual.
     *
     * @return nombre del estado
     */
    public String getCurrentStateName() {
        return currentState.getStateName();
    }

    /**
     * Obtiene la cantidad actual de tarjetas en stock.
     *
     * @return stock actual
     */
    public int getStock() {
        return stock;
    }

    /**
     * Obtiene la instancia del estado {@code OPERATIVA}.
     *
     * @return estado operativo
     */
    MachineState getOperationalState() {
        return operationalState;
    }

    /**
     * Obtiene la instancia del estado {@code SIN_TARJETAS}.
     *
     * @return estado sin tarjetas
     */
    MachineState getOutOfCardsState() {
        return outOfCardsState;
    }

    /**
     * Obtiene la instancia del estado {@code EN_MANTENIMIENTO}.
     *
     * @return estado en mantenimiento
     */
    MachineState getMaintenanceState() {
        return maintenanceState;
    }
}