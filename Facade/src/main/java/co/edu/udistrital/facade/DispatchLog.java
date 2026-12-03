package co.edu.udistrital.facade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Subsistema interno encargado de registrar en bitacora cada salida de
 * servicio despachada desde la terminal.
 */
public class DispatchLog {

    private final List<String> entries = new ArrayList<>();

    /**
     * Registra una salida en la bitacora del turno.
     *
     * @param serviceCode codigo del servicio despachado
     * @param unitId      identificador de la unidad asignada
     * @param platformId  anden utilizado para el despacho
     * @return entrada registrada en la bitacora
     */
    public String recordDeparture(String serviceCode, String unitId, String platformId) {
        String entry = serviceCode.trim() + "@" + unitId.trim() + "@" + platformId.trim();
        entries.add(entry);
        return entry;
    }

    /**
     * Obtiene una vista inmodificable de las salidas registradas.
     *
     * @return lista inmodificable de registros de bitacora
     */
    public List<String> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    /**
     * Obtiene el total de despachos asentados en la bitacora.
     *
     * @return cantidad de salidas registradas
     */
    public int getTotalDispatches() {
        return entries.size();
    }
}