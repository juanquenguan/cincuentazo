package co.edu.univalle.cincuentazo.view;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/** Crea la ventana principal y muestra la pantalla de inicio. */
public class CincuentazoApp extends Application {

    private static final String TITLE = "Cincuentazo";
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(CincuentazoApp.class.getResource(
                "/co/edu/univalle/cincuentazo/fxml/start-view.fxml"));
        Parent startView = loader.load();
        Scene scene = new Scene(startView, WIDTH, HEIGHT);
        stage.setTitle(TITLE);
        stage.setMinWidth(600);
        stage.setMinHeight(500);
        stage.setScene(scene);
        stage.show();
    }
}
