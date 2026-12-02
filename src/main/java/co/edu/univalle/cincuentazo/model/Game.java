package co.edu.univalle.cincuentazo.model;

import co.edu.univalle.cincuentazo.exception.InvalidPlayException;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Prepara la partida y controla las jugadas y el turno actual. */
public class Game {

    /** Cantidad de cartas que recibe cada jugador al iniciar. */
    public static final int INITIAL_HAND_SIZE = 4;

    private final int machinePlayerCount;
    private final Deck deck;
    private final Table table;
    private final HumanPlayer humanPlayer;
    private final List<Player> players = new ArrayList<>();
    private int currentPlayerIndex;
    private boolean waitingToDraw;

    /**
     * Crea una partida con la cantidad de oponentes seleccionada, reparte cuatro
     * cartas a cada jugador y coloca una carta inicial en la mesa.
     *
     * @param machinePlayerCount cantidad de jugadores máquina, entre 1 y 3
     * @throws IllegalArgumentException si la cantidad está fuera del rango permitido
     */
    public Game(int machinePlayerCount) {
        this(machinePlayerCount, new Random());
    }

    /**
     * Crea una partida con un generador de azar determinado, para las pruebas.
     *
     * @param machinePlayerCount cantidad de jugadores máquina, entre 1 y 3
     * @param random generador de azar
     * @throws IllegalArgumentException si la cantidad está fuera del rango permitido
     */
    Game(int machinePlayerCount, Random random) {
        if (machinePlayerCount < 1 || machinePlayerCount > 3) {
            throw new IllegalArgumentException("La cantidad de jugadores máquina debe estar entre 1 y 3.");
        }

        this.machinePlayerCount = machinePlayerCount;
        this.deck = new Deck(random);
        this.humanPlayer = new HumanPlayer();
        this.players.add(humanPlayer);
        for (int index = 1; index <= machinePlayerCount; index++) {
            players.add(new MachinePlayer(index));
        }

        for (Player player : players) {
            player.addCards(deck.deal(INITIAL_HAND_SIZE));
        }
        this.table = new Table(deck.draw());
    }

    /**
     * Devuelve la cantidad de oponentes de la partida.
     *
     * @return cantidad de jugadores máquina
     */
    public int getMachinePlayerCount() {
        return machinePlayerCount;
    }

    /** @return jugador que tiene el turno actual */
    public Player getCurrentPlayer() {
        return players.get(currentPlayerIndex);
    }

    /** @return true si el jugador ya jugó y debe tomar una carta */
    public boolean isWaitingToDraw() {
        return waitingToDraw;
    }

    /**
     * Comprueba si una carta de la mano puede jugarse en el turno actual.
     *
     * @param player jugador que intenta jugar
     * @param card carta elegida
     * @param value valor elegido para la carta
     * @return true si la jugada está permitida
     */
    public boolean canPlayCard(Player player, Card card, int value) {
        return !isGameOver() && player == getCurrentPlayer() && !player.isEliminated()
                && !waitingToDraw && card != null && player.getHand().contains(card)
                && table.canPlay(card, value);
    }

    /**
     * Juega una carta del jugador actual y deja pendiente el robo del mazo.
     *
     * @param player jugador que realiza la jugada
     * @param card carta elegida de su mano
     * @param value valor elegido para la carta
     * @throws InvalidPlayException si el turno o la carta no permiten la jugada
     */
    public void playCard(Player player, Card card, int value) throws InvalidPlayException {
        if (!canPlayCard(player, card, value)) {
            throw new InvalidPlayException("No puedes jugar esa carta con ese valor en este momento.");
        }
        table.playCard(card, value);
        player.removeCard(card);
        waitingToDraw = true;
    }

