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
        super("Presente su código QR móvil frente al lector", "QR VÁLIDO — PASE ADELANTE", "QR INVÁLIDO — ACCESO DENEGADO");
    }
}
