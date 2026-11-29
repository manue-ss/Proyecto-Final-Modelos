// Archivo: IVehicleVisitor.java | Paquete: co.edu.udistrital.visitor
package co.edu.udistrital.visitor;

/**
 * Interfaz Visitor interna del módulo (package-private) que declara la visita
 * para cada tipo concreto de vehículo.
 */
interface IVehicleVisitor {

    String visit(Bus bus);

    String visit(Uber uber);

    String visit(Motorcycle motorcycle);
}
