package co.edu.udistrital.facade;

/**
 * Subsistema interno encargado de verificar y administrar la disponibilidad de
 * andenes en la terminal de cabecera antes de despachar un servicio.
 */
public class PlatformControl {

    private int availablePlatforms;
    private String lastReservedPlatform;

    /**
     * Crea el controlador de andenes con la cantidad inicial de andenes
     * disponibles.
     *
     * @param availablePlatforms numero de andenes disponibles (mayor o igual a cero)
     * @throws IllegalArgumentException si {@code availablePlatforms < 0}
     */
    public PlatformControl(int availablePlatforms) {
        if (availablePlatforms < 0) {
            throw new IllegalArgumentException("La cantidad de andenes disponibles no puede ser negativa.");
        }
        this.availablePlatforms = availablePlatforms;
    }

    /**
     * Verifica y reserva un anden para la salida del servicio indicado.
     *
     * @param serviceCode codigo del servicio a despachar
     * @return identificador del anden asignado
     * @throws IllegalStateException si no hay andenes disponibles en la terminal
     */
    public String reservePlatformForDispatch(String serviceCode) {
        if (availablePlatforms <= 0) {
            throw new IllegalStateException("No hay andenes disponibles para despachar el servicio: " + serviceCode);
        }
        availablePlatforms--;
        lastReservedPlatform = "ANDEN-" + serviceCode.trim().toUpperCase();
        return lastReservedPlatform;
    }

    /**
     * Libera un anden al completarse una salida o al cerrar el turno.
     */
    public void releasePlatform() {
        availablePlatforms++;
    }

    /**
     * Obtiene la cantidad actual de andenes disponibles.
     *
     * @return andenes disponibles
     */
    public int getAvailablePlatforms() {
        return availablePlatforms;
    }

    /**
     * Obtiene el ultimo anden reservado durante un despacho.
     *
     * @return identificador del ultimo anden o {@code null} si aun no hubo reservas
     */
    public String getLastReservedPlatform() {
        return lastReservedPlatform;
    }
}