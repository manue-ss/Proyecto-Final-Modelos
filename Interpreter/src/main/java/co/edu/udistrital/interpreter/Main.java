// Archivo: Main.java | Paquete: co.edu.udistrital.interpreter
package co.edu.udistrital.interpreter;

/**
 * Punto de entrada interno de verificación (package-private) que comprueba
 * la activación de la fachada pública ClientInterpreter y sus trazas de control por consola.
 */
class Main {

    public static void main(String[] args) {
        ClientInterpreter facade = new ClientInterpreter();

        facade.getActivePolicy();
        facade.createTravelContext("TULLAVE-101", "Portal Norte", "ZONA_NORTE", "HORA_VALLE", "DIA_FESTIVO");
        facade.createTravelContext("TULLAVE-102", "Restrepo", "ZONA_SUR", "HORA_PICO", "DIA_FESTIVO");

        facade.validateRegisteredTrip("TULLAVE-101");
        facade.validateRegisteredTrip("TULLAVE-102");

        facade.updatePolicy(
                "Corredor Sur-Centro en Hora Valle",
                "(ZONA_SUR OR ZONA_CENTRO) AND HORA_VALLE AND NOT DIA_FESTIVO"
        );
        facade.validateTrip("TULLAVE-201", "Museo Nacional", "ZONA_CENTRO", "HORA_VALLE", "DIA_HABIL");
        facade.interpretCustomRule(
                "HORA_NOCTURNA OR FIN_DE_SEMANA",
                "TULLAVE-301",
                "Banderas",
                "ZONA_OCCIDENTE",
                "HORA_NOCTURNA",
                "DIA_HABIL"
        );
    }
}
