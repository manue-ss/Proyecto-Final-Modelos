package co.edu.udistrital.state;

/**
 * Estado en mantenimiento de la maquina expendedora: bloquea ventas y
 * reposiciones estandar hasta que la maquina sea reactivada.
 */
public class MaintenanceState implements MachineState {

    /**
     * {@inheritDoc}
     */
    @Override
    public String buyCard(CardVendingMachine machine) {
        return "Operacion: VENTA_BLOQUEADA"
                + FIELD_DELIMITER + "Motivo: EN_MANTENIMIENTO"
                + FIELD_DELIMITER + "Stock Actual: " + machine.getStock()
                + FIELD_DELIMITER + "Estado Actual: " + getStateName();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String refillCards(CardVendingMachine machine, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("La cantidad a reponer debe ser mayor que cero.");
        }
        return "Operacion: REPOSICION_BLOQUEADA"
                + FIELD_DELIMITER + "Motivo: EN_MANTENIMIENTO"
                + FIELD_DELIMITER + "Stock Actual: " + machine.getStock()
                + FIELD_DELIMITER + "Estado Actual: " + getStateName();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toggleMaintenance(CardVendingMachine machine) {
        MachineState nextState = machine.getStock() > 0
                ? machine.getOperationalState()
                : machine.getOutOfCardsState();
        machine.setState(nextState);
        return "Operacion: SALIDA_MANTENIMIENTO"
                + FIELD_DELIMITER + "Stock Actual: " + machine.getStock()
                + FIELD_DELIMITER + "Estado Actual: " + machine.getCurrentStateName();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getStateName() {
        return "EN_MANTENIMIENTO";
    }
}