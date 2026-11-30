package co.edu.udistrital.singleton.view;

import co.edu.udistrital.singleton.model.ClockSnapshot;

/**
 * Contrato de presentación para mostrar el estado del reloj operativo,
 * confirmaciones de acciones, historial de eventos y errores al usuario.
 */
public interface IClockView {

    /**
     * Muestra la hora oficial y el estado de jornada reflejados en los subsistemas consumidores.
     *
     * @param snapshot instantánea actual del reloj operativo
     * @param activeConsumer nombre del subsistema consumidor que realizó la consulta
     */
    void showStatus(ClockSnapshot snapshot, String activeConsumer);

    /**
     * Confirma que el reloj oficial avanzó la cantidad de minutos indicada.
     *
     * @param consumerName subsistema que ejecutó el avance
     * @param minutes minutos avanzados
     * @param snapshot instantánea actualizada del reloj
     */
    void showMinutesAdvanced(String consumerName, int minutes, ClockSnapshot snapshot);

    /**
     * Confirma la apertura de la jornada operativa.
     *
     * @param consumerName subsistema que ejecutó la apertura
     * @param snapshot instantánea actualizada del reloj
     */
    void showShiftOpened(String consumerName, ClockSnapshot snapshot);

    /**
     * Confirma el cierre de la jornada operativa.
     *
     * @param consumerName subsistema que ejecutó el cierre
     * @param snapshot instantánea actualizada del reloj
     */
    void showShiftClosed(String consumerName, ClockSnapshot snapshot);

    /**
     * Confirma el registro de un evento operativo con marca de tiempo.
     *
     * @param consumerName subsistema que originó el evento
     * @param description descripción del evento registrado
     * @param snapshot instantánea actualizada del reloj
     */
    void showEventRecorded(String consumerName, String description, ClockSnapshot snapshot);

    /**
     * Muestra el historial completo de eventos registrados con su marca de tiempo.
     *
     * @param snapshot instantánea actual del reloj con la lista de eventos
     */
    void showEventHistory(ClockSnapshot snapshot);

    /**
     * Muestra un mensaje de error controlado al usuario.
     *
     * @param errorMessage descripción del error ocurrido
     */
    void showError(String errorMessage);
}
