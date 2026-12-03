package co.edu.udistrital.templatemethod;

/**
 * Subclase concreta del patron Template Method para liquidar el abono
 * {@code CORPORATIVO} (aplica 15% de descuento por convenio y recargo
 * administrativo de emision corporativa de $3000).
 */
public class CorporatePassSettlement extends PassSettlementTemplate {

    private static final double CORPORATE_DISCOUNT_RATE = 0.15;
    private static final double CORPORATE_ADMIN_SURCHARGE = 3000.0;

    /**
     * {@inheritDoc}
     */
    @Override
    protected double calculatePassAdjustment(String holderName, double baseAmount) {
        return baseAmount * (1.0 - CORPORATE_DISCOUNT_RATE);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected double applyAdministrativeSurcharge(String holderName, double baseAmount, double adjustedAmount) {
        return adjustedAmount + CORPORATE_ADMIN_SURCHARGE;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getPassTypeName() {
        return "CORPORATIVO";
    }
}