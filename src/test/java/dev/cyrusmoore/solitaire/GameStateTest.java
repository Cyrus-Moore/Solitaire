package dev.cyrusmoore.solitaire;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

class GameStateTest {

    private static final Card RED_SIX = new Card(Card.Rank.SIX, Card.Suit.HEARTS);
    private static final Card BLACK_SEVEN = new Card(Card.Rank.SEVEN, Card.Suit.SPADES);
    private static final Card RED_SEVEN = new Card(Card.Rank.SEVEN, Card.Suit.DIAMONDS);
    private static final Card BLACK_FIVE = new Card(Card.Rank.FIVE, Card.Suit.CLUBS);

    private static Move columnToColumn(int from, int to, int count) {
        return new Move(Move.Place.COLUMN, from, Move.Place.COLUMN, to, count);
    }

    @Test
    void dealUsesAll52CardsInSevensAndSixes() {
        GameState state = GameState.deal(4);
        Set<Card> seen = new HashSet<>();
        for (int i = 0; i < 8; i++) {
            assertEquals(i < 4 ? 7 : 6, state.columns.get(i).size());
            seen.addAll(state.columns.get(i));
        }
        assertEquals(52, seen.size());
    }

    @Test
    void sameSeedGivesSameDeal() {
        assertEquals(GameState.deal(7).columns, GameState.deal(7).columns);
        assertNotEquals(GameState.deal(7).columns, GameState.deal(3).columns);
    }

    @Test
    void columnsBuildDownInAlternatingColours() {
        GameState state = new GameState();
        state.columns.get(0).add(RED_SIX);
        state.columns.get(1).add(BLACK_SEVEN);
        state.columns.get(2).add(RED_SEVEN);
        assertTrue(state.isLegal(columnToColumn(0, 1, 1)));
        assertFalse(state.isLegal(columnToColumn(0, 2, 1)));
        assertFalse(state.isLegal(columnToColumn(1, 0, 1)));
    }

    @Test
    void foundationStartsWithAce() {
        GameState state = new GameState();
        state.columns.getFirst().add(new Card(Card.Rank.TWO, Card.Suit.HEARTS));
        state.columns.getFirst().add(new Card(Card.Rank.ACE, Card.Suit.HEARTS));
        Move toHearts = new Move(Move.Place.COLUMN, 0, Move.Place.FOUNDATION, 0, 1);
        GameState afterAce = state.apply(toHearts);
        assertEquals(1, afterAce.foundations[0]);
        assertEquals(2, afterAce.apply(toHearts).foundations[0]);

        state.columns.getFirst().remove(1);
        assertFalse(state.isLegal(toHearts));
    }

    @Test
    void occupiedFreeCellIsRejected() {
        GameState state = new GameState();
        state.columns.getFirst().add(RED_SIX);
        state.freeCells[0] = BLACK_SEVEN;
        assertFalse(state.isLegal(new Move(Move.Place.COLUMN, 0, Move.Place.FREE_CELL, 0, 1)));
        assertTrue(state.isLegal(new Move(Move.Place.COLUMN, 0, Move.Place.FREE_CELL, 1, 1)));
    }

    @Test
    void runNeedsEnoughEmptySpace() {
        GameState state = new GameState();
        state.columns.get(0).addAll(List.of(RED_SIX, BLACK_FIVE));
        for (int i = 1; i < 8; i++) state.columns.get(i).add(BLACK_SEVEN);
        assertTrue(state.isLegal(columnToColumn(0, 1, 2)));
        for (int i = 0; i < 4; i++) state.freeCells[i] = RED_SEVEN;
        assertFalse(state.isLegal(columnToColumn(0, 1, 2))); // no space to move two cards
    }

    @Test
    void maxCardsFollowsTheFormula() {
        GameState state = GameState.deal(1);
        assertEquals(5, state.maxCardsInOneMove(false));
        state.columns.get(0).clear();
        assertEquals(10, state.maxCardsInOneMove(false));
        assertEquals(5, state.maxCardsInOneMove(true));
    }

    @Test
    void applyLeavesTheOriginalAlone() {
        GameState state = GameState.deal(1);
        state.apply(state.legalMoves().get(0));
        assertEquals(GameState.deal(1).columns, state.columns);
    }

    @Test
    void illegalMoveThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> GameState.deal(1).apply(columnToColumn(0, 0, 1)));
    }

    @Test
    void wonOnlyWhenAllFoundationsReachKing() {
        GameState state = new GameState();
        for (int i = 0; i < 4; i++) state.foundations[i] = 13;
        assertTrue(state.isWon());
        state.foundations[2] = 12;
        assertFalse(state.isWon());
    }

    @Test
    void randomPlayNeverLosesACard() {
        Random random = new Random(1);
        for (int game = 0; game < 200; game++) {
            GameState state = GameState.deal(game);
            for (int turn = 0; turn < 100; turn++) {
                List<Move> moves = state.legalMoves();
                if (moves.isEmpty()) break;
                state = state.apply(moves.get(random.nextInt(moves.size())));
                int cards = 0;
                for (List<Card> column : state.columns) cards += column.size();
                for (Card card : state.freeCells) if (card != null) cards++;
                for (int top : state.foundations) cards += top;
                assertEquals(52, cards);
            }
        }
    }

}
