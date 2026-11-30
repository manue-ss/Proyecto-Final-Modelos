package co.edu.udistrital.abstractfactory.model.qr;

import co.edu.udistrital.abstractfactory.model.IDisplay;
import co.edu.udistrital.abstractfactory.model.ITopUpMachine;
import co.edu.udistrital.abstractfactory.model.ITourniquet;
import co.edu.udistrital.abstractfactory.model.MechanismFactory;
import co.edu.udistrital.abstractfactory.model.domain.StationConfig;
import co.edu.udistrital.abstractfactory.model.domain.TransitAccountRepository;

/**
 * Fábrica concreta que produce dispositivos compatibles para estaciones
 * QR/Móvil.
 */
public class QrStationFactory implements MechanismFactory {

    private final TransitAccountRepository repository;
    private final StationConfig config;

    /**
     * Crea una fábrica QR con un repositorio nuevo y la configuración por
     * defecto.
     */
    public QrStationFactory() {
        this(new TransitAccountRepository(), StationConfig.loadDefault());
    }

    /**
     * Crea una fábrica QR con repositorio y configuración inyectados.
     *
     * @param repository repositorio de cuentas compartido por los dispositivos
     *                   QR
     * @param config     instantánea de tarifas de la estación
     *
     * @throws IllegalArgumentException si {@code repository} o {@code config}
     *                                  son nulos
     */
    public QrStationFactory(TransitAccountRepository repository,
            StationConfig config) {
        if (repository == null) {
            throw new IllegalArgumentException(
                    "El repositorio de cuentas no puede ser nulo.");
        }
        if (config == null) {
            throw new IllegalArgumentException(
                    "La configuración de estación no puede ser nula.");
        }
        
        this.repository = repository;
        this.config = config;
    }

    @Override
    public ITourniquet createTourniquet() {
        return new QrTourniquet(repository, config.qrFare());
    }

    @Override
    public IDisplay createDisplay() {
        return new QrDisplay();
    }

    @Override
    public ITopUpMachine createTopUpMachine() {
        return new QrTopUpMachine(repository);
    }
}
