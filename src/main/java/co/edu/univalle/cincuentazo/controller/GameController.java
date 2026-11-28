package co.edu.univalle.cincuentazo.controller;

import co.edu.univalle.cincuentazo.model.Card;
import co.edu.univalle.cincuentazo.model.Game;
import co.edu.univalle.cincuentazo.model.Player;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;

/** Muestra la mesa, el mazo y las manos de la partida iniciada. */
public class GameController {

    private static final String CARD_BACK = "•";

    @FXML
    private VBox players;

    @FXML
    private Label tableCard;

    @FXML
    private Label tableSum;

    @FXML
    private Label deckCount;

    @FXML
    private Button backButton;

    @FXML
    private Label errorLabel;

    /**
     * Vincula el modelo con la mesa y las manos visibles.
     *
     * @param game partida que se acaba de iniciar
     */
    public void setGame(Game game) {
        Card initialCard = game.getTable().getInitialCard();
        tableCard.setText(initialCard.getLabel());
        tableSum.setText("Suma: " + game.getTable().getSum());
        deckCount.setText(game.getDeck().size() + " cartas");

        players.getChildren().clear();
        for (Player player : game.getPlayers()) {
            boolean faceUp = player == game.getHumanPlayer();
            players.getChildren().add(createPlayerView(player, faceUp));
        }
    }

    /**
     * Crea la fila de un jugador con sus cuatro cartas.
     *
     * @param player jugador a mostrar
     * @param faceUp true para mostrar las cartas boca arriba
     * @return nodo con el nombre y la mano del jugador
     */
    private VBox createPlayerView(Player player, boolean faceUp) {
        VBox container = new VBox(6);
        container.getChildren().add(new Label(
                player.getName() + " (" + player.getHandSize() + " cartas)"));

        HBox hand = new HBox(8);
        hand.getStyleClass().add("player-hand");
        for (Card card : player.getHand()) {
            Label label = new Label(faceUp ? card.getLabel() : CARD_BACK);
            label.getStyleClass().add(faceUp ? "card-face" : "card-back");
            if (!faceUp) {
                label.setTooltip(new Tooltip("Carta boca abajo"));
            }
            hand.getChildren().add(label);
        }
        container.getChildren().add(hand);
        return container;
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
