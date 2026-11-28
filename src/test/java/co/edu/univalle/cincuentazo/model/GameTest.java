package co.edu.univalle.cincuentazo.model;

import co.edu.univalle.cincuentazo.exception.InvalidPlayException;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas de la preparación de la partida y de las jugadas. */
class GameTest {

    @Test
    void everyPlayerReceivesFourCards() {
        Game game = new Game(2, new Random(7));

        assertEquals(3, game.getPlayers().size());
        for (Player player : game.getPlayers()) {
            assertEquals(Game.INITIAL_HAND_SIZE, player.getHandSize());
        }
    }

    @Test
    void tableStartsWithOneCardAndItsValue() {
        Game game = new Game(1, new Random(7));
        Card initialCard = game.getTable().getInitialCard();

        assertNotNull(initialCard);
        assertEquals(1, game.getTable().getPlayedCards().size());
        assertEquals(initialCard, game.getTable().getTopCard());
        assertEquals(initialCard.getValue(), game.getTable().getSum());
        assertTrue(game.getTable().getSum() >= -10 && game.getTable().getSum() <= 10);
    }

    @Test
    void remainingCardsStayInTheDeck() {
        Game game = new Game(3, new Random(7));

        assertEquals(52 - 4 * game.getPlayers().size() - 1, game.getDeck().size());
        assertFalse(game.getDeck().isEmpty());
    }

    @Test
    void allDealtCardsAreDifferent() {
        Game game = new Game(2, new Random(7));
        Set<Card> dealt = new HashSet<>();

        for (Player player : game.getPlayers()) {
            dealt.addAll(player.getHand());
        }
        dealt.add(game.getTable().getInitialCard());

        assertEquals(4 * game.getPlayers().size() + 1, dealt.size());
    }

    @Test
    void machineCountMustBeBetweenOneAndThree() {
        for (int count = 1; count <= 3; count++) {
            assertEquals(count, new Game(count, new Random(7)).getMachinePlayerCount());
        }
        assertThrows(IllegalArgumentException.class, () -> new Game(0));
        assertThrows(IllegalArgumentException.class, () -> new Game(4));
    }

    @Test
    void humanPlayerIsFirstAndMachinesAreNamedInOrder() {
        Game game = new Game(2, new Random(7));
        List<Player> players = game.getPlayers();

        assertEquals("Tú", players.get(0).getName());
        assertEquals("Máquina 1", players.get(1).getName());
        assertEquals("Máquina 2", players.get(2).getName());
        assertEquals(game.getHumanPlayer(), players.get(0));
    }

    @Test
    void playingMovesOneCardToTheTableAndWaitsForTheDraw() throws InvalidPlayException {
        Game game = new Game(2, new Random(7));
        Player human = game.getHumanPlayer();
        Card card = human.getHand().get(0);
        int previousSum = game.getTable().getSum();
        int previousDeckSize = game.getDeck().size();

        game.playCard(human, card, card.getValue());

        assertEquals(3, human.getHandSize());
        assertFalse(human.getHand().contains(card));
        assertEquals(card, game.getTable().getTopCard());
        assertEquals(2, game.getTable().getPlayedCards().size());
        assertEquals(previousSum + card.getValue(), game.getTable().getSum());
        assertEquals(previousDeckSize, game.getDeck().size());
        assertEquals(human, game.getCurrentPlayer());
        assertTrue(game.isWaitingToDraw());
    }

    @Test
    void anotherPlayerCannotPlayDuringTheHumanTurn() {
        Game game = new Game(1, new Random(7));
        Player machine = game.getPlayers().get(1);
        Card card = machine.getHand().get(0);
        Card previousTop = game.getTable().getTopCard();

        assertThrows(InvalidPlayException.class,
                () -> game.playCard(machine, card, card.getValue()));

        assertEquals(4, machine.getHandSize());
        assertEquals(previousTop, game.getTable().getTopCard());
        assertFalse(game.isWaitingToDraw());
    }

    @Test
    void aSecondPlayBeforeDrawingIsRejected() throws InvalidPlayException {
        Game game = new Game(1, new Random(7));
        Player human = game.getHumanPlayer();
        Card first = human.getHand().get(0);
        game.playCard(human, first, first.getValue());
        Card second = human.getHand().get(0);
        int sumAfterFirstPlay = game.getTable().getSum();

        assertThrows(InvalidPlayException.class,
                () -> game.playCard(human, second, second.getValue()));

        assertEquals(3, human.getHandSize());
        assertEquals(first, game.getTable().getTopCard());
        assertEquals(sumAfterFirstPlay, game.getTable().getSum());
    }

    @Test
    void aCardOutsideTheHandIsRejected() {
        Game game = new Game(1, new Random(7));
        Card outsideTheHand = game.getDeck().draw();

        assertThrows(InvalidPlayException.class,
                () -> game.playCard(game.getHumanPlayer(), outsideTheHand, outsideTheHand.getValue()));

        assertEquals(4, game.getHumanPlayer().getHandSize());
        assertEquals(1, game.getTable().getPlayedCards().size());
    }

