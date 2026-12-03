package co.edu.udistrital.factorymethod;

/**
 * Creador abstracto del patrón Factory Method que define el flujo de emisión
 * de pases y delega la instanciación concreta en {@link #createPass(String, double)}.
 */
public abstract class PassIssuer {

    /**
     * Emite un pase de movilidad invocando el método fábrica concreto.
     *
     * @param holderDocument documento de identidad del pasajero
     * @param initialBalance saldo inicial asignado al pase
     * @return instancia concreta de {@link MobilityPass} creada
     * @throws IllegalArgumentException si los datos del pase no cumplen las validaciones
     */
    public final MobilityPass issuePass(String holderDocument, double initialBalance) {
        return createPass(holderDocument, initialBalance);
    }

    /**
     * Método fábrica implementado por cada subclase para instanciar el tipo
     * concreto de {@link MobilityPass}.
     *
     * @param holderDocument documento de identidad del pasajero
     * @param initialBalance saldo inicial asignado al pase
     * @return nueva instancia de {@link MobilityPass}
     */
    protected abstract MobilityPass createPass(String holderDocument, double initialBalance);
}