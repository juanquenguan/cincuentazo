package co.edu.univalle.cincuentazo.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/** Representa la baraja francesa de 52 cartas, la baraja y reparte cartas. */
public class Deck {

    private final List<Card> cards = new ArrayList<>();
    private final Random random;

    /** Crea una baraja completa y la baraja al azar. */
    public Deck() {
        this(new Random());
    }

    /**
     * Crea una baraja completa y la baraja con un generador dado.
     *
     * @param random generador de azar, útil para repetir partidas en las pruebas
     */
    public Deck(Random random) {
        this.random = Objects.requireNonNull(random, "El generador de azar no puede ser nulo.");
        for (Card.Suit suit : Card.Suit.values()) {
            for (Card.Rank rank : Card.Rank.values()) {
                cards.add(new Card(suit, rank));
            }
        }
        shuffle();
    }

    /** Mezcla las cartas que quedan en el mazo. */
    public void shuffle() {
        Collections.shuffle(cards, random);
    }

    /**
     * Devuelve cartas al fondo del mazo.
     *
     * @param returnedCards cartas que se incorporan al mazo
     * @throws NullPointerException si la lista o alguna carta es nula
     */
    public void addCardsToBottom(List<Card> returnedCards) {
        List<Card> cardsToAdd = List.copyOf(returnedCards);
        cards.addAll(0, cardsToAdd);
    }

    /**
     * Toma la carta superior del mazo.
     *
     * @return la carta tomada
     * @throws IllegalStateException si el mazo está vacío
     */
    public Card draw() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("No quedan cartas en el mazo.");
        }
        return cards.remove(cards.size() - 1);
    }

    /**
     * Reparte varias cartas desde el mazo.
     *
     * @param amount cantidad de cartas a repartir
     * @return lista con las cartas repartidas
     * @throws IllegalArgumentException si la cantidad es negativa o supera las cartas disponibles
     */
    public List<Card> deal(int amount) {
        if (amount < 0 || amount > cards.size()) {
            throw new IllegalArgumentException("No hay cartas suficientes para repartir " + amount + ".");
        }
        List<Card> hand = new ArrayList<>(amount);
        for (int index = 0; index < amount; index++) {
            hand.add(draw());
        }
        return hand;
    }

    /** @return cantidad de cartas que aún quedan en el mazo */
    public int size() {
        return cards.size();
    }

    /** @return true si el mazo está vacío */
    public boolean isEmpty() {
        return cards.isEmpty();
    }
}
