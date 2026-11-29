// Archivo: Main.java | Paquete: co.edu.udistrital.visitor
package co.edu.udistrital.visitor;

/**
 * Punto de entrada interno de verificación (package-private) que comprueba
 * la activación de la fachada pública ClientVisitor y sus trazas de control por consola.
 */
class Main {

    public static void main(String[] args) {
        ClientVisitor facade = new ClientVisitor();

        facade.createBus("BUS101", 60.0, 20.0, 2);
        facade.createUber("UBR202", 12.0, 4.0, 2);
        facade.createMotorcycle("MOT303", 4.0, 1.5, 1);

        facade.executeGasStation("BUS101");
        facade.executeWorkshop("BUS101");
        facade.executeGasStationOnAll();
        facade.executeWorkshopOnAll();
    }
}
