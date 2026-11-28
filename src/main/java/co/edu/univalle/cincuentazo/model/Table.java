package co.edu.univalle.cincuentazo.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Representa la mesa con la carta inicial, las cartas jugadas y la suma acumulada. */
public class Table {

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

    /** @return copia de las cartas boca arriba, incluida la inicial */
    public List<Card> getPlayedCards() {
        return List.copyOf(playedCards);
    }

    /** @return suma actual de la mesa */
    public int getSum() {
        return sum;
    }
}
