package co.edu.udistrital.abstractfactory.model.nfc;

import co.edu.udistrital.abstractfactory.model.base.AbstractTopUpMachine;
import co.edu.udistrital.abstractfactory.model.domain.TransitAccountRepository;

/**
 * Terminal de recarga con lectura física para tarjetas inteligentes NFC.
 */
public class NfcTopUpMachine extends AbstractTopUpMachine {

    /**
     * Construye una terminal de recarga NFC conectada al repositorio de
     * cuentas.
     *
     * @param repository repositorio compartido de cuentas NFC
     */
    public NfcTopUpMachine(TransitAccountRepository repository) {
        super(repository, "Recibo NFC");
    }
}
