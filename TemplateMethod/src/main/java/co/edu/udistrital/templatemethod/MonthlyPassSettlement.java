package co.edu.udistrital.templatemethod;

/**
 * Subclase concreta del patron Template Method para liquidar el abono
 * {@code MENSUAL} (aplica 10% de descuento base y recargo administrativo fijo
 * de $1500).
 */
public class MonthlyPassSettlement extends PassSettlementTemplate {

    private static final double DISCOUNT_RATE = 0.10;
    private static final double ADMIN_SURCHARGE = 1500.0;

    /**
     * {@inheritDoc}
     */
    @Override
    protected double calculatePassAdjustment(String holderName, double baseAmount) {
        return baseAmount * (1.0 - DISCOUNT_RATE);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected double applyAdministrativeSurcharge(String holderName, double baseAmount, double adjustedAmount) {
        return adjustedAmount + ADMIN_SURCHARGE;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getPassTypeName() {
        return "MENSUAL";
    }
}