package co.edu.udistrital.facade;

/**
 * Fachada del patron Facade que coordina en orden estricto los cuatro
 * subsistemas de despacho en terminal ({@link PlatformControl},
 * {@link FleetInspection}, {@link DispatchLog} y {@link ShiftSettlement}) y
 * expone operaciones de alto nivel para despachar servicios y cerrar turno.
 */
public class TerminalDispatchFacade {

    /**
     * Delimitador de campos utilizado en los reportes crudos generados por la
     * fachada.
     */
    public static final String FIELD_DELIMITER = "|";

    private final PlatformControl platformControl;
    private final FleetInspection fleetInspection;
    private final DispatchLog dispatchLog;
    private final ShiftSettlement shiftSettlement;

    /**
     * Construye la fachada instanciando los cuatro subsistemas internos por
     * defecto.
     */
    public TerminalDispatchFacade() {
        this(
                new PlatformControl(10),
                new FleetInspection(),
                new DispatchLog(),
                new ShiftSettlement()
        );
    }

    /**
     * Construye la fachada inyectando explicitamente cada subsistema interno
     * (util para pruebas unitarias y configuraciones personalizadas).
     *
     * @param platformControl controlador de disponibilidad de andenes
     * @param fleetInspection validador de inspeccion preoperacional
     * @param dispatchLog     bitacora de salidas
     * @param shiftSettlement consolidador del turno
     * @throws IllegalArgumentException si alguno de los subsistemas es nulo
     */
    public TerminalDispatchFacade(
            PlatformControl platformControl,
            FleetInspection fleetInspection,
            DispatchLog dispatchLog,
            ShiftSettlement shiftSettlement
    ) {
        if (platformControl == null || fleetInspection == null
                || dispatchLog == null || shiftSettlement == null) {
            throw new IllegalArgumentException("Todos los subsistemas de la fachada son obligatorios.");
        }
        this.platformControl = platformControl;
        this.fleetInspection = fleetInspection;
        this.dispatchLog = dispatchLog;
        this.shiftSettlement = shiftSettlement;
    }

    /**
     * Habilita una unidad en el subsistema de inspeccion preoperacional.
     *
     * @param unitId identificador o placa de la unidad
     * @throws IllegalArgumentException si {@code unitId} es nulo o esta en blanco
     */
    public void approveUnitForService(String unitId) {
        fleetInspection.approveUnit(unitId);
    }

    /**
     * Despacha un servicio ejecutando en orden estricto:
     * 1) validacion de turno abierto y parametros,
     * 2) verificacion/reserva de anden en {@link PlatformControl},
     * 3) validacion de inspeccion preoperacional en {@link FleetInspection},
     * 4) registro de salida en {@link DispatchLog},
     * 5) actualizacion del conteo en {@link ShiftSettlement}.
     *
     * @param serviceCode codigo del servicio a despachar (no vacio)
     * @param unitId      identificador de la unidad a despachar (no vacio)
     * @return comprobante crudo delimitado por {@link #FIELD_DELIMITER}
     * @throws IllegalArgumentException si {@code serviceCode} o {@code unitId} es nulo o vacio
     * @throws IllegalStateException    si el turno esta cerrado, no hay anden o la unidad no esta aprobada
     */
    public String dispatchService(String serviceCode, String unitId) {
        if (shiftSettlement.isShiftClosed()) {
            throw new IllegalStateException("No se puede despachar el servicio porque el turno ya esta cerrado.");
        }
        if (serviceCode == null || serviceCode.isBlank()) {
            throw new IllegalArgumentException("El codigo de servicio no puede ser nulo o vacio.");
        }
        if (unitId == null || unitId.isBlank()) {
            throw new IllegalArgumentException("El identificador de unidad no puede ser nulo o vacio.");
        }

        String normalizedService = serviceCode.trim().toUpperCase();
        String normalizedUnit = unitId.trim().toUpperCase();

        // 1. Verificar disponibilidad y reservar anden
        String platform = platformControl.reservePlatformForDispatch(normalizedService);

        // 2. Validar inspeccion preoperacional de la unidad
        if (!fleetInspection.verifyPreTripInspection(normalizedUnit)) {
            platformControl.releasePlatform();
            throw new IllegalStateException(
                    "La unidad " + normalizedUnit + " no aprobo la inspeccion preoperacional."
            );
        }

        // 3. Registrar salida en bitacora
        dispatchLog.recordDeparture(normalizedService, normalizedUnit, platform);

        // 4. Consolidar conteo del turno
        shiftSettlement.registerDispatchedService();

        return "Estado: DESPACHADO"
                + FIELD_DELIMITER + "Servicio: " + normalizedService
                + FIELD_DELIMITER + "Unidad: " + normalizedUnit
                + FIELD_DELIMITER + "Anden: " + platform
                + FIELD_DELIMITER + "Total Turno: " + shiftSettlement.getDispatchedCount();
    }

    /**
     * Cierra el turno actual y devuelve el consolidado crudo delimitado por
     * {@link #FIELD_DELIMITER}.
     *
     * @return resumen crudo del cierre de turno
     */
    public String closeShift() {
        String settlementRaw = shiftSettlement.consolidateShift();
        return settlementRaw
                + FIELD_DELIMITER + "Registros Bitacora: " + dispatchLog.getTotalDispatches()
                + FIELD_DELIMITER + "Andenes Disponibles: " + platformControl.getAvailablePlatforms();
    }

    /**
     * Obtiene el controlador de andenes asociado.
     *
     * @return instancia de {@link PlatformControl}
     */
    public PlatformControl getPlatformControl() {
        return platformControl;
    }

    /**
     * Obtiene el subsistema de inspeccion preoperacional asociado.
     *
     * @return instancia de {@link FleetInspection}
     */
    public FleetInspection getFleetInspection() {
        return fleetInspection;
    }

    /**
     * Obtiene la bitacora de despachos asociada.
     *
     * @return instancia de {@link DispatchLog}
     */
    public DispatchLog getDispatchLog() {
        return dispatchLog;
    }

    /**
     * Obtiene el consolidador de turno asociado.
     *
     * @return instancia de {@link ShiftSettlement}
     */
    public ShiftSettlement getShiftSettlement() {
        return shiftSettlement;
    }
}