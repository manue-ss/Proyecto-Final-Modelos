package co.edu.udistrital.io.view;

/**
 *
 * @author Manuel Salazar
 * @version 1
 */
public class IOFactory {

    public IIn consoleIn() {
        return new ConsoleIn();
    }

    public IOut consoleOut() {
        return new ConsoleOut();
    }

}
