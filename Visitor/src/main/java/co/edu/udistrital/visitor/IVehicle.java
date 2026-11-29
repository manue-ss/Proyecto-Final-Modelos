// Archivo: IVehicle.java | Paquete: co.edu.udistrital.visitor
package co.edu.udistrital.visitor;

/**
 * Interfaz Element interna del módulo (package-private) que define el contrato de un vehículo
 * capaz de aceptar operaciones externas mediante doble despacho.
 */
interface IVehicle {

    String accept(IVehicleVisitor visitor);

    void loadFuel(double gallons);

    void replaceWornWheels(int wheelsToReplace);

    String getLicensePlate();

    String getVehicleType();

    String getFuelSpecification();

    double getTankCapacity();

    double getCurrentFuel();

    double getMissingFuel();

    int getTotalWheels();

    int getWornWheels();

    WheelSpec getWheelSpec();

    void setWheelSpec(WheelSpec wheelSpec);

    @Override
    String toString();
}
