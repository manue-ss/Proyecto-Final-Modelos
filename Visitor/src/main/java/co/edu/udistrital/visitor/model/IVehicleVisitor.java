package co.edu.udistrital.visitor.model;

/**
 * Interfaz Visitor del patrón GoF que declara una operación de visita
 * diferenciada para cada elemento concreto de la jerarquía de vehículos.
 */
public interface IVehicleVisitor {

    /**
     * Ejecuta la operación especializada sobre un bus.
     *
     * @param bus instancia concreta de {@link Bus}
     * @return comprobante tipado de la operación
     */
    ServiceReceipt visit(Bus bus);

    /**
     * Ejecuta la operación especializada sobre un automóvil Uber.
     *
     * @param uber instancia concreta de {@link Uber}
     * @return comprobante tipado de la operación
     */
    ServiceReceipt visit(Uber uber);

    /**
     * Ejecuta la operación especializada sobre una motocicleta.
     *
     * @param motorcycle instancia concreta de {@link Motorcycle}
     * @return comprobante tipado de la operación
     */
    ServiceReceipt visit(Motorcycle motorcycle);
}
