package co.edu.udistrital.abstractfactory.model.qr;

import co.edu.udistrital.abstractfactory.model.base.AbstractTopUpMachine;
import co.edu.udistrital.abstractfactory.model.domain.TransitAccountRepository;

/**
 * Terminal de recarga por código para credenciales móviles QR.
 */
public class QrTopUpMachine extends AbstractTopUpMachine {

    /**
     * Construye una terminal de recarga QR conectada al repositorio de cuentas.
     *
     * @param repository repositorio compartido de cuentas QR
     */
    public QrTopUpMachine(TransitAccountRepository repository) {
        super(repository, "Comprobante Digital QR");
    }
}
