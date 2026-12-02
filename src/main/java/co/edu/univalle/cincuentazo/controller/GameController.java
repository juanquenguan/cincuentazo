package co.edu.univalle.cincuentazo.controller;

import co.edu.univalle.cincuentazo.exception.InvalidPlayException;
import co.edu.univalle.cincuentazo.model.Card;
import co.edu.univalle.cincuentazo.model.Game;
import co.edu.univalle.cincuentazo.model.MachinePlayer;
import co.edu.univalle.cincuentazo.model.Player;
import co.edu.univalle.cincuentazo.model.Table;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;

/** Muestra la partida y atiende las jugadas del humano y de las máquinas. */
public class GameController {

    private static final String CARD_BACK = "•";
    private Game game;
    private MachineTurnTask machineTask;

    @FXML
    private VBox players;

    @FXML
    private Label tableCard;

    @FXML
    private Label tableSum;

    @FXML
    private Label deckCount;

    @FXML
    private Label turnLabel;

    @FXML
    private Label resultLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private Label lastMove;

    @FXML
    private Button drawButton;

    @FXML
    private HBox aceOptions;

    @FXML
    private ComboBox<Integer> aceValue;

    @FXML
    private Button backButton;

    @FXML
    private Label errorLabel;

    /** Configura los dos valores que puede elegir el humano para un As. */
    @FXML
    private void initialize() {
        aceValue.getItems().setAll(1, 10);
        aceValue.setValue(1);
    }

    /** Actualiza las cartas disponibles cuando cambia el valor elegido para el As. */
    @FXML
    private void selectAceValue() {
        if (game != null) {
            updateView();
        }
    }

    /**
     * Vincula el modelo con la mesa y las manos visibles.
     *
     * @param game partida que se acaba de iniciar
     */
    public void setGame(Game game) {
        cancelMachineTurn();
        this.game = game;
        updateView();
        startMachineTurn();
    }

    /** Actualiza la mesa, las manos y los controles según el turno actual. */
    private void updateView() {
        tableCard.setText(game.getTable().getTopCard().getLabel());
        tableSum.setText(Integer.toString(game.getTable().getSum()));
        deckCount.setText(game.getDeck().size() + " cartas");
        lastMove.setManaged(!lastMove.getText().isEmpty());
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        if (game.isGameOver()) {
            showGameOver();
        } else {
            resultLabel.setVisible(false);
            resultLabel.setManaged(false);
            updateTurnControls();
        }

        players.getChildren().clear();
        for (Player player : game.getPlayers()) {
            boolean faceUp = player == game.getHumanPlayer();
            players.getChildren().add(createPlayerView(player, faceUp));
        }
    }

    /** Detiene los turnos de máquina y declara al ganador de la partida. */
    private void showGameOver() {
        cancelMachineTurn();
        Player winner = game.getWinner();
        boolean humanWon = winner == game.getHumanPlayer();

        turnLabel.setText("Fin del juego");
        statusLabel.setText("Solo queda un jugador en juego.");
        resultLabel.setText(humanWon ? "¡Ganaste!" : "¡Ganó " + winner.getName() + "!");
        resultLabel.setVisible(true);
        resultLabel.setManaged(true);
        drawButton.setDisable(true);
        aceOptions.setVisible(false);
        aceOptions.setManaged(false);
    }

    /** Actualiza los controles y mensajes durante un turno normal. */
    private void updateTurnControls() {
        Player currentPlayer = game.getCurrentPlayer();
        boolean humanTurn = currentPlayer == game.getHumanPlayer();
        drawButton.setDisable(!humanTurn || !game.isWaitingToDraw());
        boolean hasAce = false;
        for (Card card : game.getHumanPlayer().getHand()) {
            if (card.isAce()) {
                hasAce = true;
                break;
            }
        }
        boolean showAceOptions = humanTurn && !game.isWaitingToDraw() && hasAce;
        aceOptions.setVisible(showAceOptions);
        aceOptions.setManaged(showAceOptions);

        if (humanTurn) {
            turnLabel.setText("Tu turno");
        } else {
            turnLabel.setText("Turno de " + currentPlayer.getName());
        }

        if (game.isWaitingToDraw()) {
            if (humanTurn) {
                statusLabel.setText("Toma una carta del mazo para terminar tu turno.");
            } else {
                statusLabel.setText(currentPlayer.getName() + " está esperando para tomar una carta.");
            }
        } else if (!game.hasPlayableCard()) {
            statusLabel.setText("No hay cartas que se puedan jugar en este turno.");
        } else if (humanTurn) {
            statusLabel.setText("Elige una carta. La suma de la mesa no puede superar " + Table.MAX_SUM + ".");
        } else {
            statusLabel.setText(currentPlayer.getName() + " está eligiendo una carta.");
        }
    }

