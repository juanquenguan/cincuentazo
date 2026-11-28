package co.edu.univalle.cincuentazo.controller;

import co.edu.univalle.cincuentazo.model.Game;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

import java.io.IOException;

/** Conecta la selección de oponentes con el inicio de una partida. */
public class StartController {

    @FXML
    private ComboBox<Integer> machineCount;

    @FXML
    private Button startButton;

    @FXML
    private Label errorLabel;

    /** Configura las cantidades permitidas y deshabilita el botón de inicio. */
    @FXML
    private void initialize() {
        machineCount.getItems().setAll(1, 2, 3);
        startButton.setDisable(true);
    }

    /** Se ejecuta cuando el usuario cambia la cantidad de máquinas en la lista. */
    @FXML
    private void selectMachineCount() {
        boolean noSelection = machineCount.getValue() == null;
        startButton.setDisable(noSelection);
    }

    /** Crea la partida seleccionada y abre su pantalla de participantes. */
    @FXML
    private void startGame() {
        Integer selectedCount = machineCount.getValue();
        if (selectedCount == null) {
            return;
        }

        Game game = new Game(selectedCount);
        FXMLLoader loader = new FXMLLoader(StartController.class.getResource(
                "/co/edu/univalle/cincuentazo/fxml/game-view.fxml"));
        try {
            Parent gameView = loader.load();

            GameController controller = loader.getController();
            controller.setGame(game);

            Scene scene = startButton.getScene();
            scene.setRoot(gameView);
        } catch (IOException exception) {
            errorLabel.setText("No se pudo abrir la partida. Intenta iniciar de nuevo.");
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
        }
    }
}
