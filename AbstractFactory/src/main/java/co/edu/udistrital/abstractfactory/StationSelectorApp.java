package co.edu.udistrital.abstractfactory;

import co.edu.udistrital.abstractfactory.controller.Client;
import co.edu.udistrital.abstractfactory.model.MechanismFactory;
import co.edu.udistrital.abstractfactory.view.JavaFxOut;
import co.edu.udistrital.abstractfactory.view.MessageScreenController;
import co.edu.udistrital.abstractfactory.view.StationSelectorController;
import co.edu.udistrital.abstractfactory.view.TopUpMachineController;
import co.edu.udistrital.abstractfactory.view.TourniquetController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Punto de entrada JavaFX que carga las vistas FXML y ensambla sus
 * controladores con {@link Client}.
 */
public class StationSelectorApp extends Application {

    private final List<Stage> activeStationStages = new ArrayList<>();

    /**
     * Crea la instancia de la aplicación JavaFX.
     */
    public StationSelectorApp() {
    }

    /**
     * Inicia la ventana del selector de estación cargada desde
     * {@code station-selector.fxml}.
     *
     * @param primaryStage ventana principal de JavaFX
     */
    @Override
    public void start(Stage primaryStage) {
        StationSelectorController controller
                = new StationSelectorController(this::openStationViews);
        Parent root = loadFxml("station-selector.fxml", controller);

        primaryStage.setTitle("Selector de Estación");
        primaryStage.setScene(new Scene(root));
        primaryStage.setX(80);
        primaryStage.setY(80);
        primaryStage.setOnCloseRequest(e -> closeActiveViews());
        primaryStage.show();
    }

    private void openStationViews(String stationType, MechanismFactory factory) {
        closeActiveViews();

        MessageScreenController messageController
                = new MessageScreenController(stationType);
        JavaFxOut fxOut = new JavaFxOut(messageController);
        Client client = new Client(factory, fxOut);

        Stage messageStage = createStage(
                "Pantalla de Mensajes - " + stationType,
                "message-screen.fxml",
                messageController,
                430, 80);

        Stage topUpStage = createStage(
                "Máquina de Recarga - " + stationType,
                "top-up-machine.fxml",
                new TopUpMachineController(stationType, client),
                80, 290);

        Stage tourniquetStage = createStage(
                "Torniquete - " + stationType,
                "tourniquet.fxml",
                new TourniquetController(stationType, client),
                440, 390);

        activeStationStages.add(messageStage);
        activeStationStages.add(topUpStage);
        activeStationStages.add(tourniquetStage);

        messageStage.show();
        topUpStage.show();
        tourniquetStage.show();
    }

    private Stage createStage(String title, String fxmlFile,
            Object controller, double x, double y) {

        Parent root = loadFxml(fxmlFile, controller);
        Stage stage = new Stage();

        stage.setTitle(title);
        stage.setScene(new Scene(root));
        stage.setX(x);
        stage.setY(y);
        return stage;
    }

    private Parent loadFxml(String fxmlFile, Object controller) {
        String resourcePath = "/co/edu/udistrital/abstractfactory/view/" 
                + fxmlFile;
        URL resource = getClass().getResource(resourcePath);
        
        if (resource == null) {
            throw new IllegalStateException("No se encontró el archivo FXML: " 
                    + resourcePath);
        }
        
        FXMLLoader loader = new FXMLLoader(resource);
        loader.setControllerFactory(type -> controller);
        try {
            return loader.load();
        }
        catch (IOException ex) {
            throw new IllegalStateException("Error al cargar el archivo FXML: " + fxmlFile, ex);
        }
    }

    private void closeActiveViews() {
        for (Stage stage : activeStationStages) {
            stage.close();
        }
        activeStationStages.clear();
    }

    /**
     * Punto de entrada principal para lanzar la interfaz gráfica JavaFX.
     *
     * @param args argumentos de línea de comandos
     */
    public static void main(String[] args) {
        launch(args);
    }
}