    /** @return true si el jugador actual tiene alguna carta que puede jugar */
    public boolean hasPlayableCard() {
        if (isGameOver()) {
            return false;
        }
        Player currentPlayer = getCurrentPlayer();
        if (currentPlayer.isEliminated()) {
            return false;
        }
        for (Card card : currentPlayer.getHand()) {
            if (table.canPlay(card, card.getValue())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Repone la carta jugada y termina el turno del jugador actual.
     *
     * @param player jugador que debe tomar una carta
     * @throws IllegalStateException si no corresponde robar o no hay cartas disponibles
     */
    public void drawCard(Player player) {
        if (isGameOver()) {
            throw new IllegalStateException("La partida ya terminó.");
        }
        if (player != getCurrentPlayer() || !waitingToDraw) {
            throw new IllegalStateException("Debes jugar una carta en tu turno antes de tomar otra.");
        }
        if (player.isEliminated()) {
            throw new IllegalStateException("Un jugador eliminado no puede tomar cartas.");
        }

        refillDeckIfEmpty();
        Card card = deck.draw();
        player.addCard(card);
        refillDeckIfEmpty();
        advanceTurn();
    }

    /**
     * Pasa el turno al siguiente jugador activo y elimina a quienes no tengan
     * cartas jugables. Si solo queda un jugador, no se avanza el turno.
     */
    private void advanceTurn() {
        waitingToDraw = false;
        if (isGameOver()) {
            return;
        }
        currentPlayerIndex = nextActivePlayerIndex(currentPlayerIndex);
        eliminateCurrentPlayerIfNeeded();
    }

    /**
     * Busca el siguiente jugador que siga en la partida.
     *
     * @param from índice desde el cual empezar a buscar
     * @return índice del siguiente jugador activo
     */
    private int nextActivePlayerIndex(int from) {
        int index = from;
        do {
            index = (index + 1) % players.size();
        } while (players.get(index).isEliminated());
        return index;
    }

    /**
     * Elimina al jugador actual si no puede jugar y repite el proceso mientras
     * el siguiente jugador también quede sin cartas jugables.
     */
    private void eliminateCurrentPlayerIfNeeded() {
        while (getActivePlayerCount() > 1) {
            Player currentPlayer = players.get(currentPlayerIndex);
            if (currentPlayer.isEliminated()) {
                currentPlayerIndex = nextActivePlayerIndex(currentPlayerIndex);
                continue;
            }
            if (hasPlayableCard()) {
                return;
            }

            currentPlayer.eliminate();
            deck.addCardsToBottom(currentPlayer.clearHand());
            currentPlayerIndex = nextActivePlayerIndex(currentPlayerIndex);
        }
    }

    /** @return cantidad de jugadores que siguen en la partida */
    public int getActivePlayerCount() {
        int activePlayers = 0;
        for (Player player : players) {
            if (!player.isEliminated()) {
                activePlayers++;
            }
        }
        return activePlayers;
    }

    /** @return true si la partida terminó porque solo queda un jugador activo */
    public boolean isGameOver() {
        return getActivePlayerCount() <= 1;
    }

    /**
     * Devuelve al jugador que ganó la partida.
     *
     * @return único jugador activo, o null si la partida continúa
     */
    public Player getWinner() {
        if (!isGameOver()) {
            return null;
        }
        for (Player player : players) {
            if (!player.isEliminated()) {
                return player;
            }
        }
        return null;
    }

    /** Baraja las cartas anteriores de la mesa cuando el mazo se agota. */
    private void refillDeckIfEmpty() {
        if (deck.isEmpty()) {
            List<Card> previousCards = table.takePreviousCards();
            deck.addCardsToBottom(previousCards);
            deck.shuffle();
        }
    }

    /** @return jugador humano de la partida */
    public HumanPlayer getHumanPlayer() {
        return humanPlayer;
    }

    /** @return jugadores en orden: humano, máquina 1, máquina 2, ... */
    public List<Player> getPlayers() {
        return List.copyOf(players);
    }

    /** @return mazo con las cartas sobrantes boca abajo */
    public Deck getDeck() {
        return deck;
    }

    /** @return mesa con sus cartas y la suma actual */
    public Table getTable() {
        return table;
    }
}
