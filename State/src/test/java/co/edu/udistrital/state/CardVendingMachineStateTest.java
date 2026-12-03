package co.edu.udistrital.state;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias JUnit 5 para verificar descuento de stock en estado
 * operativo, transicion automatica a sin tarjetas al llegar a cero, bloqueo en
 * mantenimiento, retorno a operativa al reponer y error con reposicion menor o
 * igual a cero.
 */
public class CardVendingMachineStateTest {

    /**
     * Verifica que vender en {@code OPERATIVA} descuente stock y pase
     * automaticamente a {@code SIN_TARJETAS} al llegar a cero.
     */
    @Test
    public void testBuyCardDecrementsStockAndTransitionsToOutOfCardsAtZero() {
        CardVendingMachine machine = new CardVendingMachine(2);
        assertEquals("OPERATIVA", machine.getCurrentStateName());

        String firstBuy = machine.buyCard();
        assertEquals(1, machine.getStock());
        assertEquals("OPERATIVA", machine.getCurrentStateName());
        assertTrue(firstBuy.contains("VENTA_EXITOSA"));
        assertFalse(firstBuy.contains(System.lineSeparator()));

        machine.buyCard();
        assertEquals(0, machine.getStock());
        assertEquals("SIN_TARJETAS", machine.getCurrentStateName());

        String rejectedBuy = machine.buyCard();
        assertTrue(rejectedBuy.contains("VENTA_RECHAZADA"));
        assertEquals(0, machine.getStock());
    }

    /**
     * Verifica que {@code EN_MANTENIMIENTO} bloquee venta y reposicion y que
     * al reactivar y reponer vuelva a {@code OPERATIVA}.
     */
    @Test
    public void testMaintenanceBlocksOperationsAndRefillRestoresOperationalState() {
        CardVendingMachine machine = new CardVendingMachine(0);
        assertEquals("SIN_TARJETAS", machine.getCurrentStateName());

        machine.toggleMaintenance();
        assertEquals("EN_MANTENIMIENTO", machine.getCurrentStateName());

        String blockedBuy = machine.buyCard();
        String blockedRefill = machine.refillCards(5);
        assertTrue(blockedBuy.contains("VENTA_BLOQUEADA"));
        assertTrue(blockedRefill.contains("REPOSICION_BLOQUEADA"));
        assertEquals(0, machine.getStock());

        machine.toggleMaintenance();
        assertEquals("SIN_TARJETAS", machine.getCurrentStateName());

        String refillResult = machine.refillCards(5);
        assertEquals("OPERATIVA", machine.getCurrentStateName());
        assertEquals(5, machine.getStock());
        assertTrue(refillResult.contains("OPERATIVA"));
    }

    /**
     * Verifica que reponer con cantidad menor o igual a cero lance
     * {@link IllegalArgumentException}.
     */
    @Test
    public void testRefillWithZeroOrNegativeAmountThrowsIllegalArgumentException() {
        CardVendingMachine machine = new CardVendingMachine(3);
        assertThrows(IllegalArgumentException.class, () -> machine.refillCards(0));
        assertThrows(IllegalArgumentException.class, () -> machine.refillCards(-2));
        assertEquals(3, machine.getStock());
    }
}