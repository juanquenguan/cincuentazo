package co.edu.univalle.cincuentazo.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas de la baraja, el reparto y la extracción de cartas. */
class DeckTest {

    @Test
    void newDeckHasFiftyTwoDifferentCards() {
        Deck deck = new Deck(new Random(7));
        Set<Card> allCards = new HashSet<>();

        for (int index = 0; index < 52; index++) {
            allCards.add(deck.draw());
        }

        assertEquals(52, allCards.size());
        assertTrue(deck.isEmpty());
    }

    @Test
    void dealRemovesCardsFromDeckAndReturnsThem() {
        Deck deck = new Deck(new Random(7));

        List<Card> hand = deck.deal(4);

        assertEquals(4, hand.size());
        assertEquals(4, new HashSet<>(hand).size());
        assertEquals(48, deck.size());
        assertFalse(hand.isEmpty());
    }

    @Test
    void drawingFromEmptyDeckFails() {
        Deck deck = new Deck(new Random(7));
        deck.deal(52);

        assertThrows(IllegalStateException.class, deck::draw);
    }

    @Test
    void negativeDealIsRejected() {
        Deck deck = new Deck(new Random(7));

        assertThrows(IllegalArgumentException.class, () -> deck.deal(-1));
    }

    @Test
    void returnedCardsStayBelowTheCardsAlreadyInTheDeck() {
        Deck deck = new Deck(new Random(7));
        Deck reference = new Deck(new Random(7));
        List<Card> returnedCards = deck.deal(50);
        reference.deal(50);

        deck.addCardsToBottom(returnedCards);

        assertEquals(52, deck.size());
        Set<Card> allCards = new HashSet<>();
        for (int index = 0; index < 2; index++) {
            Card card = deck.draw();
            assertEquals(reference.draw(), card);
            allCards.add(card);
        }
        allCards.addAll(deck.deal(50));
        assertEquals(52, allCards.size());
    }

    @Test
    void nullReturnedCardsDoNotModifyTheDeck() {
        Deck deck = new Deck(new Random(7));
        List<Card> invalidCards = new ArrayList<>();
        invalidCards.add(new Card(Card.Suit.HEARTS, Card.Rank.ACE));
        invalidCards.add(null);

        assertThrows(NullPointerException.class, () -> deck.addCardsToBottom(null));
        assertThrows(NullPointerException.class, () -> deck.addCardsToBottom(invalidCards));
        assertEquals(52, deck.size());
    }
}
