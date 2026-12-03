package co.edu.udistrital.abstractfactory.model;

/**
 * Contrato para las pantallas informativas de andén o validación.
 */
public interface IDisplay {

    /**
     * Muestra un mensaje informativo general en la pantalla.
     *
     * @param message texto a desplegar
     *
     * @throws IllegalArgumentException si el mensaje es nulo o vacío
     */
    void showMessage(String message);

    /**
     * Muestra el resultado de una validación de acceso.
     *
     * @param granted {@code true} si el ingreso fue aprobado; {@code false} si
     *                fue denegado
     * @param detail  detalle adicional de la operación
     */
    void showValidationResult(boolean granted, String detail);

    /**
     * Retorna el último mensaje renderizado por la pantalla.
     *
     * @return último mensaje mostrado
     */
    String getLastDisplayedMessage();
}
