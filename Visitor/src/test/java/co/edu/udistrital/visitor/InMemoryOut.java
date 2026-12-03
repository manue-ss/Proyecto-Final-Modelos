package co.edu.udistrital.visitor;

import co.edu.udistrital.io.view.IOut;

import java.util.ArrayList;
import java.util.List;

/**
 * Doble de salida en memoria para capturar mensajes estándar y de error sin
 * escribir en consola.
 */
final class InMemoryOut implements IOut {

    private final List<String> lines = new ArrayList<>();
    private final List<String> errors = new ArrayList<>();
    private final StringBuilder partialLine = new StringBuilder();

    @Override
    public void show(String message) {
        partialLine.append(message);
    }

    @Override
    public void showLine(String message) {
        if (!partialLine.isEmpty()) {
            lines.add(partialLine.toString() + message);
            partialLine.setLength(0);
        } else {
            lines.add(message);
        }
    }

    @Override
    public void showError(String errorMessage) {
        errors.add(errorMessage);
    }

    List<String> getLines() {
        return List.copyOf(lines);
    }

    List<String> getErrors() {
        return List.copyOf(errors);
    }

    String joinedLines() {
        return String.join("\n", lines);
    }
}
