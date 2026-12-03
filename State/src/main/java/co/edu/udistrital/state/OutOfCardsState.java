package co.edu.udistrital.state;

/**
 * Estado sin tarjetas de la maquina expendedora: rechaza ventas mientras el
 * stock sea cero y retorna a operativa al reponer una cantidad valida.
 */
public class OutOfCardsState implements MachineState {

    /**
     * {@inheritDoc}
     */
    @Override
    public String buyCard(CardVendingMachine machine) {
        return "Operacion: VENTA_RECHAZADA"
                + FIELD_DELIMITER + "Motivo: SIN_TARJETAS"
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
        int newStock = machine.addStock(amount);
        machine.setState(machine.getOperationalState());
        return "Operacion: REPOSICION_Y_REACTIVACION"
                + FIELD_DELIMITER + "Stock Actual: " + newStock
                + FIELD_DELIMITER + "Estado Actual: " + machine.getCurrentStateName();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toggleMaintenance(CardVendingMachine machine) {
        machine.setState(machine.getMaintenanceState());
        return "Operacion: ENTRADA_MANTENIMIENTO"
                + FIELD_DELIMITER + "Stock Actual: " + machine.getStock()
                + FIELD_DELIMITER + "Estado Actual: " + machine.getCurrentStateName();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getStateName() {
        return "SIN_TARJETAS";
    }
}