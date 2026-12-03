package co.edu.udistrital.factorymethod;

/**
 * Creador concreto del patrón Factory Method encargado de instanciar
 * {@link SeniorPass}.
 */
public class SeniorPassIssuer extends PassIssuer {

    /**
     * {@inheritDoc}
     */
    @Override
    protected MobilityPass createPass(String holderDocument, double initialBalance) {
        return new SeniorPass(holderDocument, initialBalance);
    }
}