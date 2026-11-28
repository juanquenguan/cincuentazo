package co.edu.univalle.cincuentazo.controller;

import co.edu.univalle.cincuentazo.model.Game;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.io.IOException;

/** Muestra la partida iniciada y permite regresar a la selección de oponentes. */
public class GameController {

    @FXML
    private VBox players;

    @FXML
    private Button backButton;

    @FXML
    private Label errorLabel;

    /**
     * Vincula el modelo con la lista de participantes visible.
     *
     * @param game partida que se acaba de iniciar
     */
    public void setGame(Game game) {
        players.getChildren().clear();
        players.getChildren().add(new Label("Tú"));

        int machinePlayerCount = game.getMachinePlayerCount();
        for (int index = 1; index <= machinePlayerCount; index++) {
            players.getChildren().add(new Label("Máquina " + index));
        }
    }

    /** Abre la pantalla inicial para seleccionar una nueva partida. */
    @FXML
    private void backToStart() {
        FXMLLoader loader = new FXMLLoader(GameController.class.getResource(
                "/co/edu/univalle/cincuentazo/fxml/start-view.fxml"));
        try {
            Parent startView = loader.load();
            Scene scene = backButton.getScene();
            scene.setRoot(startView);
        } catch (IOException exception) {
            errorLabel.setText("No se pudo abrir el inicio. Intenta volver de nuevo.");
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
        }
    }
}
