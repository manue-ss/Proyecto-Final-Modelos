package co.edu.udistrital.adapter;

/**
 * API externa de un operador alimentador para validación de códigos QR. Posee
 * una firma y un código de estado propios que son incompatibles con
 * {@link FareCollector}.
 */
public class ExternalQrTransitApi {

    private String lastQrPayload;
    private int lastCentsCharged;
    private String lastRouteCode;

    /**
     * Procesa un pago mediante código QR expresando el importe en centavos y el
     * código de ruta alimentadora.
     *
     * @param qrPayload   cadena o token del código QR escaneado
     * @param amountCents valor del pasaje en centavos (mayor que cero)
     * @param routeCode   código de la ruta alimentadora
     * @return código de estado de la API externa (por ejemplo, {@code "QR_200_OK"})
     * @throws IllegalArgumentException si el QR o la ruta están vacíos o el monto en
     *                                  centavos es menor o igual a cero
     */
    public String authorizeQrPayment(String qrPayload, int amountCents, String routeCode) {
        if (qrPayload == null || qrPayload.isBlank()) {
            throw new IllegalArgumentException("El código QR no puede ser nulo o vacío.");
        }
        if (amountCents <= 0) {
            throw new IllegalArgumentException("El monto en centavos debe ser mayor que cero.");
        }
        if (routeCode == null || routeCode.isBlank()) {
            throw new IllegalArgumentException("El código de ruta no puede ser nulo o vacío.");
        }
        this.lastQrPayload = qrPayload.trim();
        this.lastCentsCharged = amountCents;
        this.lastRouteCode = routeCode.trim();
        return "QR_200_OK";
    }

    /**
     * Obtiene el último token QR procesado.
     *
     * @return último código QR o {@code null} si aún no se ha procesado ninguno
     */
    public String getLastQrPayload() {
        return lastQrPayload;
    }

    /**
     * Obtiene el último monto cobrado expresado en centavos.
     *
     * @return último monto en centavos
     */
    public int getLastCentsCharged() {
        return lastCentsCharged;
    }

    /**
     * Obtiene el último código de ruta utilizado.
     *
     * @return último código de ruta o {@code null} si aún no se ha procesado ninguno
     */
    public String getLastRouteCode() {
        return lastRouteCode;
    }
}