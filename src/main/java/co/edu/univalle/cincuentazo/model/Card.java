package co.edu.univalle.cincuentazo.model;

import java.util.Objects;

/** Representa una carta de póker con palo, rango y valor para la suma de la mesa. */
public class Card {

    /** Palos de la baraja francesa. */
    public enum Suit {
        SPADES("♠"),
        HEARTS("♥"),
        DIAMONDS("♦"),
        CLUBS("♣");

        private final String symbol;

        Suit(String symbol) {
            this.symbol = symbol;
        }

        /** @return símbolo del palo */
        public String getSymbol() {
            return symbol;
        }
    }

    /** Rangos de la baraja y valor base que aportan a la mesa (el As vale 1). */
    public enum Rank {
        ACE("A", 1),
        TWO("2", 2),
        THREE("3", 3),
        FOUR("4", 4),
        FIVE("5", 5),
        SIX("6", 6),
        SEVEN("7", 7),
        EIGHT("8", 8),
        NINE("9", 0),
        TEN("10", 10),
        JACK("J", -10),
        QUEEN("Q", -10),
        KING("K", -10);

        private final String label;
        private final int baseValue;

        Rank(String label, int baseValue) {
            this.label = label;
            this.baseValue = baseValue;
        }

        /** @return texto que identifica el rango en la carta */
        public String getLabel() {
            return label;
        }

        /** @return valor base del rango: 2-8 y 10 suman, 9 vale 0 y J/Q/K restan 10 */
        public int getBaseValue() {
            return baseValue;
        }
    }

    private final Suit suit;
    private final Rank rank;

    /**
     * Crea una carta con palo y rango.
     *
     * @param suit palo de la carta
     * @param rank rango de la carta
     */
    public Card(Suit suit, Rank rank) {
        this.suit = Objects.requireNonNull(suit, "El palo de la carta no puede ser nulo.");
        this.rank = Objects.requireNonNull(rank, "El rango de la carta no puede ser nulo.");
    }

    /** @return palo de la carta */
    public Suit getSuit() {
        return suit;
    }

    /** @return rango de la carta */
    public Rank getRank() {
        return rank;
    }

    /** @return valor que aporta la carta a la mesa; un As vale 1 por defecto */
    public int getValue() {
        return rank.getBaseValue();
    }

    /**
     * Devuelve el valor alternativo del As (10). Para las demás cartas es igual a
     * {@link #getValue()}.
     *
     * @return 10 si es As, o el valor normal en caso contrario
     */
    public int getAlternativeValue() {
        return isAce() ? 10 : getValue();
    }

    /** @return true si la carta es un As */
    public boolean isAce() {
        return rank == Rank.ACE;
    }

    /** @return etiqueta corta de la carta, por ejemplo "A♠" o "10♦" */
    public String getLabel() {
        return rank.getLabel() + suit.getSymbol();
    }

    @Override
    public String toString() {
        return getLabel();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Card card)) {
            return false;
        }
        return suit == card.suit && rank == card.rank;
    }

    @Override
    public int hashCode() {
        return Objects.hash(suit, rank);
    }
}