    @Test
    void exactlyFiftyIsAllowedAndExceedingItKeepsTheTableUnchanged() throws InvalidPlayException {
        Table table = new Table(new Card(Card.Suit.SPADES, Card.Rank.TEN));
        table.playCard(new Card(Card.Suit.HEARTS, Card.Rank.TEN), 10);
        table.playCard(new Card(Card.Suit.DIAMONDS, Card.Rank.TEN), 10);
        table.playCard(new Card(Card.Suit.CLUBS, Card.Rank.TEN), 10);
        table.playCard(new Card(Card.Suit.HEARTS, Card.Rank.EIGHT), 8);
        Card two = new Card(Card.Suit.HEARTS, Card.Rank.TWO);
        table.playCard(two, 2);

        assertEquals(50, table.getSum());
        assertThrows(InvalidPlayException.class,
                () -> table.playCard(new Card(Card.Suit.HEARTS, Card.Rank.ACE), 1));
        assertEquals(50, table.getSum());
        assertEquals(two, table.getTopCard());
        assertEquals(6, table.getPlayedCards().size());
    }

    @Test
    void nineDoesNotChangeTheSumAndFaceCardsCanMakeItNegative() throws InvalidPlayException {
        Table table = new Table(new Card(Card.Suit.SPADES, Card.Rank.NINE));
        table.playCard(new Card(Card.Suit.HEARTS, Card.Rank.NINE), 0);
        assertEquals(0, table.getSum());

        table.playCard(new Card(Card.Suit.HEARTS, Card.Rank.JACK), -10);
        table.playCard(new Card(Card.Suit.HEARTS, Card.Rank.QUEEN), -10);
        table.playCard(new Card(Card.Suit.HEARTS, Card.Rank.KING), -10);
        assertEquals(-30, table.getSum());
    }

    @Test
    void aceAcceptsOneOrTenAndOtherValuesAreRejected() throws InvalidPlayException {
        Table table = new Table(new Card(Card.Suit.SPADES, Card.Rank.NINE));
        Card ace = new Card(Card.Suit.HEARTS, Card.Rank.ACE);
        table.playCard(ace, 1);
        table.playCard(new Card(Card.Suit.CLUBS, Card.Rank.ACE), 10);

        assertEquals(11, table.getSum());
        assertFalse(table.canPlay(ace, 2));
        assertFalse(table.canPlay(new Card(Card.Suit.CLUBS, Card.Rank.TWO), 1));
    }

    @Test
    void machineChoosesAValidCardAndReturnsNullIfNoneExists() throws InvalidPlayException {
        MachinePlayer machine = new MachinePlayer(1);
        Card ten = new Card(Card.Suit.HEARTS, Card.Rank.TEN);
        Card nine = new Card(Card.Suit.HEARTS, Card.Rank.NINE);
        machine.addCard(ten);
        machine.addCard(nine);
        Table table = new Table(new Card(Card.Suit.SPADES, Card.Rank.TEN));
        table.playCard(new Card(Card.Suit.HEARTS, Card.Rank.TEN), 10);
        table.playCard(new Card(Card.Suit.DIAMONDS, Card.Rank.TEN), 10);
        table.playCard(new Card(Card.Suit.CLUBS, Card.Rank.TEN), 10);
        table.playCard(new Card(Card.Suit.CLUBS, Card.Rank.EIGHT), 8);
        table.playCard(new Card(Card.Suit.CLUBS, Card.Rank.TWO), 2);

        assertEquals(nine, machine.chooseCard(table));
        machine.removeCard(nine);
        assertNull(machine.chooseCard(table));
    }

    @Test
    void machineUsesOneForAnAceWhenTenWouldExceedFifty() throws InvalidPlayException {
        Table table = new Table(new Card(Card.Suit.SPADES, Card.Rank.TEN));
        table.playCard(new Card(Card.Suit.HEARTS, Card.Rank.TEN), 10);
        table.playCard(new Card(Card.Suit.DIAMONDS, Card.Rank.TEN), 10);
        table.playCard(new Card(Card.Suit.CLUBS, Card.Rank.TEN), 10);
        table.playCard(new Card(Card.Suit.HEARTS, Card.Rank.FIVE), 5);
        MachinePlayer machine = new MachinePlayer(1);
        Card ace = new Card(Card.Suit.HEARTS, Card.Rank.ACE);
        machine.addCard(ace);

        assertEquals(ace, machine.chooseCard(table));
        assertEquals(1, machine.chooseValue(ace, table));
        assertEquals(10, machine.chooseValue(ace,
                new Table(new Card(Card.Suit.SPADES, Card.Rank.NINE))));
    }

    @Test
    void anInvalidValueOrNullCardDoesNotChangeTheGame() {
        Game game = new Game(1, new Random(7));
        Player human = game.getHumanPlayer();
        Card card = human.getHand().get(0);
        int previousSum = game.getTable().getSum();

        assertThrows(InvalidPlayException.class, () -> game.playCard(human, card, 15));
        assertThrows(InvalidPlayException.class, () -> game.playCard(human, null, 0));

        assertEquals(4, human.getHandSize());
        assertEquals(1, game.getTable().getPlayedCards().size());
        assertEquals(previousSum, game.getTable().getSum());
        assertFalse(game.isWaitingToDraw());
    }
}
