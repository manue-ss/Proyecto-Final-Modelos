package co.edu.udistrital.abstractfactory.model.nfc;

import co.edu.udistrital.abstractfactory.model.base.AbstractTourniquet;
import co.edu.udistrital.abstractfactory.model.domain.TransitAccountRepository;

/**
 * Torniquete RFID/NFC para validación de tarjetas inteligentes sin contacto.
 */
public class NfcTourniquet extends AbstractTourniquet {

    /**
     * Construye un torniquete NFC asociado al repositorio y tarifa indicados.
     *
     * @param repository repositorio compartido de cuentas NFC
     * @param nfcFare    tarifa configurada para acceso NFC
     */
    public NfcTourniquet(TransitAccountRepository repository, double nfcFare) {
        super(repository, nfcFare, "Torniquete NFC");
    }
}
