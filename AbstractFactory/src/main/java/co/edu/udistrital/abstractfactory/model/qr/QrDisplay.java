package co.edu.udistrital.abstractfactory.model.qr;

import co.edu.udistrital.abstractfactory.model.base.AbstractDisplay;

/**
 * Pantalla de validación digital para estaciones con tecnología QR/Móvil.
 */
public class QrDisplay extends AbstractDisplay {

    /**
     * Construye una pantalla digital para estaciones QR.
     */
    public QrDisplay() {
        super("Pantalla Digital QR", "QR VÁLIDO", "QR INVÁLIDO");
    }
}
