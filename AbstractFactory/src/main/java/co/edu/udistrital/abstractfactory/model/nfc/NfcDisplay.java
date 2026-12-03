package co.edu.udistrital.abstractfactory.model.nfc;

import co.edu.udistrital.abstractfactory.model.base.AbstractDisplay;

/**
 * Pantalla de andén LED de alto tráfico para estaciones con tecnología NFC.
 */
public class NfcDisplay extends AbstractDisplay {

    /**
     * Construye una pantalla LED para estaciones NFC.
     */
    public NfcDisplay() {
        super("Acerque su tarjeta inteligente NFC al lector", "PASE ADELANTE", "ACCESO DENEGADO");
    }
}
