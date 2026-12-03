package co.edu.udistrital.abstractfactory.model;

/**
 * Fábrica abstracta que declara la creación de una familia compatible de
 * dispositivos de estación.
 */
public interface MechanismFactory {

    /**
     * Crea un torniquete compatible con la tecnología de la fábrica.
     *
     * @return instancia de {@link ITourniquet}
     */
    ITourniquet createTourniquet();

    /**
     * Crea una pantalla compatible con la tecnología de la fábrica.
     *
     * @return instancia de {@link IDisplay}
     */
    IDisplay createDisplay();

    /**
     * Crea una terminal de recarga compatible con la tecnología de la fábrica.
     *
     * @return instancia de {@link ITopUpMachine}
     */
    ITopUpMachine createTopUpMachine();
}
