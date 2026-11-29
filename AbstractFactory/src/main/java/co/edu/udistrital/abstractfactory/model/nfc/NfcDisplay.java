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
        super("LED Andén NFC", "PASE ADELANTE", "ACCESO DENEGADO");
    }
}