    /**
     * Crea la fila del jugador y sus cartas, con botones para la mano humana.
     *
     * @param player jugador a mostrar
     * @param faceUp true para mostrar las cartas boca arriba
     * @return nodo con el nombre y la mano del jugador
     */
    private VBox createPlayerView(Player player, boolean faceUp) {
        VBox container = new VBox(6);
        String state = " (" + player.getHandSize() + " cartas)";
        if (player.isEliminated()) {
            state = " (eliminado)";
        }
        container.getChildren().add(new Label(player.getName() + state));

        HBox hand = new HBox(8);
        hand.getStyleClass().add("player-hand");
        for (Card card : player.getHand()) {
            if (faceUp) {
                Button cardButton = new Button(card.getLabel());
                cardButton.getStyleClass().add("card-face");
                cardButton.setDisable(!game.canPlayCard(player, card, getHumanCardValue(card)));
                cardButton.setOnAction(event -> playHumanCard(card));
                hand.getChildren().add(cardButton);
            } else {
                Label label = new Label(CARD_BACK);
                label.getStyleClass().add("card-back");
                label.setTooltip(new Tooltip("Carta boca abajo"));
                hand.getChildren().add(label);
            }
        }
        container.getChildren().add(hand);
        return container;
    }

    /**
     * Devuelve el valor elegido por el humano para la carta.
     *
     * @param card carta seleccionada
     * @return valor del As seleccionado en la lista o el valor base de otra carta
     */
    private int getHumanCardValue(Card card) {
        if (card.isAce()) {
            return aceValue.getValue();
        }
        return card.getValue();
    }

    /**
     * Juega la carta elegida por el humano con su valor correspondiente.
     *
     * @param card carta seleccionada
     */
    private void playHumanCard(Card card) {
        int value = getHumanCardValue(card);
        try {
            game.playCard(game.getHumanPlayer(), card, value);
            lastMove.setText("Jugaste " + card.getLabel() + " con valor " + value + ".");
            updateView();
        } catch (InvalidPlayException exception) {
            showError(exception.getMessage());
        }
    }

    /** Toma una carta para el humano y continúa con el siguiente turno. */
    @FXML
    private void drawCard() {
        try {
            game.drawCard(game.getHumanPlayer());
            lastMove.setText("Tomaste una carta del mazo.");
            updateView();
            startMachineTurn();
        } catch (IllegalStateException exception) {
            showError(exception.getMessage());
        }
    }

    /** Programa un hilo para jugar o un segundo hilo para tomar una carta. */
    private void startMachineTurn() {
        if (game.getCurrentPlayer() == game.getHumanPlayer() || machineTask != null) {
            return;
        }
        if (game.isGameOver() || game.getCurrentPlayer().isEliminated()) {
            return;
        }
        if (!game.isWaitingToDraw() && !game.hasPlayableCard()) {
            return;
        }

        boolean drawing = game.isWaitingToDraw();
        MachineTurnTask task = new MachineTurnTask();
        machineTask = task;
        task.setOnSucceeded(event -> {
            if (machineTask == task) {
                machineTask = null;
                if (drawing) {
                    drawMachineCard();
                } else {
                    playMachineCard();
                }
            }
        });
        task.setOnFailed(event -> {
            if (machineTask == task) {
                machineTask = null;
                showError("No se pudo completar el turno de la máquina.");
            }
        });

        String threadName = "machine-play";
        if (drawing) {
            threadName = "machine-draw";
        }
        Thread thread = new Thread(task, threadName);
        thread.setDaemon(true);
        thread.start();
    }

    /** Ejecuta la jugada de la máquina y actualiza la pantalla en el hilo de JavaFX. */
    private void playMachineCard() {
        MachinePlayer machine = (MachinePlayer) game.getCurrentPlayer();
        Card card = machine.chooseCard(game.getTable());
        if (card == null) {
            updateView();
            return;
        }

        int value = machine.chooseValue(card, game.getTable());
        try {
            game.playCard(machine, card, value);
            lastMove.setText(machine.getName() + " jugó " + card.getLabel() + " con valor " + value + ".");
            updateView();
            startMachineTurn();
        } catch (InvalidPlayException exception) {
            updateView();
            showError(exception.getMessage());
        }
    }

    /** Toma la carta de una máquina y programa al siguiente jugador. */
    private void drawMachineCard() {
        Player machine = game.getCurrentPlayer();
        try {
            game.drawCard(machine);
            lastMove.setText(machine.getName() + " tomó una carta del mazo.");
            updateView();
            startMachineTurn();
        } catch (IllegalStateException exception) {
            showError(exception.getMessage());
        }
    }

    /** Cancela la espera pendiente para impedir jugadas después de salir de la partida. */
    private void cancelMachineTurn() {
        if (machineTask != null) {
            machineTask.cancel();
            machineTask = null;
        }
    }

    /**
     * Muestra un error en la pantalla de juego.
     *
     * @param message mensaje que verá el usuario
     */
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    /** Abre la pantalla inicial para seleccionar una nueva partida. */
    @FXML
    private void backToStart() {
        FXMLLoader loader = new FXMLLoader(GameController.class.getResource(
                "/co/edu/univalle/cincuentazo/fxml/start-view.fxml"));
        try {
            Parent startView = loader.load();
            cancelMachineTurn();
            Scene scene = backButton.getScene();
            scene.setRoot(startView);
        } catch (IOException exception) {
            showError("No se pudo abrir el inicio. Intenta volver de nuevo.");
        }
    }
}
