package co.edu.udistrital.visitor.view;

import co.edu.udistrital.visitor.model.ServiceReceipt;
import co.edu.udistrital.visitor.model.VehicleSnapshot;
import co.edu.udistrital.visitor.model.WheelSpec;

import java.util.List;

/**
 * Contrato de presentación para mostrar resultados tipados del dominio y
 * errores al usuario.
 */
public interface IVisitorView {

    /**
     * Muestra la confirmación y el estado inicial de un vehículo registrado.
     *
     * @param snapshot instantánea del vehículo creado
     */
    void showVehicleRegistered(VehicleSnapshot snapshot);

    /**
     * Muestra el estado técnico actual de un vehículo consultado.
     *
     * @param snapshot instantánea del vehículo
     */
    void showVehicleState(VehicleSnapshot snapshot);

    /**
     * Muestra el listado completo de vehículos registrados en la flota.
     *
     * @param vehicles lista de instantáneas de la flota
     */
    void showFleet(List<VehicleSnapshot> vehicles);

    /**
     * Muestra el comprobante detallado resultante de aplicar un visitante a un
     * vehículo.
     *
     * @param receipt comprobante de la operación
     */
    void showServiceReceipt(ServiceReceipt receipt);

    /**
     * Muestra los comprobantes resultantes de aplicar un visitante a toda la
     * flota.
     *
     * @param receipts lista de comprobantes generados
     */
    void showBatchReceipts(List<ServiceReceipt> receipts);

    /**
     * Muestra las especificaciones de llantas disponibles en el catálogo para
     * un tipo de vehículo.
     *
     * @param vehicleType tipo de vehículo consultado
     * @param wheels      lista de especificaciones compatibles
     */
    void showWheelCatalog(String vehicleType, List<WheelSpec> wheels);

    /**
     * Muestra la confirmación de una llanta registrada o actualizada en el
     * catálogo.
     *
     * @param wheel especificación de llanta registrada
     */
    void showWheelRegistered(WheelSpec wheel);

    /**
     * Muestra un mensaje de error controlado originado por validación o estado
     * inválido.
     *
     * @param message descripción legible del error
     */
    void showError(String message);
}
