package co.edu.udistrital.abstractfactory.view;

import co.edu.udistrital.abstractfactory.model.MechanismFactory;
import co.edu.udistrital.abstractfactory.model.nfc.NfcStationFactory;
import co.edu.udistrital.abstractfactory.model.qr.QrStationFactory;
import javafx.fxml.FXML;

import java.util.function.BiConsumer;

/**
 * Controlador FXML para la pantalla inicial de selección de estación.
 */
public class StationSelectorController {

    private final BiConsumer<String, MechanismFactory> onStationSelected;

    /**
     * Construye el controlador con la acción a ejecutar cuando el usuario elige
     * una tecnología.
     *
     * @param onStationSelected callback que recibe el nombre de la estación y
     *                          su fábrica asociada
     *
     * @throws IllegalArgumentException si {@code onStationSelected} es nulo
     */
    public StationSelectorController(BiConsumer<String, MechanismFactory> onStationSelected) {
        if (onStationSelected == null) {
            throw new IllegalArgumentException(
                    "El manejador de selección de estación no puede ser nulo.");
        }
        this.onStationSelected = onStationSelected;
    }

    @FXML
    private void handleSelectNfc() {
        onStationSelected.accept("NFC", new NfcStationFactory());
    }

    @FXML
    private void handleSelectQr() {
        onStationSelected.accept("QR", new QrStationFactory());
    }
}
