package co.edu.udistrital.templatemethod;

/**
 * Subclase concreta del patron Template Method para liquidar el abono
 * {@code ESTUDIANTIL} (aplica 35% de descuento estudiantil sin recargo
 * administrativo adicional).
 */
public class StudentPassSettlement extends PassSettlementTemplate {

    private static final double STUDENT_DISCOUNT_RATE = 0.35;

    /**
     * {@inheritDoc}
     */
    @Override
    protected double calculatePassAdjustment(String holderName, double baseAmount) {
        return baseAmount * (1.0 - STUDENT_DISCOUNT_RATE);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getPassTypeName() {
        return "ESTUDIANTIL";
    }
}