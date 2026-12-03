package co.edu.udistrital.factorymethod;

/**
 * Creador concreto del patrón Factory Method encargado de instanciar
 * {@link StudentPass}.
 */
public class StudentPassIssuer extends PassIssuer {

    /**
     * {@inheritDoc}
     */
    @Override
    protected MobilityPass createPass(String holderDocument, double initialBalance) {
        return new StudentPass(holderDocument, initialBalance);
    }
}