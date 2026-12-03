package co.edu.udistrital.abstractfactory.model.qr;

import co.edu.udistrital.abstractfactory.model.base.AbstractTourniquet;
import co.edu.udistrital.abstractfactory.model.domain.TransitAccountRepository;

/**
 * Torniquete con lector óptico QR para validación de pases móviles.
 */
public class QrTourniquet extends AbstractTourniquet {

    /**
     * Construye un torniquete QR asociado al repositorio y tarifa indicados.
     *
     * @param repository repositorio compartido de cuentas QR
     * @param qrFare     tarifa configurada para acceso QR
     */
    public QrTourniquet(TransitAccountRepository repository, double qrFare) {
        super(repository, qrFare, "Torniquete QR");
    }
}
