package co.edu.univalle.cincuentazo.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Representa una partida: reparte manos, prepara la mesa y administra el mazo. */
public class Game {

    /** Cantidad de cartas que recibe cada jugador al iniciar. */
    public static final int INITIAL_HAND_SIZE = 4;

    private final int machinePlayerCount;
    private final Deck deck;
    private final Table table;
    private final HumanPlayer humanPlayer;
    private final List<Player> players = new ArrayList<>();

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

    /** @return mesa con la carta inicial boca arriba */
    public Table getTable() {
        return table;
    }
}
