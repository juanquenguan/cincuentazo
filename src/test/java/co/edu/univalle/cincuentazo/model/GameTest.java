package co.edu.univalle.cincuentazo.model;

import co.edu.univalle.cincuentazo.exception.InvalidPlayException;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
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

/** Pruebas de la preparación, las jugadas y el robo de cartas. */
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

    @Test
    void drawingRestoresFourCardsAndPassesTheTurn() throws InvalidPlayException {
        Game game = new Game(1, new Random(7));
        Player human = game.getHumanPlayer();
        Card card = human.getHand().get(0);
        int previousDeckSize = game.getDeck().size();
        game.playCard(human, card, card.getValue());
        int sumAfterPlaying = game.getTable().getSum();

        game.drawCard(human);

        assertEquals(4, human.getHandSize());
        assertEquals(previousDeckSize - 1, game.getDeck().size());
        assertEquals(game.getPlayers().get(1), game.getCurrentPlayer());
        assertFalse(game.isWaitingToDraw());
        assertEquals(card, game.getTable().getTopCard());
        assertEquals(sumAfterPlaying, game.getTable().getSum());
    }

    @Test
    void drawingBeforePlayingOrTwiceInATurnIsRejected() throws InvalidPlayException {
        Game game = new Game(1, new Random(7));
        Player human = game.getHumanPlayer();
        int initialDeckSize = game.getDeck().size();
        assertThrows(IllegalStateException.class, () -> game.drawCard(human));
        assertEquals(initialDeckSize, game.getDeck().size());

        Card card = human.getHand().get(0);
        game.playCard(human, card, card.getValue());
        game.drawCard(human);

        assertThrows(IllegalStateException.class, () -> game.drawCard(human));
        assertEquals(4, human.getHandSize());
        assertEquals(initialDeckSize - 1, game.getDeck().size());
    }

    @Test
    void onlyTheCurrentPlayerCanDraw() throws InvalidPlayException {
        Game game = new Game(1, new Random(7));
        Player human = game.getHumanPlayer();
        Card card = human.getHand().get(0);
        game.playCard(human, card, card.getValue());

        assertThrows(IllegalStateException.class, () -> game.drawCard(game.getPlayers().get(1)));

        assertEquals(human, game.getCurrentPlayer());
        assertTrue(game.isWaitingToDraw());
        assertEquals(3, human.getHandSize());
    }

    @Test
    void completeRoundsReturnToTheHumanAndPreserveAllFiftyTwoCards() throws InvalidPlayException {
        for (int machineCount = 1; machineCount <= 3; machineCount++) {
            Game game = new Game(machineCount, new Random(7));
            for (Player player : game.getPlayers()) {
                assertEquals(player, game.getCurrentPlayer());
                Card card = player.getHand().get(0);
                game.playCard(player, card, card.getValue());
                game.drawCard(player);
            }

            Set<Card> allCards = new HashSet<>(game.getTable().getPlayedCards());
            int cardCount = game.getTable().getPlayedCards().size();
            for (Player player : game.getPlayers()) {
                assertEquals(4, player.getHandSize());
                allCards.addAll(player.getHand());
                cardCount += player.getHandSize();
            }
            cardCount += game.getDeck().size();
            allCards.addAll(game.getDeck().deal(game.getDeck().size()));

            assertEquals(52, cardCount);
            assertEquals(52, allCards.size());
            assertEquals(game.getHumanPlayer(), game.getCurrentPlayer());
            assertFalse(game.isWaitingToDraw());
        }
    }

    @Test
    void anEmptyDeckShufflesPreviousCardsAndPreservesTheTopCardAndSum() throws InvalidPlayException {
        CountingRandom random = new CountingRandom();
        Game game = new Game(1, random);
        List<Card> outsideCards = game.getDeck().deal(game.getDeck().size());
        Card extraCard = outsideCards.remove(0);
        game.getTable().playCard(extraCard, extraCard.getValue());
        Card initialCard = game.getTable().getInitialCard();
        Player human = game.getHumanPlayer();
        Card playedCard = human.getHand().get(0);
        game.playCard(human, playedCard, playedCard.getValue());
        int sumBeforeDrawing = game.getTable().getSum();
        int randomCallsBeforeDrawing = random.calls;

        game.drawCard(human);

        assertEquals(4, human.getHandSize());
        assertEquals(List.of(playedCard), game.getTable().getPlayedCards());
        assertEquals(sumBeforeDrawing, game.getTable().getSum());
        assertEquals(1, game.getDeck().size());
        assertTrue(random.calls > randomCallsBeforeDrawing);
        Card drawnCard = human.getHand().get(3);
        assertTrue(Set.of(initialCard, extraCard).contains(drawnCard));

        Set<Card> allCards = new HashSet<>(outsideCards);
        allCards.addAll(game.getTable().getPlayedCards());
        for (Player player : game.getPlayers()) {
            allCards.addAll(player.getHand());
        }
        allCards.add(game.getDeck().draw());
        assertEquals(52, allCards.size());
    }

    @Test
    void drawingTheLastCardImmediatelyRefillsTheDeck() throws InvalidPlayException {
        Game game = new Game(1, new Random(7));
        List<Card> outsideCards = game.getDeck().deal(game.getDeck().size());
        Card lastCard = outsideCards.remove(0);
        game.getDeck().addCardsToBottom(List.of(lastCard));
        Card initialCard = game.getTable().getInitialCard();
        Player human = game.getHumanPlayer();
        Card playedCard = human.getHand().get(0);
        game.playCard(human, playedCard, playedCard.getValue());
        int sumBeforeDrawing = game.getTable().getSum();

        game.drawCard(human);

        assertTrue(human.getHand().contains(lastCard));
        assertEquals(4, human.getHandSize());
        assertEquals(1, game.getDeck().size());
        assertEquals(initialCard, game.getDeck().draw());
        assertEquals(List.of(playedCard), game.getTable().getPlayedCards());
        assertEquals(sumBeforeDrawing, game.getTable().getSum());
    }

    @Test
    void drawingWithoutAvailableCardsKeepsTheHandAndTurnUnchanged() throws InvalidPlayException {
        Game game = new Game(1, new Random(7));
        Player human = game.getHumanPlayer();
        Card card = human.getHand().get(0);
        game.playCard(human, card, card.getValue());
        game.getDeck().deal(game.getDeck().size());
        game.getTable().takePreviousCards();
        int sumBeforeDrawing = game.getTable().getSum();

        assertThrows(IllegalStateException.class, () -> game.drawCard(human));

        assertEquals(human, game.getCurrentPlayer());
        assertTrue(game.isWaitingToDraw());
        assertEquals(3, human.getHandSize());
        assertEquals(card, game.getTable().getTopCard());
        assertEquals(sumBeforeDrawing, game.getTable().getSum());
    }

    @Test
    void takingPreviousCardsKeepsTheChosenAceValueInTheSum() throws InvalidPlayException {
        Card initialCard = new Card(Card.Suit.SPADES, Card.Rank.TEN);
        Table table = new Table(initialCard);
        Card jack = new Card(Card.Suit.HEARTS, Card.Rank.JACK);
        table.playCard(jack, -10);
        Card ace = new Card(Card.Suit.HEARTS, Card.Rank.ACE);
        table.playCard(ace, 10);

        List<Card> previousCards = table.takePreviousCards();

        assertEquals(List.of(initialCard, jack), previousCards);
        assertEquals(List.of(ace), table.getPlayedCards());
        assertEquals(10, table.getSum());
        assertTrue(table.takePreviousCards().isEmpty());
        assertEquals(ace, table.getTopCard());
        assertEquals(10, table.getSum());
    }

    @Test
    void playerWithoutPlayableCardsIsEliminatedAndItsCardsReturnToTheDeck() throws InvalidPlayException {
        Game game = new Game(1, new Random(7));
        Player human = game.getHumanPlayer();
        Player machine = game.getPlayers().get(1);
        raiseTableToFifty(game);

        Card nine = new Card(Card.Suit.HEARTS, Card.Rank.NINE);
        setHand(human, List.of(nine));
        List<Card> machineCards = cardsWithValue(10, 4);
        setHand(machine, machineCards);
        int deckSizeBeforeTurn = game.getDeck().size();

        game.playCard(human, nine, nine.getValue());
        game.drawCard(human);

        assertTrue(machine.isEliminated());
        assertTrue(machine.getHand().isEmpty());
        assertEquals(1, game.getActivePlayerCount());
        assertEquals(human, game.getCurrentPlayer());
        assertTrue(game.isGameOver());
        assertEquals(human, game.getWinner());
        assertEquals(deckSizeBeforeTurn - 1 + machineCards.size(), game.getDeck().size());

        List<Card> remainingDeck = game.getDeck().deal(game.getDeck().size());
        assertTrue(remainingDeck.containsAll(machineCards));
        Set<Card> lastCards = new HashSet<>(
                remainingDeck.subList(remainingDeck.size() - machineCards.size(), remainingDeck.size()));
        assertEquals(new HashSet<>(machineCards), lastCards);
    }

    @Test
    void consecutiveEliminationsSkipPlayersWhenChoosingTheNextTurn() throws InvalidPlayException {
        Game game = new Game(3, new Random(7));
        Player human = game.getHumanPlayer();
        Player machine1 = game.getPlayers().get(1);
        Player machine2 = game.getPlayers().get(2);
        Player machine3 = game.getPlayers().get(3);
        raiseTableToFifty(game);

        assertFalse(game.isGameOver());
        assertNull(game.getWinner());

        Card humanNine = new Card(Card.Suit.HEARTS, Card.Rank.NINE);
        setHand(human, List.of(humanNine));
        setHand(machine1, cardsWithValue(10, 4));
        setHand(machine2, cardsWithValue(8, 4));
        Card machine3Nine = new Card(Card.Suit.CLUBS, Card.Rank.NINE);
        setHand(machine3, List.of(machine3Nine));
        int deckSizeBeforeTurn = game.getDeck().size();

        game.playCard(human, humanNine, humanNine.getValue());
        game.drawCard(human);

        assertTrue(machine1.isEliminated());
        assertTrue(machine2.isEliminated());
        assertFalse(machine3.isEliminated());
        assertTrue(machine1.getHand().isEmpty());
        assertTrue(machine2.getHand().isEmpty());
        assertEquals(machine3, game.getCurrentPlayer());
        assertEquals(2, game.getActivePlayerCount());
        assertFalse(game.isGameOver());
        assertNull(game.getWinner());
        assertEquals(deckSizeBeforeTurn - 1 + 8, game.getDeck().size());

        setHand(human, List.of(new Card(Card.Suit.DIAMONDS, Card.Rank.NINE)));
        game.playCard(machine3, machine3Nine, machine3Nine.getValue());
        game.drawCard(machine3);

        assertEquals(human, game.getCurrentPlayer());
    }

    @Test
    void humanWithoutPlayableCardsIsEliminatedAndTheMachineKeepsTheTurn() throws InvalidPlayException {
        Game game = new Game(1, new Random(7));
        Player human = game.getHumanPlayer();
        Player machine = game.getPlayers().get(1);
        raiseTableToFifty(game);

        Card humanNine = new Card(Card.Suit.HEARTS, Card.Rank.NINE);
        setHand(human, List.of(humanNine));
        Card machineNine = new Card(Card.Suit.CLUBS, Card.Rank.NINE);
        setHand(machine, List.of(machineNine));
        int deckSizeBeforeTurns = game.getDeck().size();

        game.playCard(human, humanNine, humanNine.getValue());
        game.drawCard(human);

        assertFalse(human.isEliminated());
        assertEquals(machine, game.getCurrentPlayer());

        setHand(human, cardsWithValue(10, 4));
        game.playCard(machine, machineNine, machineNine.getValue());
        game.drawCard(machine);

        assertTrue(human.isEliminated());
        assertTrue(human.getHand().isEmpty());
        assertEquals(machine, game.getCurrentPlayer());
        assertEquals(1, game.getActivePlayerCount());
        assertTrue(game.isGameOver());
        assertEquals(machine, game.getWinner());
        assertEquals(deckSizeBeforeTurns - 2 + 4, game.getDeck().size());
    }

    @Test
    void noPlayOrDrawIsAllowedAfterGameOver() throws InvalidPlayException {
        Game game = new Game(1, new Random(7));
        Player human = game.getHumanPlayer();
        Player machine = game.getPlayers().get(1);
        raiseTableToFifty(game);

        Card nine = new Card(Card.Suit.HEARTS, Card.Rank.NINE);
        setHand(human, List.of(nine));
        setHand(machine, cardsWithValue(10, 4));

        game.playCard(human, nine, nine.getValue());
        game.drawCard(human);

        assertTrue(game.isGameOver());
        assertEquals(human, game.getWinner());
        assertFalse(game.hasPlayableCard());

        Card card = human.getHand().get(0);
        assertThrows(InvalidPlayException.class,
                () -> game.playCard(human, card, card.getValue()));
        assertThrows(IllegalStateException.class, () -> game.drawCard(human));
    }

    private static void raiseTableToFifty(Game game) throws InvalidPlayException {
        while (game.getTable().getSum() < Table.MAX_SUM) {
            int remaining = Table.MAX_SUM - game.getTable().getSum();
            int value = remaining >= 10 ? 10 : remaining >= 8 ? 8 : remaining;
            game.getTable().playCard(new Card(Card.Suit.SPADES, rankForValue(value)), value);
        }
    }

    private static void setHand(Player player, List<Card> cards) {
        for (Card card : player.getHand()) {
            player.removeCard(card);
        }
        player.addCards(cards);
    }

    private static List<Card> cardsWithValue(int value, int amount) {
        List<Card> cards = new ArrayList<>(amount);
        Card.Suit[] suits = Card.Suit.values();
        for (int index = 0; index < amount; index++) {
            cards.add(new Card(suits[index % suits.length], rankForValue(value)));
        }
        return cards;
    }

    private static Card.Rank rankForValue(int value) {
        return switch (value) {
            case 10 -> Card.Rank.TEN;
            case 8 -> Card.Rank.EIGHT;
            case 7 -> Card.Rank.SEVEN;
            case 6 -> Card.Rank.SIX;
            case 5 -> Card.Rank.FIVE;
            case 4 -> Card.Rank.FOUR;
            case 3 -> Card.Rank.THREE;
            case 2 -> Card.Rank.TWO;
            case 1 -> Card.Rank.ACE;
            default -> throw new IllegalArgumentException("Valor sin rango asociado: " + value);
        };
    }

    private static class CountingRandom extends Random {
        private int calls;

        CountingRandom() {
            super(7);
        }

        @Override
        public int nextInt(int bound) {
            calls++;
            return super.nextInt(bound);
        }
    }
}
