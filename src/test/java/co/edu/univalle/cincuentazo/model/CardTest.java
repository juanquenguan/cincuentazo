package co.edu.univalle.cincuentazo.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas de los valores y la identidad de las cartas. */
class CardTest {

    @Test
    void numberedCardsWorthTheirNumberExceptNine() {
        assertEquals(5, new Card(Card.Suit.HEARTS, Card.Rank.FIVE).getValue());
        assertEquals(8, new Card(Card.Suit.CLUBS, Card.Rank.EIGHT).getValue());
        assertEquals(10, new Card(Card.Suit.SPADES, Card.Rank.TEN).getValue());
        assertEquals(0, new Card(Card.Suit.DIAMONDS, Card.Rank.NINE).getValue());
    }

    @Test
    void faceCardsSubtractTen() {
        for (Card.Rank rank : new Card.Rank[]{Card.Rank.JACK, Card.Rank.QUEEN, Card.Rank.KING}) {
            assertEquals(-10, new Card(Card.Suit.HEARTS, rank).getValue());
        }
    }

    @Test
    void aceIsWorthOneOrTen() {
        Card ace = new Card(Card.Suit.SPADES, Card.Rank.ACE);

        assertTrue(ace.isAce());
        assertEquals(1, ace.getValue());
        assertEquals(10, ace.getAlternativeValue());
        assertFalse(new Card(Card.Suit.SPADES, Card.Rank.TWO).isAce());
    }

    @Test
    void cardsWithSameSuitAndRankAreEqual() {
        Card first = new Card(Card.Suit.DIAMONDS, Card.Rank.SEVEN);
        Card same = new Card(Card.Suit.DIAMONDS, Card.Rank.SEVEN);
        Card other = new Card(Card.Suit.HEARTS, Card.Rank.SEVEN);

        assertEquals(first, same);
        assertFalse(first.equals(other));
    }

    @Test
    void labelShowsRankAndSuit() {
        assertEquals("A♠", new Card(Card.Suit.SPADES, Card.Rank.ACE).getLabel());
        assertEquals("10♦", new Card(Card.Suit.DIAMONDS, Card.Rank.TEN).toString());
    }
}
