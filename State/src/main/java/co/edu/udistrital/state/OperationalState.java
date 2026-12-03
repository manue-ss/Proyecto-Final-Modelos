package co.edu.udistrital.state;

/**
 * Estado operativo normal de la maquina expendedora: permite vender tarjetas
 * descontando stock, reponer tarjetas y pasar a mantenimiento.
 */
public class OperationalState implements MachineState {

    /**
     * {@inheritDoc}
     */
    @Override
    public String buyCard(CardVendingMachine machine) {
        int remaining = machine.decrementStock();
        if (remaining == 0) {
            machine.setState(machine.getOutOfCardsState());
        }
        return "Operacion: VENTA_EXITOSA"
                + FIELD_DELIMITER + "Stock Restante: " + remaining
                + FIELD_DELIMITER + "Estado Actual: " + machine.getCurrentStateName();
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
        return "Operacion: REPOSICION_EXITOSA"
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
        return "OPERATIVA";
    }
}