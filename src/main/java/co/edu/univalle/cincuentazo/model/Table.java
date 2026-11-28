package co.edu.univalle.cincuentazo.model;

import co.edu.univalle.cincuentazo.exception.InvalidPlayException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Representa la mesa con la carta inicial, las cartas jugadas y la suma acumulada. */
public class Table {

    /** Suma máxima permitida en la mesa. */
    public static final int MAX_SUM = 50;

    private final Card initialCard;
    private final List<Card> playedCards = new ArrayList<>();
    private int sum;

    /**
     * Inicia la mesa con la carta dada boca arriba; su valor inicia la suma.
     *
     * @param initialCard carta inicial elegida del mazo
     */
    public Table(Card initialCard) {
        this.initialCard = Objects.requireNonNull(initialCard, "La carta inicial no puede ser nula.");
        playedCards.add(initialCard);
        this.sum = initialCard.getValue();
    }

    /** @return carta que abrió la partida */
    public Card getInitialCard() {
        return initialCard;
    }

    /** @return última carta colocada boca arriba sobre la mesa */
    public Card getTopCard() {
        return playedCards.get(playedCards.size() - 1);
    }

    /**
     * Comprueba el valor elegido y el límite de la mesa.
     *
     * @param card carta que se desea jugar
     * @param value valor elegido para esa carta
     * @return true si el valor corresponde a la carta y la suma respeta el máximo
     */
    public boolean canPlay(Card card, int value) {
        Objects.requireNonNull(card, "La carta no puede ser nula.");
        boolean validValue = value == card.getValue() || value == card.getAlternativeValue();
        return validValue && sum + value <= MAX_SUM;
    }

    /**
     * Coloca una carta sobre la anterior y actualiza la suma.
     *
     * @param card carta que se juega
     * @param value valor elegido para esa carta
     * @throws InvalidPlayException si el valor es inválido o la suma supera 50
     */
    public void playCard(Card card, int value) throws InvalidPlayException {
        if (!canPlay(card, value)) {
            throw new InvalidPlayException("La carta debe usar un valor válido y la suma no puede superar " + MAX_SUM + ".");
        }
        playedCards.add(card);
        sum += value;
    }

    /** @return copia de las cartas que permanecen en la mesa */
    public List<Card> getPlayedCards() {
        return List.copyOf(playedCards);
    }

    /**
     * Retira las cartas anteriores y conserva la última carta y la suma actual.
     *
     * @return cartas disponibles para volver al mazo
     */
    public List<Card> takePreviousCards() {
        List<Card> previousCards = new ArrayList<>(playedCards);
        previousCards.remove(previousCards.size() - 1);
        Card topCard = getTopCard();
        playedCards.clear();
        playedCards.add(topCard);
        return previousCards;
    }

    /** @return suma actual de la mesa */
    public int getSum() {
        return sum;
    }
}
