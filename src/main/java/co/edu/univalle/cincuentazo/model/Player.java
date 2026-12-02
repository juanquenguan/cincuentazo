package co.edu.univalle.cincuentazo.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Representa a un jugador con su nombre y su mano de cartas. */
public class Player {

    private final String name;
    private final List<Card> hand = new ArrayList<>();
    private boolean eliminated;

    /**
     * Crea un jugador con nombre y mano vacía.
     *
     * @param name nombre que se muestra en la interfaz
     */
    public Player(String name) {
        this.name = Objects.requireNonNull(name, "El nombre del jugador no puede ser nulo.");
    }

    /** @return nombre del jugador */
    public String getName() {
        return name;
    }

    /**
     * Agrega una carta a la mano del jugador.
     *
     * @param card carta recibida
     */
    public void addCard(Card card) {
        hand.add(Objects.requireNonNull(card, "La carta no puede ser nula."));
    }

    /**
     * Agrega varias cartas a la mano del jugador.
     *
     * @param cards cartas recibidas
     */
    public void addCards(List<Card> cards) {
        hand.addAll(Objects.requireNonNull(cards, "La lista de cartas no puede ser nula."));
    }

    /**
     * Retira una carta de la mano.
     *
     * @param card carta que se desea retirar
     * @return true si la carta estaba en la mano y fue retirada
     */
    public boolean removeCard(Card card) {
        return hand.remove(card);
    }

    /** @return copia de las cartas de la mano, en el orden en que fueron recibidas */
    public List<Card> getHand() {
        return List.copyOf(hand);
    }

    /** @return cantidad de cartas en la mano */
    public int getHandSize() {
        return hand.size();
    }

    /**
     * Retira todas las cartas de la mano para devolverlas al mazo.
     *
     * @return copia de las cartas que tenía el jugador
     */
    public List<Card> clearHand() {
        List<Card> cards = List.copyOf(hand);
        hand.clear();
        return cards;
    }

    /** @return true si el jugador ya fue eliminado de la partida */
    public boolean isEliminated() {
        return eliminated;
    }

    /** Marca al jugador como eliminado; solo el modelo debe usar este método. */
    void eliminate() {
        eliminated = true;
    }
}
