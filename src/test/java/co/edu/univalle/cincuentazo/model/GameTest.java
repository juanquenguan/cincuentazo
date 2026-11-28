package co.edu.univalle.cincuentazo.model;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas de la preparación de una partida (HU-2). */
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
}
