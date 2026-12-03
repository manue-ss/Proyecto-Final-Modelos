package co.edu.udistrital.command;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Invocador del patron Command que ejecuta instancias de {@link TransitCommand}
 * y mantiene una pila de historial LIFO para revertir la ultima accion
 * mediante {@link #undoLast()}.
 */
public class DispatchInvoker {

    private final Deque<TransitCommand> undoHistory = new ArrayDeque<>();

    /**
     * Ejecuta un comando no nulo y lo apila en el historial para poder
     * deshacerlo posteriormente.
     *
     * @param command orden a ejecutar
     * @return resultado crudo de la ejecucion delimitado por
     *         {@link TransitCommand#FIELD_DELIMITER}
     * @throws IllegalArgumentException si {@code command} es nulo
     */
    public String executeCommand(TransitCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("El comando a ejecutar no puede ser nulo.");
        }
        String result = command.execute();
        undoHistory.push(command);
        return result;
    }

    /**
     * Deshace y desapila la ultima orden ejecutada en el historial.
     *
     * @return resultado crudo de la reversion delimitado por
     *         {@link TransitCommand#FIELD_DELIMITER}
     * @throws IllegalStateException si la pila de historial esta vacia
     */
    public String undoLast() {
        if (undoHistory.isEmpty()) {
            throw new IllegalStateException("No hay ordenes en el historial para deshacer.");
        }
        TransitCommand lastCommand = undoHistory.pop();
        return lastCommand.undo();
    }

    /**
     * Indica si existen comandos disponibles en la pila de deshacer.
     *
     * @return {@code true} si hay al menos una orden en el historial
     */
    public boolean canUndo() {
        return !undoHistory.isEmpty();
    }

    /**
     * Obtiene la cantidad de ordenes actualmente almacenadas en el historial.
     *
     * @return tamano de la pila de historial
     */
    public int getHistorySize() {
        return undoHistory.size();
    }
}